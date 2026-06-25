package com.citywallet.citywallet.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BiletCreateDto {
    @NotNull(message = "Evenimentul este obligatoriu")
    private UUID evenimentId;

    @NotNull(message = "Selectați un card")
    private UUID cardId;
}
