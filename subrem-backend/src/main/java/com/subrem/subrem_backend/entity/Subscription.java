package com.subrem.subrem_backend.entity;

import com.subrem.subrem_backend.enums.SubscriptionStatus;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "subscriptions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Subscription extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(length = 3)
    private String currency;

    @Column(name = "billing_cycle_months", nullable = false)
    private Integer billingCycleMonths = 1;

    @Column(name = "next_billing_date")
    private LocalDate nextBillingDate;

    @Column(name = "is_trial", nullable = false)
    private boolean isTrial = false;

    @Column(name = "trial_end_date")
    private LocalDate trialEndDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "card_id")
    private Card card;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private SubscriptionStatus status = SubscriptionStatus.ACTIVE;
}
