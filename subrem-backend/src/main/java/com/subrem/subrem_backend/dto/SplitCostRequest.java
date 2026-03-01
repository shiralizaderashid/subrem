package com.subrem.subrem_backend.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SplitCostRequest {

    @NotBlank
    @Size(max = 100)
    private String friendName;

    @NotNull
    @DecimalMin("0")
    private BigDecimal splitAmount;
}
