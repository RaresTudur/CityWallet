package com.citywallet.citywallet.dto;


import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@RequiredArgsConstructor
public class AbonamentResponseDto
{
    private UUID id;
    private String type;
    private LocalDate validFrom;
    private LocalDate validUntil;
    private boolean isValid;
    private String qrCode;
}
