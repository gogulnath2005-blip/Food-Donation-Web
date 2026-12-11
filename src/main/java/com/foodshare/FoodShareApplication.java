package com.foodshare;

import java.time.LocalDateTime;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class FoodShareApplication {
    public static void main(String[] args) { SpringApplication.run(FoodShareApplication.class, args); }

    /** Seeds an admin, a demo restaurant, a demo NGO and one sample donation on first run. */
    @Bean
    CommandLineRunner seed(UserRepository users, DonationRepository donations, TrackingEventRepository events) {
        return args -> {
            if (users.count() > 0) return;
            User admin = mk(users, "Admin", "admin@foodshare.com", "admin123", "ADMIN", "", "FoodShare HQ");
            User r = mk(users, "Saravana Bhavan", "restaurant@demo.com", "demo123", "RESTAURANT", "9840000001", "T. Nagar, Chennai");
            mk(users, "Hope Foundation", "ngo@demo.com", "demo123", "NGO", "9840000002", "Adyar, Chennai");
            Donation d = new Donation();
            d.title = "Veg biryani & raita"; d.description = "Freshly cooked, packed in sealed boxes.";
            d.quantity = "40 meals"; d.location = r.address; d.restaurant = r; d.status = "AVAILABLE";
            d.createdAt = LocalDateTime.now(); d.expiryTime = LocalDateTime.now().plusHours(5);
            donations.save(d);
            TrackingEvent e = new TrackingEvent();
            e.donationId = d.id; e.status = "AVAILABLE"; e.note = "Donation posted"; e.actor = r.name; e.time = LocalDateTime.now();
            events.save(e);
        };
    }

    private User mk(UserRepository repo, String name, String email, String pw, String role, String phone, String addr) {
        User u = new User();
        u.name = name; u.email = email; u.passwordHash = ApiController.hash(pw); u.role = role; u.phone = phone; u.address = addr;
        return repo.save(u);
    }
}
