# Zivyaa CPaaS for Java

Email and WhatsApp from your own server. Java 17 or newer; the only other package is `org.json`.

```xml
<dependency>
  <groupId>in.zivyaa</groupId>
  <artifactId>cpaas</artifactId>
  <version>0.1.0</version>
</dependency>
```

## Send a mail

```java
import in.zivyaa.cpaas.*;
import java.util.Map;

Zivyaa zivyaa = new Zivyaa(System.getenv("ZIVYAA_KEY")); // one for all your threads

try {
    String id = zivyaa.email.send(Map.of(
        "from", "Meri Dukaan <bills@meridukaan.example>",
        "to", "asha@example.in",
        "subject", "Your bill 1042",
        "html", "<p>Thank you, Asha.</p>"), "bill/1042").getString("id");
} catch (ZivyaaException e) {
    if (e.code.equals("domain_not_proven")) { /* … */ }
    throw e;
}
```

An answer is the API's own JSON, as a `JSONObject`. Every request and field: <https://cpaas.zivyaa.in/docs/api>.

## What it does for you

- **Never twice.** Each send carries an `Idempotency-Key`, the same on every try. Give your own (such as `bill/1042`) and even your app starting again does not send it twice.
- **Asks again** after 429 and 503 when the API says how long to wait, and after a lost line or a 5xx when that is safe (reading, and sending). Twice at most, and never after a wait of more than a minute.
- **Says what is wrong**: `ZivyaaException` has the `status`, the `code`, the `detail`, the `errors` by field, how long to wait and the request's id.

## Lists

```java
for (JSONObject mail : zivyaa.messages.each(Map.of("status", "bounced"))) System.out.println(mail.getString("subject"));
```

`list` gives one page; `each` goes through all of them.

## Webhooks

```java
JSONObject event = Zivyaa.webhookEvent(body, headers, System.getenv("ZIVYAA_WEBHOOK_SECRET")); // throws if it is not ours
if (event.getString("type").equals("email.bounced")) markBad(event.getJSONObject("data").getString("to"));
```

Use the request's body exactly as it came, before any JSON parsing.
