package com.foodshare;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class TrackingEvent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    public Long donationId;
    public String status;
    public String note;
    public String actor;
    public LocalDateTime time;
}
