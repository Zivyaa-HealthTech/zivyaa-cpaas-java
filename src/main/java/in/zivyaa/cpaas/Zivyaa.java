package in.zivyaa.cpaas;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Zivyaa CPaaS for Java: email and WhatsApp from your own server. One object serves all threads.
 * <pre>
 * Zivyaa zivyaa = new Zivyaa(System.getenv("ZIVYAA_KEY"));
 * zivyaa.email.send(Map.of("from", "bills@yourdomain.in", "to", "asha@example.in", "subject", "Your bill", "text", "Thank you."));
 * </pre>
 */
public final class Zivyaa extends Resources {
    public static final String VERSION = "0.1.1";
    /** A longer wait than this is yours to decide on: the refusal is given to you, with retryAfter. */
    private static final int LONGEST_WAIT = 60;
    private final String key, base;
    private final Duration timeout;
    private final int retries;
    private final HttpClient http;

    public Zivyaa(String key) { this(key, "https://cpaas-api.zivyaa.in", Duration.ofSeconds(30), 2); }

    public Zivyaa(String key, String baseUrl, Duration timeout, int retries) {
        if (key == null || key.isEmpty()) throw new IllegalArgumentException("Give your API key: new Zivyaa(key).");
        this.key = key; this.base = baseUrl.replaceAll("/+$", ""); this.timeout = timeout; this.retries = retries;
        this.http = HttpClient.newBuilder().connectTimeout(timeout).build();
    }

    @Override String part(String value) { return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20"); }

    @Override JSONObject ask(String method, String path, Map<String, ?> body, Map<String, ?> query, boolean once, String idempotencyKey) {
        String asked = query == null ? "" : query.entrySet().stream().filter(e -> e.getValue() != null).map(e -> part(e.getKey()) + "=" + part(String.valueOf(e.getValue()))).collect(Collectors.joining("&"));
        HttpRequest.Builder make = HttpRequest.newBuilder(URI.create(base + path + (asked.isEmpty() ? "" : "?" + asked))).timeout(timeout)
            .header("Authorization", "Bearer " + key).header("Accept", "application/json").header("User-Agent", "zivyaa-java/" + VERSION)
            .method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(new JSONObject(body).toString()));
        if (body != null) make.header("Content-Type", "application/json");
        // The same name on every try, so that what was accepted is never sent twice.
        if (once) make.header("Idempotency-Key", idempotencyKey == null ? UUID.randomUUID().toString() : idempotencyKey);
        HttpRequest request = make.build();
        boolean safe = once || method.equals("GET");
        for (int tried = 0; ; tried++) {
            ZivyaaException refused;
            try {
                HttpResponse<String> answer = http.send(request, HttpResponse.BodyHandlers.ofString());
                JSONObject data = read(answer.body());
                if (answer.statusCode() / 100 == 2 && data != null) return data;
                refused = refusal(answer, data == null ? new JSONObject() : data);
            } catch (IOException e) {
                refused = new ZivyaaException(0, "no_answer", "The API could not be reached, or did not answer in time.", List.of(), null, null, e);
            } catch (InterruptedException e) {
                throw interrupted(e);
            }
            int status = refused.status;
            Integer wait = refused.retryAfter;
            boolean again = status == 429 || (status == 503 && wait != null) || (safe && (status == 0 || status >= 500 || refused.code.equals("request_in_progress")));
            if (!again || tried >= retries || (wait != null && wait > LONGEST_WAIT)) throw refused;
            try {
                Thread.sleep(wait != null ? wait * 1000L : (long) (500 * (1L << tried) * ThreadLocalRandom.current().nextDouble(0.5, 1)));
            } catch (InterruptedException e) {
                throw interrupted(e);
            }
        }
    }

    private static ZivyaaException interrupted(InterruptedException e) {
        Thread.currentThread().interrupt();
        return new ZivyaaException(0, "interrupted", "The thread was stopped while waiting for the API.", List.of(), null, null, e);
    }

    private static JSONObject read(String text) {
        try { return new JSONObject(text); } catch (JSONException e) { return null; } // not ours: a proxy on the way
    }

    private static ZivyaaException refusal(HttpResponse<String> answer, JSONObject said) {
        List<ZivyaaException.FieldError> errors = new ArrayList<>();
        JSONArray list = said.optJSONArray("errors");
        for (int i = 0; list != null && i < list.length(); i++) errors.add(new ZivyaaException.FieldError(list.getJSONObject(i).optString("pointer"), list.getJSONObject(i).optString("detail")));
        Integer wait = answer.headers().firstValue("Retry-After").filter(v -> v.matches("[0-9]{1,9}")).map(Integer::valueOf).orElse(null);
        return new ZivyaaException(answer.statusCode(), said.optString("code", "http_" + answer.statusCode()), said.optString("detail", "The answer was not from the API."), List.copyOf(errors), wait, answer.headers().firstValue("X-Request-Id").orElse(null), null);
    }

    @Override Iterable<JSONObject> pages(String method, String path, Map<String, ?> query, String cursor) {
        return () -> new Iterator<>() {
            private final Map<String, Object> next = new LinkedHashMap<>(query);
            private final ArrayDeque<JSONObject> have = new ArrayDeque<>();
            private boolean more = true;

            @Override public boolean hasNext() {
                while (have.isEmpty() && more) {
                    JSONObject page = ask(method, path, null, next, false, null);
                    JSONArray data = page.getJSONArray("data");
                    for (int i = 0; i < data.length(); i++) have.add(data.getJSONObject(i));
                    more = page.getBoolean("has_more") && !have.isEmpty();
                    if (more) next.put("after", have.getLast().get(cursor));
                }
                return !have.isEmpty();
            }

            @Override public JSONObject next() {
                if (!hasNext()) throw new NoSuchElementException();
                return have.poll();
            }
        };
    }

    /**
     * The event in a webhook call, once it is shown to be ours. {@code body} is the request's body exactly as it came, before any JSON
     * parsing. Throws a ZivyaaException with the code {@code bad_signature} for anything else.
     */
    public static JSONObject webhookEvent(String body, Map<String, String> headers, String secret) {
        Map<String, String> h = headers.entrySet().stream().collect(Collectors.toMap(e -> e.getKey().toLowerCase(java.util.Locale.ROOT), Map.Entry::getValue, (a, b) -> a));
        String at = h.getOrDefault("webhook-timestamp", "");
        boolean ours = false;
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(Base64.getDecoder().decode(secret.replaceFirst("^whsec_", "")), "HmacSHA256"));
            byte[] right = ("v1," + Base64.getEncoder().encodeToString(mac.doFinal((h.getOrDefault("webhook-id", "") + "." + at + "." + body).getBytes(StandardCharsets.UTF_8)))).getBytes(StandardCharsets.UTF_8);
            for (String one : h.getOrDefault("webhook-signature", "").split(" ")) ours |= MessageDigest.isEqual(right, one.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
        // Older than five minutes: a call someone recorded and sends again.
        if (!ours || !at.matches("[0-9]{1,12}") || Math.abs(System.currentTimeMillis() / 1000 - Long.parseLong(at)) > 300)
            throw new ZivyaaException(0, "bad_signature", "This call was not signed by Zivyaa with this secret, or is too old.", List.of(), null, null, null);
        return new JSONObject(body);
    }
}
