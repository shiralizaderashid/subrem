package com.subrem.subrem_backend.dto;

import com.subrem.subrem_backend.enums.SubscriptionStatus;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionRequest {

    @NotBlank(message = "Name is required")
    @Size(max = 150)
    private String name;

    @NotNull
    @DecimalMin("0")
    private BigDecimal amount;

    @Size(min = 3, max = 3)
    private String currency;

    @NotNull
    @Min(1)
    private Integer billingCycleMonths;

    private LocalDate nextBillingDate;

    private boolean isTrial;

    private LocalDate trialEndDate;

    private Long cardId;

    private SubscriptionStatus status;
}
