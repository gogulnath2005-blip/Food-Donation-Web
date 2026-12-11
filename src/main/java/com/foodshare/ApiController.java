
package com.foodshare;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
@CrossOrigin(
    origins = {
        "http://localhost:5500",
        "http://127.0.0.1:5500",
        "http://localhost:8081",
        "http://127.0.0.1:8081"
    },
    allowedHeaders = "*",
    methods = {
        RequestMethod.GET,
        RequestMethod.POST,
        RequestMethod.PUT,
        RequestMethod.DELETE,
        RequestMethod.OPTIONS
    }
)
public class ApiController {

    @Autowired
    UserRepository users;

    @Autowired
    DonationRepository donations;

    @Autowired
    TrackingEventRepository events;

    private static final Map<String, User> sessions =
            new ConcurrentHashMap<>();

    private static final String H = "X-Auth-Token";


    // ================= PASSWORD HASH =================

    static String hash(String s) {

        try {

            return HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256")
                    .digest(
                        ("fs::" + s).getBytes(StandardCharsets.UTF_8)
                    )
            );

        } catch (Exception e) {

            throw new RuntimeException(e);
        }
    }


    // ================= ERROR HELPER =================

    static ResponseStatusException err(int code, String msg) {

        return new ResponseStatusException(
            HttpStatus.valueOf(code),
            msg
        );
    }


    // ================= AUTHENTICATION =================

    private User auth(String token, String... roles) {

        User u = token == null ? null : sessions.get(token);

        if (u == null) {
            throw err(401, "Please log in to continue");
        }

        if (roles.length > 0 &&
            !Arrays.asList(roles).contains(u.role)) {

            throw err(403, "You are not allowed to do that");
        }

        return u;
    }


    // ================= REQUIRED FIELD VALIDATION =================

    private String req(Map<String, String> b, String k) {

        String v = b.get(k);

        if (v == null || v.isBlank()) {

            throw err(400, "Please fill in: " + k);
        }

        return v.trim();
    }


    // ================= TRACKING EVENT =================

    private void log(
        Donation d,
        String status,
        String note,
        String actor
    ) {

        TrackingEvent e = new TrackingEvent();

        e.donationId = d.id;
        e.status = status;
        e.note = note;
        e.actor = actor;
        e.time = LocalDateTime.now();

        events.save(e);
    }


    // ==================================================
    // AUTHENTICATION APIs
    // ==================================================


    // ================= REGISTER =================

    @PostMapping("/auth/register")
    public Map<String, Object> register(
        @RequestBody Map<String, String> b
    ) {

        String role = req(b, "role").toUpperCase();

        if (!role.equals("RESTAURANT") &&
            !role.equals("NGO")) {

            throw err(
                400,
                "Role must be RESTAURANT or NGO"
            );
        }

        String email = req(b, "email").toLowerCase();

        if (users.findByEmail(email).isPresent()) {

            throw err(
                409,
                "This email is already registered"
            );
        }

        String password = req(b, "password");

        if (password.length() < 6) {

            throw err(
                400,
                "Password must be at least 6 characters"
            );
        }

        User u = new User();

        u.name = req(b, "name");
        u.email = email;
        u.passwordHash = hash(password);
        u.role = role;
        u.phone = b.getOrDefault("phone", "");
        u.address = req(b, "address");

        users.save(u);

        return session(u);
    }


    // ================= LOGIN =================

    @PostMapping("/auth/login")
    public Map<String, Object> login(
        @RequestBody Map<String, String> b
    ) {

        String email = req(b, "email").toLowerCase();

        String password = req(b, "password");

        User u = users.findByEmail(email)
            .orElseThrow(
                () -> err(401, "Wrong email or password")
            );

        if (!u.passwordHash.equals(hash(password))) {

            throw err(401, "Wrong email or password");
        }

        return session(u);
    }


    // ================= CREATE SESSION =================

    private Map<String, Object> session(User u) {

        String t = UUID.randomUUID().toString();

        sessions.put(t, u);

        return Map.of(
            "token", t,
            "user", u
        );
    }


    // ================= CURRENT USER =================

    @GetMapping("/me")
    public User me(
        @RequestHeader(value = H, required = false) String t
    ) {

        return auth(t);
    }


    // ==================================================
    // PUBLIC STATISTICS
    // ==================================================

    @GetMapping("/stats")
    public Map<String, Object> stats() {

        List<Donation> all = donations.findAll();

        Map<String, Object> m = new LinkedHashMap<>();

        m.put("total", all.size());

        m.put(
            "available",
            all.stream()
                .filter(d -> d.status.equals("AVAILABLE"))
                .count()
        );

        m.put(
            "inTransit",
            all.stream()
                .filter(d ->
                    List.of(
                        "REQUESTED",
                        "ACCEPTED",
                        "PICKED_UP"
                    ).contains(d.status)
                )
                .count()
        );

        m.put(
            "delivered",
            all.stream()
                .filter(d -> d.status.equals("DELIVERED"))
                .count()
        );

        m.put(
            "restaurants",
            users.findAll().stream()
                .filter(u -> u.role.equals("RESTAURANT"))
                .count()
        );

        m.put(
            "ngos",
            users.findAll().stream()
                .filter(u -> u.role.equals("NGO"))
                .count()
        );

        return m;
    }


    // ==================================================
    // DONATION APIs
    // ==================================================


    // ================= CREATE DONATION =================

    @PostMapping("/donations")
    public Donation create(
        @RequestBody Map<String, String> b,
        @RequestHeader(value = H, required = false) String t
    ) {

        User u = auth(t, "RESTAURANT");

        Donation d = new Donation();

        d.title = req(b, "title");

        d.description = b.getOrDefault("description", "");

        d.quantity = req(b, "quantity");

        d.location =
            b.getOrDefault("location", "").isBlank()
                ? u.address
                : b.get("location");

        d.expiryTime =
            LocalDateTime.parse(req(b, "expiryTime"));

        if (d.expiryTime.isBefore(LocalDateTime.now())) {

            throw err(
                400,
                "Expiry time must be in the future"
            );
        }

        d.restaurant = u;
        d.status = "AVAILABLE";
        d.createdAt = LocalDateTime.now();

        donations.save(d);

        log(
            d,
            "AVAILABLE",
            "Donation posted",
            u.name
        );

        return d;
    }


    // ================= AVAILABLE DONATIONS =================

    @GetMapping("/donations/available")
    public List<Donation> available(
        @RequestHeader(value = H, required = false) String t
    ) {

        auth(t);

        LocalDateTime now = LocalDateTime.now();

        return donations
            .findByStatusOrderByCreatedAtDesc("AVAILABLE")
            .stream()
            .filter(d -> d.expiryTime.isAfter(now))
            .collect(Collectors.toList());
    }


    // ================= MY DONATIONS =================

    @GetMapping("/donations/mine")
    public List<Donation> mine(
        @RequestHeader(value = H, required = false) String t
    ) {

        User u = auth(t);

        return switch (u.role) {

            case "RESTAURANT" ->
                donations.findByRestaurantIdOrderByCreatedAtDesc(u.id);

            case "NGO" ->
                donations.findByNgoIdOrderByCreatedAtDesc(u.id);

            default ->
                donations.findAllByOrderByCreatedAtDesc();
        };
    }


    // ================= SINGLE DONATION =================

    @GetMapping("/donations/{id}")
    public Map<String, Object> one(
        @PathVariable Long id,
        @RequestHeader(value = H, required = false) String t
    ) {

        User u = auth(t);

        Donation d = donations.findById(id)
            .orElseThrow(
                () -> err(404, "Donation not found")
            );

        boolean involved =
            u.role.equals("ADMIN") ||
            u.id.equals(d.restaurant.id) ||
            (d.ngo != null && u.id.equals(d.ngo.id)) ||
            (u.role.equals("NGO") &&
                d.status.equals("AVAILABLE"));

        if (!involved) {

            throw err(
                403,
                "You cannot view this donation"
            );
        }

        return Map.of(
            "donation", d,
            "events",
            events.findByDonationIdOrderByTimeAsc(id)
        );
    }


    // ================= REQUEST DONATION =================

    @PostMapping("/donations/{id}/request")
    @Transactional
    public Donation request(
        @PathVariable Long id,
        @RequestHeader(value = H, required = false) String t
    ) {

        User u = auth(t, "NGO");

        Donation d = donations.findById(id)
            .orElseThrow(
                () -> err(404, "Donation not found")
            );

        if (!d.status.equals("AVAILABLE") ||
            d.expiryTime.isBefore(LocalDateTime.now())) {

            throw err(
                409,
                "This food is no longer available"
            );
        }

        d.ngo = u;
        d.status = "REQUESTED";

        log(
            d,
            "REQUESTED",
            "Requested by " + u.name,
            u.name
        );

        return donations.save(d);
    }


    // ================= UPDATE DONATION STATUS =================

    @PostMapping("/donations/{id}/status")
    @Transactional
    public Donation status(
        @PathVariable Long id,
        @RequestBody Map<String, String> b,
        @RequestHeader(value = H, required = false) String t
    ) {

        User u = auth(t);

        Donation d = donations.findById(id)
            .orElseThrow(
                () -> err(404, "Donation not found")
            );

        String to = req(b, "status");

        String from = d.status;

        boolean admin = u.role.equals("ADMIN");

        boolean owner = u.id.equals(d.restaurant.id);

        boolean claimer =
            d.ngo != null && u.id.equals(d.ngo.id);

        boolean open =
            !List.of("DELIVERED", "CANCELLED").contains(from);

        boolean ok =
            (admin && open && List.of("CANCELLED").contains(to)) ||

            (owner && from.equals("REQUESTED") &&
                (to.equals("ACCEPTED") ||
                 to.equals("AVAILABLE"))) ||

            (owner && open && to.equals("CANCELLED")) ||

            (claimer && from.equals("ACCEPTED") &&
                to.equals("PICKED_UP")) ||

            (claimer && from.equals("PICKED_UP") &&
                to.equals("DELIVERED"));

        if (!ok) {

            throw err(
                400,
                "That update is not allowed right now"
            );
        }

        String note = b.getOrDefault("note", "");

        if (to.equals("AVAILABLE")) {

            note =
                "Request declined by restaurant; food is available again";

            d.ngo = null;

        } else if (note.isBlank()) {

            note = switch (to) {

                case "ACCEPTED" ->
                    "Restaurant accepted the request";

                case "PICKED_UP" ->
                    "NGO picked up the food";

                case "DELIVERED" ->
                    "Food delivered to beneficiaries";

                default ->
                    "Donation cancelled";
            };
        }

        d.status = to;

        log(d, to, note, u.name);

        return donations.save(d);
    }


    // ==================================================
    // ADMIN APIs
    // ==================================================


    // ================= ALL USERS =================

    @GetMapping("/admin/users")
    public List<User> allUsers(
        @RequestHeader(value = H, required = false) String t
    ) {

        auth(t, "ADMIN");

        return users.findAll();
    }


    // ================= DELETE DONATION =================

    @DeleteMapping("/admin/donations/{id}")
    @Transactional
    public Map<String, String> delete(
        @PathVariable Long id,
        @RequestHeader(value = H, required = false) String t
    ) {

        auth(t, "ADMIN");

        events.deleteByDonationId(id);

        donations.deleteById(id);

        return Map.of(
            "message",
            "Deleted"
        );
    }
}
