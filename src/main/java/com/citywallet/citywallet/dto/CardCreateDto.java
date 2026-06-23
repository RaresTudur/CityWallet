package com.citywallet.citywallet.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CardCreateDto {
    private String type;
    private BigDecimal initialBalance;
    private String currency;
}
