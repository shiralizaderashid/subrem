package com.subrem.subrem_backend.entity;

import com.subrem.subrem_backend.enums.NotificationType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "custom_reminders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomReminder extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subscription_id", nullable = false)
    private Subscription subscription;

    @Column(name = "days_before", nullable = false)
    private Integer daysBefore;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NotificationType type;
}
