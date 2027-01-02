package com.example.boxtruck;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

// Sends email through Resend (resend.com). Until an API key is set, it does nothing.
@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final RestClient client;
    private final String apiKey;
    private final String from;
    private final String owner;

    public EmailService(
            @Value("${app.email.url:https://api.resend.com/emails}") String url,
            @Value("${app.email.api-key:}") String apiKey,
            @Value("${app.email.from:}") String from,
            @Value("${app.email.owner:}") String owner) {
        SimpleClientHttpRequestFactory requests = new SimpleClientHttpRequestFactory();
        requests.setConnectTimeout(Duration.ofSeconds(5));
        requests.setReadTimeout(Duration.ofSeconds(10));
        this.client = RestClient.builder().baseUrl(url).requestFactory(requests).build();
        this.apiKey = apiKey;
        this.from = from;
        this.owner = owner;
    }

    public boolean isOn() {
        return !apiKey.isBlank() && !from.isBlank() && !owner.isBlank();
    }

    // Runs in the background, so a slow or broken email service never
    // delays a customer or loses a quote. The quote is already saved.
    public void newQuote(Quote quote) {
        if (!isOn()) {
            return;
        }
        CompletableFuture.runAsync(() -> {
            send(owner, quote.getEmail(), "New quote request #" + quote.getId(), ownerMessage(quote));
            send(quote.getEmail(), owner, "We got your quote request #" + quote.getId(), customerMessage(quote));
        });
    }

    private void send(String to, String replyTo, String subject, String text) {
        try {
            client.post()
                    .header("Authorization", "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("from", from, "to", List.of(to), "reply_to", replyTo,
                            "subject", subject, "text", text))
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            // No email addresses in the log, only what went wrong.
            log.warn("Could not send \"{}\": {}", subject, e.getClass().getSimpleName());
        }
    }

    private String ownerMessage(Quote q) {
        return """
                %s%s
                Phone: %s
                Email: %s

                From: %s
                To: %s
                Pickup: %s, %s

                %d pallet(s), %.0f lbs, liftgate: %s
                Details: %s
                """.formatted(q.getContactName(),
                blank(q.getCompanyName()) ? "" : " (" + q.getCompanyName() + ")",
                q.getPhone(), q.getEmail(), q.getPickupAddress(), q.getDeliveryAddress(),
                q.getPickupDate(), q.getTimeWindow().name().toLowerCase(), q.getPalletCount(),
                q.getWeightLbs(), q.isLiftgateNeeded() ? "yes" : "no",
                blank(q.getDetails()) ? "none" : q.getDetails());
    }

    // Repeats only numbers and dates. Anyone can type any email address into the
    // form, so this must not pass a stranger's own words along to someone else.
    private String customerMessage(Quote q) {
        return """
                Thanks for your request. We'll reply to this address with a price or any questions.

                Request: #%d
                Pickup: %s, %s
                Load: %d pallet(s), %.0f lbs

                Nothing is booked yet. To change something, just reply to this email.
                If you didn't ask for a quote, you can ignore this message.

                Goldrunner Logistics
                """.formatted(q.getId(), q.getPickupDate(), q.getTimeWindow().name().toLowerCase(),
                q.getPalletCount(), q.getWeightLbs());
    }

    private boolean blank(String text) {
        return text == null || text.isBlank();
    }
}
