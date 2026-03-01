package com.subrem.subrem_backend.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "user_settings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserSettings extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "email_notif", nullable = false)
    private boolean emailNotif = true;

    @Column(name = "push_notif", nullable = false)
    private boolean pushNotif = true;

    @Column(name = "sms_notif", nullable = false)
    private boolean smsNotif = false;
}
