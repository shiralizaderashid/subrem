package com.subrem.subrem_backend.dto;

import com.subrem.subrem_backend.enums.SubscriptionStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionResponse {

    private Long id;
    private String name;
    private BigDecimal amount;
    private String currency;
    private Integer billingCycleMonths;
    private LocalDate nextBillingDate;
    private boolean trial;
    private LocalDate trialEndDate;
    private Long cardId;
    private String cardLastFour;
    private SubscriptionStatus status;
    private LocalDateTime createdAt;
    private List<CustomReminderResponse> reminders;
    private List<SplitCostResponse> splitCosts;
}
