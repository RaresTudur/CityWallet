package com.citywallet.citywallet.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EvenimentCreateDto {

    @NotBlank(message = "Numele evenimentului este obligatoriu")
    private String name;

    @NotBlank(message = "Locația este obligatorie")
    private String location;

    @NotNull(message = "Data evenimentului este obligatorie")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime eventDate;

    @NotNull(message = "Prețul este obligatoriu")
    @DecimalMin(value = "0.0", inclusive = false, message = "Prețul trebuie să fie pozitiv")
    private BigDecimal price;

    @NotNull(message = "Numărul de locuri este obligatoriu")
    @Min(value = 1, message = "Trebuie cel puțin un loc")
    private Integer totalSeats;

    private List<UUID> tagIds = new ArrayList<>();
}
