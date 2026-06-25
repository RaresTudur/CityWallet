package com.citywallet.citywallet.dto;


import com.citywallet.citywallet.domain.Card;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TranzactieDto
{
    private UUID id;
    private BigDecimal amount;
    private Card card;
    private String type;
    private String category;
    private String status;
    private String description;
    private LocalDateTime createdAt;
}
