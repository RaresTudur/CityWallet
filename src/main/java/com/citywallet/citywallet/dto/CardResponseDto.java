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
public class CardResponseDto {
    private UUID id;
    private String type;
    private BigDecimal balance;
    private String currency;
    private LocalDateTime updatedAt;
    private String maskedNumber;
    private String cardHolder;
    private Integer expiryMonth;
    private Integer expiryYear;
}
