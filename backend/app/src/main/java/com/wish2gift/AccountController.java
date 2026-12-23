package com.wish2gift;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class AccountController {

    private static final String PROFILE = """
            SELECT id, email, first_name AS "firstName", last_name AS "lastName", phone,
                   date_of_birth AS "dateOfBirth", address
            FROM users WHERE id = ?""";

    private final JdbcClient db;
    private final Tokens tokens;
    private final BCryptPasswordEncoder passwords = new BCryptPasswordEncoder(12);

    public AccountController(JdbcClient db, Tokens tokens) {
        this.db = db;
        this.tokens = tokens;
    }

    record Register(@NotBlank @Email @Size(max = 255) String email,
                    @NotBlank @Size(min = 8, max = 72)
                    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).*$",
                             message = "needs an uppercase letter, a lowercase letter, a number and a symbol") String password,
                    @NotBlank @Size(max = 50) String firstName,
                    @Size(max = 50) String lastName,
                    @Pattern(regexp = "^$|^[6-9]\\d{9}$", message = "must be a 10 digit Indian mobile number") String phone) {}

    record Login(@NotBlank String email, @NotBlank @Size(max = 72) String password) {}

    record Profile(@NotBlank @Size(max = 50) String firstName, @Size(max = 50) String lastName,
                   @Size(max = 15) String phone, @Size(max = 10) String dateOfBirth,
                   @Size(max = 500) String address) {}

    @GetMapping("/health")
    Map<String, Object> health() {
        return Api.ok("up");
    }

    @PostMapping("/auth/register")
    Map<String, Object> register(@Valid @RequestBody Register r) {
        UUID id;
        try {
            id = db.sql("INSERT INTO users (email, password_hash, first_name, last_name, phone) VALUES (?, ?, ?, ?, ?) RETURNING id")
                    .params(r.email().trim().toLowerCase(), passwords.encode(r.password()), r.firstName().trim(), r.lastName(), r.phone())
                    .query(UUID.class).single();
        } catch (DuplicateKeyException e) {
            throw new ApiException(HttpStatus.CONFLICT, "This email is already registered. Please log in.");
        }
        return session(id);
    }

    @PostMapping("/auth/login")
    Map<String, Object> login(@Valid @RequestBody Login r) {
        var user = db.sql("SELECT id, password_hash FROM users WHERE email = ?")
                .param(r.email().trim().toLowerCase())
                .query().listOfRows().stream().findFirst()
                .filter(row -> passwords.matches(r.password(), (String) row.get("password_hash")))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        return session((UUID) user.get("id"));
    }

    @GetMapping("/users/profile")
    Map<String, Object> profile(@RequestHeader(value = "Authorization", required = false) String auth) {
        return Api.ok(db.sql(PROFILE).param(tokens.require(auth)).query().singleRow());
    }

    @PutMapping("/users/profile")
    Map<String, Object> update(@RequestHeader(value = "Authorization", required = false) String auth,
                               @Valid @RequestBody Profile p) {
        UUID id = tokens.require(auth);
        db.sql("UPDATE users SET first_name = ?, last_name = ?, phone = ?, date_of_birth = ?, address = ? WHERE id = ?")
                .params(p.firstName(), p.lastName(), p.phone(), p.dateOfBirth(), p.address(), id)
                .update();
        return Api.ok(db.sql(PROFILE).param(id).query().singleRow());
    }

    private Map<String, Object> session(UUID id) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("accessToken", tokens.issue(id));
        data.put("refreshToken", "");
        data.put("tokenType", "Bearer");
        data.put("user", db.sql(PROFILE).param(id).query().singleRow());
        return Api.ok(data);
    }
}
