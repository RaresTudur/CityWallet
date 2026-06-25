package com.citywallet.citywallet.dto;

import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@RequiredArgsConstructor
public class WalletResponseDto
{
    private UUID id;
    private List<CardResponseDto> cards;
}