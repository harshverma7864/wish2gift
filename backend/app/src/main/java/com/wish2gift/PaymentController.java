package com.wish2gift;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Map;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class PaymentController {

    private final JdbcClient db;
    private final ObjectMapper json;
    private final String keyId;
    private final String keySecret;
    private final String webhookSecret;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    public PaymentController(JdbcClient db, ObjectMapper json,
                             @Value("${app.razorpay.key-id}") String keyId,
                             @Value("${app.razorpay.key-secret}") String keySecret,
                             @Value("${app.razorpay.webhook-secret}") String webhookSecret) {
        this.db = db;
        this.json = json;
        this.keyId = keyId;
        this.keySecret = keySecret;
        this.webhookSecret = webhookSecret;
    }

    record Order(@NotNull UUID eventId, UUID itemId,
                 @NotNull @DecimalMin("100") @DecimalMax("500000") @Digits(integer = 6, fraction = 2) BigDecimal amount,
                 @NotBlank @Size(max = 100) String contributorName,
                 @NotBlank @Email @Size(max = 255) String contributorEmail,
                 @Size(max = 15) String contributorPhone,
                 @Size(max = 500) String message, boolean anonymous) {}

    record Verification(@NotBlank String razorpayOrderId, @NotBlank String razorpayPaymentId,
                        @NotBlank String razorpaySignature) {}

    @GetMapping({"/events/{eventId}/contribute-details", "/events/{eventId}/items/{itemId}/contribute-details"})
    Map<String, Object> details(@PathVariable UUID eventId, @PathVariable(required = false) UUID itemId) {
        var details = db.sql("SELECT id AS \"eventId\", title AS \"eventName\" FROM events WHERE id = ?")
                .param(eventId).query().listOfRows().stream().findFirst()
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Event not found"));
        if (itemId != null) {
            details.putAll(db.sql("""
                            SELECT i.id AS "itemId", i.name AS "itemName", i.target_amount AS "targetAmount",
                                   (SELECT COALESCE(SUM(amount), 0) FROM contributions WHERE item_id = i.id AND status = 'PAID') AS "collectedAmount"
                            FROM items i WHERE i.id = ? AND i.event_id = ?""")
                    .params(itemId, eventId).query().listOfRows().stream().findFirst()
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Gift not found")));
        }
        return Api.ok(details);
    }

    /** Guests pay the fees on top, so the host receives the full gift amount. */
    @PostMapping("/payments/orders")
    Map<String, Object> order(@Valid @RequestBody Order o) throws IOException, InterruptedException {
        if (keyId.isBlank() || keySecret.isBlank()) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Payments are not set up yet");
        }
        String check = o.itemId() == null ? "SELECT COUNT(*) FROM events WHERE id = ?"
                : "SELECT COUNT(*) FROM items WHERE event_id = ? AND id = ?";
        Object[] args = o.itemId() == null ? new Object[] {o.eventId()} : new Object[] {o.eventId(), o.itemId()};
        if (db.sql(check).params(args).query(Long.class).single() == 0) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Gift not found");
        }

        BigDecimal platform = percent(o.amount(), "0.025");
        BigDecimal gateway = percent(o.amount(), "0.02");
        BigDecimal gst = percent(platform.add(gateway), "0.18");
        BigDecimal total = o.amount().add(platform).add(gateway).add(gst);
        long paise = total.movePointRight(2).longValueExact();

        String basic = Base64.getEncoder().encodeToString((keyId + ":" + keySecret).getBytes(StandardCharsets.UTF_8));
        HttpRequest request = HttpRequest.newBuilder(URI.create("https://api.razorpay.com/v1/orders"))
                .timeout(Duration.ofSeconds(20))
                .header("Authorization", "Basic " + basic)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(Map.of("amount", paise, "currency", "INR"))))
                .build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new ApiException(HttpStatus.BAD_GATEWAY, "Could not start the payment. Please try again.");
        }
        String orderId = json.readTree(response.body()).path("id").asText();

        db.sql("""
                        INSERT INTO contributions (event_id, item_id, guest_name, guest_email, guest_phone, message, anonymous,
                                                   amount, total_paid, razorpay_order_id)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""")
                .params(o.eventId(), o.itemId(), o.contributorName(), o.contributorEmail().trim().toLowerCase(),
                        o.contributorPhone(), o.message(), o.anonymous(), o.amount(), total, orderId)
                .update();
        return Api.ok(Map.of("razorpayOrderId", orderId, "keyId", keyId, "amountInPaise", paise));
    }

    @PostMapping("/payments/verify")
    Map<String, Object> verify(@Valid @RequestBody Verification v) {
        requireSignature(v.razorpayOrderId() + "|" + v.razorpayPaymentId(), keySecret, v.razorpaySignature());
        markPaid(v.razorpayOrderId(), v.razorpayPaymentId());
        return Api.ok(null);
    }

    /** Covers guests who close the page before verification. Subscribe to order.paid. */
    @PostMapping("/payments/webhook")
    Map<String, Object> webhook(@RequestHeader("X-Razorpay-Signature") String signature,
                                @RequestBody byte[] body) throws IOException {
        requireSignature(new String(body, StandardCharsets.UTF_8), webhookSecret, signature);
        JsonNode event = json.readTree(body);
        if ("order.paid".equals(event.path("event").asText())) {
            markPaid(event.at("/payload/order/entity/id").asText(), event.at("/payload/payment/entity/id").asText());
        }
        return Api.ok(null);
    }

    private void markPaid(String orderId, String paymentId) {
        db.sql("UPDATE contributions SET status = 'PAID', razorpay_payment_id = ?, paid_at = now() WHERE razorpay_order_id = ? AND status <> 'PAID'")
                .params(paymentId, orderId).update();
    }

    private static BigDecimal percent(BigDecimal amount, String rate) {
        return amount.multiply(new BigDecimal(rate)).setScale(2, RoundingMode.HALF_UP);
    }

    private static void requireSignature(String payload, String secret, String signature) {
        if (!secret.isBlank()) {
            try {
                Mac mac = Mac.getInstance("HmacSHA256");
                mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
                byte[] expected = HexFormat.of().formatHex(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)))
                        .getBytes(StandardCharsets.UTF_8);
                if (MessageDigest.isEqual(expected, signature.getBytes(StandardCharsets.UTF_8))) {
                    return;
                }
            } catch (GeneralSecurityException e) {
                throw new IllegalStateException(e);
            }
        }
        throw new ApiException(HttpStatus.BAD_REQUEST, "Payment could not be verified");
    }
}
