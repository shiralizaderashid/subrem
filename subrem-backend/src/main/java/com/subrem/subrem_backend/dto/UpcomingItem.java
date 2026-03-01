package com.subrem.subrem_backend.dto;

import lombok.*;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpcomingItem {
    private Long subscriptionId;
    private String subscriptionName;
    private LocalDate date;
    private boolean trialEnd;
}
