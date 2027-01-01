// Written by sdks/generate.ts from the API’s own description. Do not edit.
package in.zivyaa.cpaas;

import java.util.Map;
import org.json.JSONObject;

/** Every request of the API. Use it through {@link Zivyaa}. */
public abstract class Resources {
    public final Email email = new Email();
    public final Messages messages = new Messages();
    public final Usage usage = new Usage();
    public final Suppressions suppressions = new Suppressions();
    public final Webhooks webhooks = new Webhooks();
    public final Subaccounts subaccounts = new Subaccounts();
    public final Keys keys = new Keys();
    public final Domains domains = new Domains();
    public final Templates templates = new Templates();
    public final Contacts contacts = new Contacts();
    public final Segments segments = new Segments();
    public final Broadcasts broadcasts = new Broadcasts();
    public final Verify verify = new Verify();
    public final Whatsapp whatsapp = new Whatsapp();

    abstract JSONObject ask(String method, String path, Map<String, ?> body, Map<String, ?> query, boolean once, String idempotencyKey);
    abstract Iterable<JSONObject> pages(String method, String path, Map<String, ?> query, String cursor);
    abstract String part(String value);

    public final class Email {
        /** Send one mail. Permission: `cpaas.email.send`. */
        public JSONObject send(Map<String, ?> body) { return ask("POST", "/v1/email/send", body, null, true, null); }
        public JSONObject send(Map<String, ?> body, String idempotencyKey) { return ask("POST", "/v1/email/send", body, null, true, idempotencyKey); }
        /** Send up to 500 mails. Each mail stands alone: one that is refused stops no other. The answers come in the order of the mails. Repeat the request with the same Idempotency-Key to try again only those that were refused. Permission: `cpaas.email.send`. */
        public JSONObject sendBatch(Map<String, ?> body) { return ask("POST", "/v1/email/batch", body, null, true, null); }
        public JSONObject sendBatch(Map<String, ?> body, String idempotencyKey) { return ask("POST", "/v1/email/batch", body, null, true, idempotencyKey); }
        /** Take back a scheduled mail. Only before its `send_at`. To change the time, cancel it and send it again. Permission: `cpaas.email.send`. */
        public JSONObject cancel(String id) { return ask("POST", "/v1/email/" + part(id) + "/cancel", null, null, false, null); }
    }

    public final class Messages {
        /** The mail this key’s sub-account sent. The last 45 days, or as far back as your company’s log goes, newest first. A live key sees live mail, a test key test mail. Needs the logs permission. Permission: `cpaas.logs.read`. */
        public JSONObject list() { return ask("GET", "/v1/messages", null, null, false, null); }
        public JSONObject list(Map<String, ?> query) { return ask("GET", "/v1/messages", null, query, false, null); }
        /** The same, one by one through every page. */
        public Iterable<JSONObject> each() { return pages("GET", "/v1/messages", Map.of(), "id"); }
        public Iterable<JSONObject> each(Map<String, ?> query) { return pages("GET", "/v1/messages", query, "id"); }
        /** One mail, with each step of its journey. Permission: `cpaas.logs.read`. */
        public JSONObject get(String id) { return ask("GET", "/v1/messages/" + part(id), null, null, false, null); }
    }

    public final class Usage {
        /** The counts of each day. The days are India’s. A test key’s mail is not counted. Needs the logs permission. Permission: `cpaas.logs.read`. */
        public JSONObject get() { return ask("GET", "/v1/usage", null, null, false, null); }
        public JSONObject get(Map<String, ?> query) { return ask("GET", "/v1/usage", null, query, false, null); }
    }

    public final class Suppressions {
        /** The do-not-mail list. What stops this sub-account’s mail: its own list, and what covers the whole company. Needs the do-not-mail permission. Permission: `cpaas.suppressions.manage`. */
        public JSONObject list() { return ask("GET", "/v1/suppressions", null, null, false, null); }
        public JSONObject list(Map<String, ?> query) { return ask("GET", "/v1/suppressions", null, query, false, null); }
        /** The same, one by one through every page. */
        public Iterable<JSONObject> each() { return pages("GET", "/v1/suppressions", Map.of(), "id"); }
        public Iterable<JSONObject> each(Map<String, ?> query) { return pages("GET", "/v1/suppressions", query, "id"); }
        /** Put up to 500 addresses on it. All or none: one that is not an address refuses the request. With a test key it is checked and nothing changes. Permission: `cpaas.suppressions.manage`. */
        public JSONObject add(Map<String, ?> body) { return ask("POST", "/v1/suppressions", body, null, false, null); }
        /** Take an address off it. The entry of this sub-account for the stream named. A person who reported your mail as spam cannot be taken off. Permission: `cpaas.suppressions.manage`. */
        public JSONObject remove(String address) { return ask("DELETE", "/v1/suppressions/" + part(address), null, null, false, null); }
        public JSONObject remove(String address, Map<String, ?> query) { return ask("DELETE", "/v1/suppressions/" + part(address), null, query, false, null); }
    }

    public final class Webhooks {
        /** The webhooks of this key’s sub-account. A live key’s hear of live mail, a test key’s of test mail. Needs the webhooks permission. Permission: `cpaas.webhooks.manage`. */
        public JSONObject list() { return ask("GET", "/v1/webhooks/endpoints", null, null, false, null); }
        /** Add a webhook. Each delivery is signed by the Standard Webhooks rules (standardwebhooks.com). Permission: `cpaas.webhooks.manage`. */
        public JSONObject create(Map<String, ?> body) { return ask("POST", "/v1/webhooks/endpoints", body, null, false, null); }
        /** One webhook. Permission: `cpaas.webhooks.manage`. */
        public JSONObject get(String id) { return ask("GET", "/v1/webhooks/endpoints/" + part(id), null, null, false, null); }
        /** Change it, or switch it off or on. Permission: `cpaas.webhooks.manage`. */
        public JSONObject update(String id, Map<String, ?> body) { return ask("PATCH", "/v1/webhooks/endpoints/" + part(id), body, null, false, null); }
        public JSONObject update(String id) { return ask("PATCH", "/v1/webhooks/endpoints/" + part(id), Map.of(), null, false, null); }
        /** Remove it. Permission: `cpaas.webhooks.manage`. */
        public JSONObject remove(String id) { return ask("DELETE", "/v1/webhooks/endpoints/" + part(id), null, null, false, null); }
        /** A new secret. The old one signs beside it for 24 hours. Permission: `cpaas.webhooks.manage`. */
        public JSONObject rotateSecret(String id) { return ask("POST", "/v1/webhooks/endpoints/" + part(id) + "/secret", null, null, false, null); }
        /** Send it a test event. Permission: `cpaas.webhooks.manage`. */
        public JSONObject test(String id) { return ask("POST", "/v1/webhooks/endpoints/" + part(id) + "/test", null, null, false, null); }
        /** What was sent to it, and what it answered. Permission: `cpaas.webhooks.manage`. */
        public JSONObject listDeliveries(String id) { return ask("GET", "/v1/webhooks/endpoints/" + part(id) + "/deliveries", null, null, false, null); }
        public JSONObject listDeliveries(String id, Map<String, ?> query) { return ask("GET", "/v1/webhooks/endpoints/" + part(id) + "/deliveries", null, query, false, null); }
        /** The same, one by one through every page. */
        public Iterable<JSONObject> eachDelivery(String id) { return pages("GET", "/v1/webhooks/endpoints/" + part(id) + "/deliveries", Map.of(), "id"); }
        public Iterable<JSONObject> eachDelivery(String id, Map<String, ?> query) { return pages("GET", "/v1/webhooks/endpoints/" + part(id) + "/deliveries", query, "id"); }
        /** Send again all that failed since a time. Permission: `cpaas.webhooks.manage`. */
        public JSONObject recover(String id, Map<String, ?> body) { return ask("POST", "/v1/webhooks/endpoints/" + part(id) + "/recover", body, null, false, null); }
        /** Send one again. With the same `webhook-id`, so your app can tell it has had it. Permission: `cpaas.webhooks.manage`. */
        public JSONObject resendDelivery(String id) { return ask("POST", "/v1/webhooks/deliveries/" + part(id) + "/resend", null, null, false, null); }
    }

    public final class Subaccounts {
        /** Your sub-accounts. By id, A first. Permission: `cpaas.subaccounts.manage`, of an account key. */
        public JSONObject list() { return ask("GET", "/v1/subaccounts", null, null, false, null); }
        public JSONObject list(Map<String, ?> query) { return ask("GET", "/v1/subaccounts", null, query, false, null); }
        /** The same, one by one through every page. */
        public Iterable<JSONObject> each() { return pages("GET", "/v1/subaccounts", Map.of(), "id"); }
        public Iterable<JSONObject> each(Map<String, ?> query) { return pages("GET", "/v1/subaccounts", query, "id"); }
        /** Make a sub-account. One for each shop, client or app that sends: its keys, counts, limits and do-not-mail list are its own, and one that is stopped stops no other. Give an `id` of your own: if you did not hear our answer and ask again, the second is refused with `conflict` and no other is made. Permission: `cpaas.subaccounts.manage`, of an account key. */
        public JSONObject create(Map<String, ?> body) { return ask("POST", "/v1/subaccounts", body, null, false, null); }
        /** One sub-account, with its sending health. `health` counts its last few days: how many mails bounced for good and how many people reported spam, and how each rate stands: `good`, `watch`, `high`, or `stop`, at which its sending is stopped. Permission: `cpaas.subaccounts.manage`, of an account key. */
        public JSONObject get(String id) { return ask("GET", "/v1/subaccounts/" + part(id), null, null, false, null); }
        /** Rename it, stop it or start it again. While stopped it accepts no new mail, and mail already waiting stays until it is started again. A sub-account paused by Zivyaa is not started from here. Permission: `cpaas.subaccounts.manage`, of an account key. */
        public JSONObject update(String id, Map<String, ?> body) { return ask("PATCH", "/v1/subaccounts/" + part(id), body, null, false, null); }
        public JSONObject update(String id) { return ask("PATCH", "/v1/subaccounts/" + part(id), Map.of(), null, false, null); }
    }

    public final class Keys {
        /** The keys of a sub-account. Never the keys themselves. Permission: `cpaas.keys.manage`, of an account key. */
        public JSONObject list(String id) { return ask("GET", "/v1/subaccounts/" + part(id) + "/keys", null, null, false, null); }
        /** Make an API key for it. To change a key: make a new one, move your app to it, then revoke the old one. An account key is made only in the console. Permission: `cpaas.keys.manage`, of an account key. */
        public JSONObject create(String id, Map<String, ?> body) { return ask("POST", "/v1/subaccounts/" + part(id) + "/keys", body, null, false, null); }
        /** Revoke a key. It stops working at once, for good. Permission: `cpaas.keys.manage`, of an account key. */
        public JSONObject revoke(String id, String key) { return ask("DELETE", "/v1/subaccounts/" + part(id) + "/keys/" + part(key), null, null, false, null); }
    }

    public final class Domains {
        /** Your sending domains. By name, A first, each as it was when its DNS was last looked at. Permission: `cpaas.domains.manage`, of an account key. */
        public JSONObject list() { return ask("GET", "/v1/email/domains", null, null, false, null); }
        public JSONObject list(Map<String, ?> query) { return ask("GET", "/v1/email/domains", null, query, false, null); }
        /** The same, one by one through every page. */
        public Iterable<JSONObject> each() { return pages("GET", "/v1/email/domains", Map.of(), "domain"); }
        public Iterable<JSONObject> each(Map<String, ?> query) { return pages("GET", "/v1/email/domains", query, "domain"); }
        /** Add a domain. The answer names the DNS records its owner must add. Mail can go from it as soon as it is `proven`; add every record, or much of the mail will land in spam. One you have already is answered as it is. A subdomain of a proven domain needs no proof of its own. Permission: `cpaas.domains.manage`, of an account key. */
        public JSONObject add(Map<String, ?> body) { return ask("POST", "/v1/email/domains", body, null, false, null); }
        /** One domain, with its records. Permission: `cpaas.domains.manage`, of an account key. */
        public JSONObject get(String domain) { return ask("GET", "/v1/email/domains/" + part(domain), null, null, false, null); }
        /** Remove a domain. Nothing can be sent from it any more. Refused while something else of yours stands on it. Permission: `cpaas.domains.manage`, of an account key. */
        public JSONObject remove(String domain) { return ask("DELETE", "/v1/email/domains/" + part(domain), null, null, false, null); }
        /** Look at its DNS now. DNS changes can take from a few minutes to 48 hours to show. We also look every night, and the `domain.verified` webhook tells you when all is there. Permission: `cpaas.domains.manage`, of an account key. */
        public JSONObject verify(String domain) { return ask("POST", "/v1/email/domains/" + part(domain) + "/verify", null, null, false, null); }
    }

    public final class Templates {
        /** Your templates. All of them, by name. Every sub-account can send them. Permission: `cpaas.templates.manage`, of an account key. */
        public JSONObject list() { return ask("GET", "/v1/email/templates", null, null, false, null); }
        /** Make a template. It is sent only after it is published. Permission: `cpaas.templates.manage`, of an account key. */
        public JSONObject create(Map<String, ?> body) { return ask("POST", "/v1/email/templates", body, null, false, null); }
        /** One template, with its words. Permission: `cpaas.templates.manage`, of an account key. */
        public JSONObject get(String id) { return ask("GET", "/v1/email/templates/" + part(id), null, null, false, null); }
        public JSONObject get(String id, Map<String, ?> query) { return ask("GET", "/v1/email/templates/" + part(id), null, query, false, null); }
        /** Write new words. Give all the words: they take the place of those before. They are kept as a version that is not live until you publish it; what is live goes on being sent. Permission: `cpaas.templates.manage`, of an account key. */
        public JSONObject update(String id, Map<String, ?> body) { return ask("PUT", "/v1/email/templates/" + part(id), body, null, false, null); }
        /** Remove a template. Mail that names it is refused from then on. Permission: `cpaas.templates.manage`, of an account key. */
        public JSONObject remove(String id) { return ask("DELETE", "/v1/email/templates/" + part(id), null, null, false, null); }
        /** Make a version live. The newest, or an older one again. Permission: `cpaas.templates.manage`, of an account key. */
        public JSONObject publish(String id, Map<String, ?> body) { return ask("POST", "/v1/email/templates/" + part(id) + "/publish", body, null, false, null); }
        public JSONObject publish(String id) { return ask("POST", "/v1/email/templates/" + part(id) + "/publish", Map.of(), null, false, null); }
    }

    public final class Contacts {
        /** Your contacts. Newest first. Permission: `cpaas.broadcasts.manage`, of an account key. */
        public JSONObject list() { return ask("GET", "/v1/contacts", null, null, false, null); }
        public JSONObject list(Map<String, ?> query) { return ask("GET", "/v1/contacts", null, query, false, null); }
        /** The same, one by one through every page. */
        public Iterable<JSONObject> each() { return pages("GET", "/v1/contacts", Map.of(), "id"); }
        public Iterable<JSONObject> each(Map<String, ?> query) { return pages("GET", "/v1/contacts", query, "id"); }
        /** Add a contact. With an address, a WhatsApp number, or both. They have agreed to nothing until you say so with `/consent`. An address or number that is there already is refused with `conflict`: change that contact. Permission: `cpaas.broadcasts.manage`, of an account key. */
        public JSONObject create(Map<String, ?> body) { return ask("POST", "/v1/contacts", body, null, false, null); }
        public JSONObject create() { return ask("POST", "/v1/contacts", Map.of(), null, false, null); }
        /** One contact, with every yes and no. Permission: `cpaas.broadcasts.manage`, of an account key. */
        public JSONObject get(String id) { return ask("GET", "/v1/contacts/" + part(id), null, null, false, null); }
        /** Change a contact. Give only what changes. An address or a number may be added where there is none; one there is never changed. Permission: `cpaas.broadcasts.manage`, of an account key. */
        public JSONObject update(String id, Map<String, ?> body) { return ask("PATCH", "/v1/contacts/" + part(id), body, null, false, null); }
        public JSONObject update(String id) { return ask("PATCH", "/v1/contacts/" + part(id), Map.of(), null, false, null); }
        /** Remove a contact. With what they agreed to. If they are on the do-not-mail list, they stay on it. Permission: `cpaas.broadcasts.manage`, of an account key. */
        public JSONObject remove(String id) { return ask("DELETE", "/v1/contacts/" + part(id), null, null, false, null); }
        /** Write down a yes or a no. For mail or for WhatsApp, apart. Every change is kept with its time and source. The unsubscribe link in a broadcast writes a no by itself; on WhatsApp, so do Meta’s own “stop offers” setting and your stop words. Permission: `cpaas.broadcasts.manage`, of an account key. */
        public JSONObject setConsent(String id, Map<String, ?> body) { return ask("POST", "/v1/contacts/" + part(id) + "/consent", body, null, false, null); }
        /** Your own fields. Permission: `cpaas.broadcasts.manage`, of an account key. */
        public JSONObject listFields() { return ask("GET", "/v1/contact-fields", null, null, false, null); }
        /** Add a field. Permission: `cpaas.broadcasts.manage`, of an account key. */
        public JSONObject createField(Map<String, ?> body) { return ask("POST", "/v1/contact-fields", body, null, false, null); }
        /** Remove a field. With what it held for every contact. Permission: `cpaas.broadcasts.manage`, of an account key. */
        public JSONObject removeField(String key) { return ask("DELETE", "/v1/contact-fields/" + part(key), null, null, false, null); }
    }

    public final class Segments {
        /** Your segments. Permission: `cpaas.broadcasts.manage`, of an account key. */
        public JSONObject list() { return ask("GET", "/v1/segments", null, null, false, null); }
        /** Make a segment. Permission: `cpaas.broadcasts.manage`, of an account key. */
        public JSONObject create(Map<String, ?> body) { return ask("POST", "/v1/segments", body, null, false, null); }
        /** Rename a segment. Permission: `cpaas.broadcasts.manage`, of an account key. */
        public JSONObject update(String id, Map<String, ?> body) { return ask("PATCH", "/v1/segments/" + part(id), body, null, false, null); }
        /** Remove a segment. Its contacts stay. Refused with `conflict` while a scheduled broadcast is to go to it. Permission: `cpaas.broadcasts.manage`, of an account key. */
        public JSONObject remove(String id) { return ask("DELETE", "/v1/segments/" + part(id), null, null, false, null); }
        /** Put contacts in, or take them out. Permission: `cpaas.broadcasts.manage`, of an account key. */
        public JSONObject changeContacts(String id, Map<String, ?> body) { return ask("POST", "/v1/segments/" + part(id) + "/contacts", body, null, false, null); }
        public JSONObject changeContacts(String id) { return ask("POST", "/v1/segments/" + part(id) + "/contacts", Map.of(), null, false, null); }
    }

    public final class Broadcasts {
        /** Your broadcasts. Newest first. Permission: `cpaas.broadcasts.manage`, of an account key. */
        public JSONObject list() { return ask("GET", "/v1/broadcasts", null, null, false, null); }
        public JSONObject list(Map<String, ?> query) { return ask("GET", "/v1/broadcasts", null, query, false, null); }
        /** The same, one by one through every page. */
        public Iterable<JSONObject> each() { return pages("GET", "/v1/broadcasts", Map.of(), "id"); }
        public Iterable<JSONObject> each(Map<String, ?> query) { return pages("GET", "/v1/broadcasts", query, "id"); }
        /** Write a broadcast. A draft: nothing goes until you send it. `checks` says what is still missing. Permission: `cpaas.broadcasts.manage`, of an account key. */
        public JSONObject create(Map<String, ?> body) { return ask("POST", "/v1/broadcasts", body, null, false, null); }
        /** One broadcast, with its checks or its report. Permission: `cpaas.broadcasts.manage`, of an account key. */
        public JSONObject get(String id) { return ask("GET", "/v1/broadcasts/" + part(id), null, null, false, null); }
        /** Change a draft. Give only what changes; `fields` are given whole. Permission: `cpaas.broadcasts.manage`, of an account key. */
        public JSONObject update(String id, Map<String, ?> body) { return ask("PATCH", "/v1/broadcasts/" + part(id), body, null, false, null); }
        public JSONObject update(String id) { return ask("PATCH", "/v1/broadcasts/" + part(id), Map.of(), null, false, null); }
        /** Remove a draft. Permission: `cpaas.broadcasts.manage`, of an account key. */
        public JSONObject remove(String id) { return ask("DELETE", "/v1/broadcasts/" + part(id), null, null, false, null); }
        /** Send it, now or at a time. Refused with `conflict`, saying why, when a check stops it. Each contact gets a mail of their own, once. If credit or the day's limit runs out on the way it waits, `waiting_reason` says for what, and goes on by itself; when nothing could go for 3 days it is ended. Permission: `cpaas.broadcasts.manage`, of an account key. */
        public JSONObject send(String id, Map<String, ?> body) { return ask("POST", "/v1/broadcasts/" + part(id) + "/send", body, null, false, null); }
        public JSONObject send(String id) { return ask("POST", "/v1/broadcasts/" + part(id) + "/send", Map.of(), null, false, null); }
        /** Take it back, or stop it. A scheduled one is a draft again. One on its way stops: what has gone cannot be called back, and the rest are not sent it. Permission: `cpaas.broadcasts.manage`, of an account key. */
        public JSONObject cancel(String id) { return ask("POST", "/v1/broadcasts/" + part(id) + "/cancel", null, null, false, null); }
        /** Whom it was for, and what became of each. Permission: `cpaas.broadcasts.manage`, of an account key. */
        public JSONObject listRecipients(String id) { return ask("GET", "/v1/broadcasts/" + part(id) + "/recipients", null, null, false, null); }
        public JSONObject listRecipients(String id, Map<String, ?> query) { return ask("GET", "/v1/broadcasts/" + part(id) + "/recipients", null, query, false, null); }
        /** The same, one by one through every page. */
        public Iterable<JSONObject> eachRecipients(String id) { return pages("GET", "/v1/broadcasts/" + part(id) + "/recipients", Map.of(), "id"); }
        public Iterable<JSONObject> eachRecipients(String id, Map<String, ?> query) { return pages("GET", "/v1/broadcasts/" + part(id) + "/recipients", query, "id"); }
    }

    public final class Verify {
        /** Your services. All of them, by id. A service is how the codes of one app look and behave; every sub-account can send by it. Permission: `cpaas.verify.manage`, of an account key. */
        public JSONObject listServices() { return ask("GET", "/v1/verify/services", null, null, false, null); }
        /** Make a service. Permission: `cpaas.verify.manage`, of an account key. */
        public JSONObject createService(Map<String, ?> body) { return ask("POST", "/v1/verify/services", body, null, false, null); }
        /** One service. Permission: `cpaas.verify.manage`, of an account key. */
        public JSONObject getService(String id) { return ask("GET", "/v1/verify/services/" + part(id), null, null, false, null); }
        /** Change a service. Give only what changes. A code already sent keeps its length, its time and its tries. Permission: `cpaas.verify.manage`, of an account key. */
        public JSONObject updateService(String id, Map<String, ?> body) { return ask("PATCH", "/v1/verify/services/" + part(id), body, null, false, null); }
        public JSONObject updateService(String id) { return ask("PATCH", "/v1/verify/services/" + part(id), Map.of(), null, false, null); }
        /** Remove a service. Codes it has sent can no longer be checked. Permission: `cpaas.verify.manage`, of an account key. */
        public JSONObject removeService(String id) { return ask("DELETE", "/v1/verify/services/" + part(id), null, null, false, null); }
        /** Send a code. Ask again and, while the last code can still be used, the same one is sent. At most 5 mails for one code, 30 seconds apart; after too many wrong codes the address waits until that code's time is over. On WhatsApp it goes as any WhatsApp message of yours does (`GET /v1/whatsapp/messages` shows it, with the code hidden). Each of these is refused with `limit_reached`, and Retry-After says how long to wait. No Idempotency-Key is needed. The code is never in our answer or in any log. A test key sends nothing: its code is always 424242 (the digits 42 repeated, as long as the service's codes are). Permission: `cpaas.verify.use`. */
        public JSONObject send(String id, Map<String, ?> body) { return ask("POST", "/v1/verify/" + part(id) + "/send", body, null, false, null); }
        /** Check what the person typed. Let them in only when `valid` is true. A right code works once. When `status` is `denied`, too many wrong ones were tried. `not_found`: no code is waiting for this address, so ask for a new one. Permission: `cpaas.verify.use`. */
        public JSONObject check(String id, Map<String, ?> body) { return ask("POST", "/v1/verify/" + part(id) + "/check", body, null, false, null); }
    }

    public final class Whatsapp {
        /** Send one WhatsApp message. From a connected number of this key’s sub-account. Text, files, Flows and call requests go only within 24 hours of the person’s last message to that number (Meta’s customer service window); at any time, an approved template. The answer is at once: the message waits its turn to go to Meta, and webhooks or GET say what became of it. A live message costs one message of WhatsApp credit, held now, taken once Meta says it was delivered, given back if it fails; without enough the answer is `402`. Needs the WhatsApp permission. Permission: `cpaas.whatsapp.send`. */
        public JSONObject send(Map<String, ?> body) { return ask("POST", "/v1/whatsapp/messages", body, null, true, null); }
        public JSONObject send(Map<String, ?> body, String idempotencyKey) { return ask("POST", "/v1/whatsapp/messages", body, null, true, idempotencyKey); }
        /** The WhatsApp messages of this key’s sub-account. Sent and received, newest first. A live key sees live ones, a test key test ones. Needs the logs permission. Permission: `cpaas.logs.read`. */
        public JSONObject list() { return ask("GET", "/v1/whatsapp/messages", null, null, false, null); }
        public JSONObject list(Map<String, ?> query) { return ask("GET", "/v1/whatsapp/messages", null, query, false, null); }
        /** The same, one by one through every page. */
        public Iterable<JSONObject> each() { return pages("GET", "/v1/whatsapp/messages", Map.of(), "id"); }
        public Iterable<JSONObject> each(Map<String, ?> query) { return pages("GET", "/v1/whatsapp/messages", query, "id"); }
        /** One WhatsApp message, with each step of its journey. Permission: `cpaas.logs.read`. */
        public JSONObject get(String id) { return ask("GET", "/v1/whatsapp/messages/" + part(id), null, null, false, null); }
        /** The file of a message that came in. A link that works for five minutes. Permission: `cpaas.logs.read`. */
        public JSONObject getMedia(String id) { return ask("GET", "/v1/whatsapp/messages/" + part(id) + "/media", null, null, false, null); }
        /** Show the person "typing…" while you write the answer. On a message the person sent, while the chat’s 24-hour window is open: Meta marks it read (blue ticks) and shows "typing…" for 25 seconds, or until your answer goes. Ask again while you still write. Not a message: nothing is kept or charged. A test key’s is checked and goes nowhere. Needs the WhatsApp permission. Permission: `cpaas.whatsapp.send`. */
        public JSONObject showTyping(String id) { return ask("POST", "/v1/whatsapp/messages/" + part(id) + "/typing", null, null, false, null); }
        /** Your WhatsApp numbers, as Meta rates them. The connected numbers this key may send from, each with Meta’s quality rating (`quality`: GREEN, YELLOW, RED; NA until rated) and Meta’s status of it, read from Meta every hour, and the messaging limit of its WhatsApp account — how many different people it may start chats with in 24 hours (`per_day`; -1: no limit) — with what Meta has restricted. Changes come by the `whatsapp.number.*` and `whatsapp.account.*` webhooks. Needs the logs permission. Permission: `cpaas.logs.read`. */
        public JSONObject listNumbers() { return ask("GET", "/v1/whatsapp/numbers", null, null, false, null); }
        public JSONObject listNumbers(Map<String, ?> query) { return ask("GET", "/v1/whatsapp/numbers", null, query, false, null); }
        /** The WhatsApp templates you may send. Those of the WhatsApp accounts of this key’s numbers, by name — all of them (Meta allows 250 an account). `fill` says what a send must give for each. Meta’s changes come by the `whatsapp.template.*` webhooks. Needs the logs permission. Permission: `cpaas.logs.read`. */
        public JSONObject listTemplates() { return ask("GET", "/v1/whatsapp/templates", null, null, false, null); }
        public JSONObject listTemplates(Map<String, ?> query) { return ask("GET", "/v1/whatsapp/templates", null, query, false, null); }
        /** One WhatsApp template. Permission: `cpaas.logs.read`. */
        public JSONObject getTemplate(String id) { return ask("GET", "/v1/whatsapp/templates/" + part(id), null, null, false, null); }
        /** A WhatsApp template’s days: sent, delivered, read, clicks, cost. As Meta counts them (UTC days), copied every night and kept 400 days. Meta counts reads and clicks for 7 days after a message, so the last week still moves. Empty until your company turns template analytics on for the WhatsApp account in the console (Templates). `cost` is in `currency`, the WhatsApp account’s. Needs the logs permission. Permission: `cpaas.logs.read`. */
        public JSONObject templateAnalytics(String id) { return ask("GET", "/v1/whatsapp/templates/" + part(id) + "/analytics", null, null, false, null); }
        public JSONObject templateAnalytics(String id, Map<String, ?> query) { return ask("GET", "/v1/whatsapp/templates/" + part(id) + "/analytics", null, query, false, null); }
        /** Your WhatsApp Flows. The Flows of the WhatsApp accounts of this key’s numbers, by name. Only a PUBLISHED one is sent (type `flow`, or a template’s Flow button). Made, changed and published in the CPaaS console (WhatsApp → Flows); Meta’s changes come by the `whatsapp.flow.*` webhooks. Needs the logs permission. Permission: `cpaas.logs.read`. */
        public JSONObject listFlows() { return ask("GET", "/v1/whatsapp/flows", null, null, false, null); }
        public JSONObject listFlows(Map<String, ?> query) { return ask("GET", "/v1/whatsapp/flows", null, query, false, null); }
        /** One WhatsApp Flow. Permission: `cpaas.logs.read`. */
        public JSONObject getFlow(String id) { return ask("GET", "/v1/whatsapp/flows/" + part(id), null, null, false, null); }
        /** The orders your WhatsApp numbers sent. Each order sent (type `order`, or a template with a Review and Pay button), newest first, with its status and its payment as last known. The money goes from the person to your own payment gateway account, never through Zivyaa. A test key keeps no orders. Needs the logs permission. Permission: `cpaas.logs.read`. */
        public JSONObject listOrders() { return ask("GET", "/v1/whatsapp/orders", null, null, false, null); }
        public JSONObject listOrders(Map<String, ?> query) { return ask("GET", "/v1/whatsapp/orders", null, query, false, null); }
        /** The same, one by one through every page. */
        public Iterable<JSONObject> eachOrders() { return pages("GET", "/v1/whatsapp/orders", Map.of(), "id"); }
        public Iterable<JSONObject> eachOrders(Map<String, ?> query) { return pages("GET", "/v1/whatsapp/orders", query, "id"); }
        /** One WhatsApp order, its payment asked of Meta. By its `id` or your `reference_id`. An order paid through a payment configuration has its payment asked of Meta’s lookup as well (Meta: never trust the webhook alone). An order paid by your UPI link: your gateway tells you the payment; WhatsApp does not. Needs the logs permission. Permission: `cpaas.logs.read`. */
        public JSONObject getOrder(String id) { return ask("GET", "/v1/whatsapp/orders/" + part(id), null, null, false, null); }
        /** Move a WhatsApp order: processing, shipped, completed, canceled. Meta’s order status message: the person sees it on the order in WhatsApp. From pending to any; completed and canceled are its end; a paid order is refunded, not canceled. Needs the WhatsApp permission. Permission: `cpaas.whatsapp.send`. */
        public JSONObject moveOrder(String id, Map<String, ?> body) { return ask("POST", "/v1/whatsapp/orders/" + part(id) + "/status", body, null, false, null); }
        /** Your WhatsApp payment configurations. Your payment gateway accounts linked to the WhatsApp accounts of this key’s numbers (Meta’s payment configurations), by name — what `order.payment.configuration` names. Linked in the CPaaS console (WhatsApp → Payments); Meta’s changes come by `whatsapp.payment_configuration.updated`. Needs the logs permission. Permission: `cpaas.logs.read`. */
        public JSONObject listPaymentConfigurations() { return ask("GET", "/v1/whatsapp/payment-configurations", null, null, false, null); }
        public JSONObject listPaymentConfigurations(Map<String, ?> query) { return ask("GET", "/v1/whatsapp/payment-configurations", null, query, false, null); }
        /** Your WhatsApp catalogues. The catalogues connected to the WhatsApp accounts of this key’s numbers, by Meta’s id — what `product.catalog_id` and `product_list.catalog_id` name. The products themselves are in your catalogue at Meta (Commerce Manager). Added in the CPaaS console (WhatsApp → Catalogue). Needs the logs permission. Permission: `cpaas.logs.read`. */
        public JSONObject listCatalogs() { return ask("GET", "/v1/whatsapp/catalogs", null, null, false, null); }
        public JSONObject listCatalogs(Map<String, ?> query) { return ask("GET", "/v1/whatsapp/catalogs", null, query, false, null); }
        /** The carts people sent from your catalogue. Each cart a person sent from your catalogue on WhatsApp (Meta’s `order` message), newest first; each also comes by `whatsapp.cart.received`. Answer one with an order to pay for (type `order`). Needs the logs permission. Permission: `cpaas.logs.read`. */
        public JSONObject listCarts() { return ask("GET", "/v1/whatsapp/carts", null, null, false, null); }
        public JSONObject listCarts(Map<String, ?> query) { return ask("GET", "/v1/whatsapp/carts", null, query, false, null); }
        /** The same, one by one through every page. */
        public Iterable<JSONObject> eachCarts() { return pages("GET", "/v1/whatsapp/carts", Map.of(), "id"); }
        public Iterable<JSONObject> eachCarts(Map<String, ?> query) { return pages("GET", "/v1/whatsapp/carts", query, "id"); }
        /** What Meta counted and charged for your WhatsApp accounts, by day. Meta’s pricing analytics for the WhatsApp accounts of the key’s sub-account, copied every night and kept 400 days: messages and `cost` by UTC day, country, pricing category (marketing, utility, authentication, service …) and type (`regular` is charged; `free_customer_service`, `free_entry_point` are not). `cost` is Meta’s approximate figure in `currency`, the WhatsApp account’s; null for an account on a Solution Partner’s credit line, for which Meta gives none. Days after `settled_through` may still move. Needs the logs permission. Permission: `cpaas.logs.read`. */
        public JSONObject costs() { return ask("GET", "/v1/whatsapp/costs", null, null, false, null); }
        public JSONObject costs(Map<String, ?> query) { return ask("GET", "/v1/whatsapp/costs", null, query, false, null); }
    }
}
