package com.subrem.subrem_backend.dto;

import com.subrem.subrem_backend.enums.NotificationType;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomReminderResponse {
    private Long id;
    private Integer daysBefore;
    private NotificationType type;
}
