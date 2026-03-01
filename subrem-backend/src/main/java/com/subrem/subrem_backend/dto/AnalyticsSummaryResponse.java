package com.subrem.subrem_backend.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsSummaryResponse {

    /** Total monthly spend in user's default currency (sum of subscription amounts converted). */
    private BigDecimal totalMonthlyInDefaultCurrency;

    /** Default currency code. */
    private String defaultCurrency;

    /** Per-subscription breakdown (amount in default currency). */
    private List<SubscriptionSummaryItem> bySubscription;

    /** Upcoming billing/trial end in next 30 days. */
    private List<UpcomingItem> upcoming;
}
