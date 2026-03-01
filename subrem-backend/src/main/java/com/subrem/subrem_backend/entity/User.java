package com.subrem.subrem_backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    /** Null for OAuth-only users (Google/Apple). */
    @Column(name = "password_hash")
    private String password;

    @Column(name = "default_currency", length = 3)
    private String defaultCurrency = "USD";

    @Column(length = 50)
    private String timezone = "UTC";
    
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private UserSettings settings;
}
