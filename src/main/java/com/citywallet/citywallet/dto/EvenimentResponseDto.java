package com.citywallet.citywallet.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EvenimentResponseDto {
    private UUID id;
    private String name;
    private String location;
    private LocalDateTime eventDate;
    private BigDecimal price;
    private Integer totalSeats;
    private Integer availableSeats;
    private List<String> tagNames;
    private List<UUID> tagIds;
}
