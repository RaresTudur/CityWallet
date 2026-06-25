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
public class BiletResponseDto {
    private UUID id;
    private String evenimentName;
    private String evenimentLocation;
    private LocalDateTime evenimentDate;
    private BigDecimal price;
    private String linie;
    private String tip;
    private String qrCode;
    private String status;
    private LocalDateTime purchasedAt;
}
