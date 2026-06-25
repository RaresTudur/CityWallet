package com.citywallet.citywallet.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChitantaSgrCreateDto {
    @NotBlank(message = "Codul chitanței este obligatoriu")
    private String sgrCode;

    @NotNull(message = "Valoarea este obligatorie")
    @DecimalMin(value = "0.01", message = "Valoarea trebuie să fie pozitivă")
    private BigDecimal valoare;

    @NotBlank(message = "Locația este obligatorie")
    private String issuerLocation;
}
