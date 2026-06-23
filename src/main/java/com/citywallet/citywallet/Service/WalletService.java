package com.citywallet.citywallet.Service;

import com.citywallet.citywallet.domain.AppUser;
import com.citywallet.citywallet.domain.Card;
import com.citywallet.citywallet.domain.Wallet;
import com.citywallet.citywallet.dto.CardResponseDto;
import com.citywallet.citywallet.dto.WalletResponseDto;
import com.citywallet.citywallet.exception.ResourceNotFoundException;
import com.citywallet.citywallet.repository.WalletRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class WalletService
{
    private final WalletRepository walletRepository;
    public void createWallet(AppUser user)
    {
        Wallet wallet = new Wallet();
        wallet.setAppUser(user);
        walletRepository.save(wallet);
    }

    public Wallet getWalletbyUserId(UUID id)
    {
        return walletRepository.findByAppUserId(id).orElseThrow(() -> new ResourceNotFoundException("User does not have a Wallet"));
    }

    public WalletResponseDto getWalletResponseDto(UUID id)
    {
        Wallet  wallet = getWalletbyUserId(id);
        List<CardResponseDto> cardResponseDtos = wallet.getCards().stream().map(c -> {
        CardResponseDto dto = new CardResponseDto();
        dto.setId(c.getId());
        dto.setType(c.getType());
        dto.setBalance(c.getBalance());
        dto.setCurrency(c.getCurrency());
        dto.setUpdatedAt(c.getUpdatedAt());
        return dto;
        }).toList();
        WalletResponseDto walletResponseDto = new WalletResponseDto();
        walletResponseDto.setId(wallet.getId());
        walletResponseDto.setCards(cardResponseDtos);
        return walletResponseDto;
    }

}
