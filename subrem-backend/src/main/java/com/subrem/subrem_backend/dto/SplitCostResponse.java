package com.subrem.subrem_backend.dto;

import lombok.*;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SplitCostResponse {
    private Long id;
    private String friendName;
    private BigDecimal splitAmount;
}
