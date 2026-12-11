package com.foodshare;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity @Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) public Long id;
    public String name;
    @Column(unique = true) public String email;
    @JsonIgnore public String passwordHash;
    public String role;   // RESTAURANT | NGO | ADMIN
    public String phone;
    public String address;
}
