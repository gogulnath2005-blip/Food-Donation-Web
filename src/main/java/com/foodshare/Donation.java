package com.foodshare;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Donation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    public String title;
    @Column(length = 1000) public String description;
    public String quantity;
    public String location;
    public LocalDateTime expiryTime;
    public LocalDateTime createdAt;
    /** AVAILABLE -> REQUESTED -> ACCEPTED -> PICKED_UP -> DELIVERED (or CANCELLED) */
    public String status;
    @ManyToOne public User restaurant;
    @ManyToOne public User ngo;
}
