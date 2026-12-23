package com.wish2gift;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/events")
public class EventController {

    private static final String EVENT = """
            SELECT e.id, e.title AS "eventName", e.title_hindi AS "eventNameHi", e.event_type AS "eventType",
                   e.event_date::text AS "eventDate", e.venue, e.description, e.description_hindi AS "descriptionHi",
                   u.first_name AS "hostName", 'PUBLISHED' AS status,
                   (SELECT COALESCE(SUM(c.amount), 0) FROM contributions c WHERE c.event_id = e.id AND c.status = 'PAID') AS "totalCollected",
                   (SELECT COALESCE(SUM(i.target_amount), 0) FROM items i WHERE i.event_id = e.id) AS "totalTarget",
                   (SELECT COUNT(DISTINCT c.guest_email) FROM contributions c WHERE c.event_id = e.id AND c.status = 'PAID') AS "guestCount"
            FROM events e JOIN users u ON u.id = e.host_id""";

    private static final String ITEMS = """
            SELECT i.id, i.name AS "itemName", i.name_hindi AS "itemNameHi", i.description,
                   i.target_amount AS "targetAmount", i.item_type AS "itemType",
                   COALESCE(SUM(c.amount), 0) AS "collectedAmount", COUNT(c.id) AS contributors
            FROM items i LEFT JOIN contributions c ON c.item_id = i.id AND c.status = 'PAID'
            WHERE i.event_id = ?
            GROUP BY i.id ORDER BY i.position""";

    private final JdbcClient db;
    private final Tokens tokens;

    public EventController(JdbcClient db, Tokens tokens) {
        this.db = db;
        this.tokens = tokens;
    }

    record Item(@NotBlank @Size(max = 200) String itemName, @Size(max = 200) String itemNameHi,
                @Size(max = 1000) String description,
                @NotNull @DecimalMin("100") @DecimalMax("10000000") BigDecimal targetAmount,
                @NotNull @Pattern(regexp = "CASH_FUND|GIFT_ITEM|EXPERIENCE|CHARITY") String itemType) {}

    record NewEvent(@NotBlank @Size(max = 200) String title, @Size(max = 200) String titleHindi,
                    @NotNull @Pattern(regexp = "WEDDING|ENGAGEMENT|BIRTHDAY|ANNIVERSARY|BABY_SHOWER|HOUSEWARMING|OTHER") String eventType,
                    @NotNull @FutureOrPresent LocalDate eventDate, @Size(max = 200) String venueName,
                    @Size(max = 2000) String description, @Size(max = 2000) String descriptionHindi,
                    @Size(max = 50) List<@Valid Item> wishlistItems) {}

    record Rsvp(@NotBlank @Size(max = 100) String guestName, @NotBlank @Email @Size(max = 255) String email,
                @Size(max = 15) String phone,
                @NotNull @Pattern(regexp = "ATTENDING|NOT_ATTENDING|MAYBE") String status,
                @Min(1) @Max(10) int numberOfGuests, @Size(max = 500) String message) {}

    @PostMapping
    @Transactional
    Map<String, Object> create(@RequestHeader(value = "Authorization", required = false) String auth,
                               @Valid @RequestBody NewEvent e) {
        UUID id = db.sql("""
                        INSERT INTO events (host_id, title, title_hindi, event_type, event_date, venue, description, description_hindi)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?) RETURNING id""")
                .params(tokens.require(auth), e.title(), e.titleHindi(), e.eventType(), e.eventDate(),
                        e.venueName(), e.description(), e.descriptionHindi())
                .query(UUID.class).single();
        List<Item> items = e.wishlistItems() == null ? List.of() : e.wishlistItems();
        for (int position = 0; position < items.size(); position++) {
            Item i = items.get(position);
            db.sql("INSERT INTO items (event_id, name, name_hindi, description, target_amount, item_type, position) VALUES (?, ?, ?, ?, ?, ?, ?)")
                    .params(id, i.itemName(), i.itemNameHi(), i.description(), i.targetAmount(), i.itemType(), position)
                    .update();
        }
        return Api.ok(Map.of("id", id));
    }

    @GetMapping("/my")
    Map<String, Object> mine(@RequestHeader(value = "Authorization", required = false) String auth) {
        var events = db.sql(EVENT + " WHERE e.host_id = ? ORDER BY e.created_at DESC LIMIT 100")
                .param(tokens.require(auth)).query().listOfRows();
        return Api.ok(Map.of("content", events));
    }

    /** Public: guests open this from the shared link. No guest contact details are returned. */
    @GetMapping("/{eventId}")
    Map<String, Object> get(@PathVariable UUID eventId) {
        Map<String, Object> event = find(eventId);
        event.put("wishlistItems", db.sql(ITEMS).param(eventId).query().listOfRows());
        return Api.ok(event);
    }

    @PostMapping("/{eventId}/rsvp")
    Map<String, Object> rsvp(@PathVariable UUID eventId, @Valid @RequestBody Rsvp r) {
        find(eventId);
        try {
            db.sql("INSERT INTO rsvps (event_id, guest_name, email, phone, status, guest_count, message) VALUES (?, ?, ?, ?, ?, ?, ?)")
                    .params(eventId, r.guestName(), r.email().trim().toLowerCase(), r.phone(), r.status(), r.numberOfGuests(), r.message())
                    .update();
        } catch (DuplicateKeyException e) {
            throw new ApiException(HttpStatus.CONFLICT, "A reply has already been sent for this email");
        }
        return Api.ok(null);
    }

    /** Host only. */
    @GetMapping("/{eventId}/guests")
    Map<String, Object> guests(@RequestHeader(value = "Authorization", required = false) String auth,
                               @PathVariable UUID eventId) {
        UUID user = tokens.require(auth);
        db.sql("SELECT id FROM events WHERE id = ? AND host_id = ?").params(eventId, user)
                .query(UUID.class).optional()
                .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "Only the host can see this"));
        return Api.ok(Map.of(
                "rsvps", db.sql("SELECT guest_name AS \"guestName\", email, phone, status, guest_count AS \"guestCount\", message FROM rsvps WHERE event_id = ? ORDER BY created_at")
                        .param(eventId).query().listOfRows(),
                "gifts", db.sql("SELECT guest_name AS \"guestName\", guest_email AS email, amount, message, anonymous, paid_at::text AS \"paidAt\" FROM contributions WHERE event_id = ? AND status = 'PAID' ORDER BY paid_at")
                        .param(eventId).query().listOfRows()));
    }

    private Map<String, Object> find(UUID eventId) {
        return db.sql(EVENT + " WHERE e.id = ?").param(eventId).query().listOfRows().stream().findFirst()
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Event not found"));
    }
}
