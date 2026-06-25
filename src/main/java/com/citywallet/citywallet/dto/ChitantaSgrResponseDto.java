package com.citywallet.citywallet.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChitantaSgrResponseDto {
    private UUID id;
    private String sgrCode;
    private BigDecimal valoare;
    private String status;
    private String issuerLocation;
    private LocalDateTime redeemedAt;
}
