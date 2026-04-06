package com.smartwaste.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

// @Entity = this class maps to a database table
// @Data (Lombok) = auto-generates getters, setters, toString
@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password; // stored as bcrypt hash, never plain text

    @Column(unique = true)
    private String email;

    private String fullName;
    private String phone;
    private String role = "USER"; // USER or ADMIN
}
