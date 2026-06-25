package com.citywallet.citywallet.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AbonamentCreateDto {
    @NotNull(message = "Selectați un card")
    private UUID cardId;

    @NotBlank(message = "Tipul abonamentului este obligatoriu")
    private String type;
}
