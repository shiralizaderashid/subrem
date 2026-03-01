package com.subrem.subrem_backend.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionSummaryItem {
    private Long subscriptionId;
    private String name;
    private BigDecimal amountInDefaultCurrency;
    private String originalCurrency;
    private Integer billingCycleMonths;
}
