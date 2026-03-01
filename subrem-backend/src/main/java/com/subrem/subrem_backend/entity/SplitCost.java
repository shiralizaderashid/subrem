package com.subrem.subrem_backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "split_costs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SplitCost extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subscription_id", nullable = false)
    private Subscription subscription;

    @Column(name = "friend_name", nullable = false, length = 100)
    private String friendName;

    @Column(name = "split_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal splitAmount;
}
