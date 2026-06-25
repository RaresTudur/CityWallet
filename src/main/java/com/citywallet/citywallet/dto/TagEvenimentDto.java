package com.citywallet.citywallet.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TagEvenimentDto {
    private UUID id;

    @NotBlank(message = "Numele tag-ului este obligatoriu")
    private String name;
}
