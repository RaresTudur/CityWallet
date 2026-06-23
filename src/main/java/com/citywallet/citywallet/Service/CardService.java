package com.citywallet.citywallet.Service;


import com.citywallet.citywallet.domain.Card;
import com.citywallet.citywallet.domain.Wallet;
import com.citywallet.citywallet.dto.CardCreateDto;
import com.citywallet.citywallet.dto.CardResponseDto;
import com.citywallet.citywallet.exception.CardTypeAlreadyExists;
import com.citywallet.citywallet.exception.ResourceNotFoundException;
import com.citywallet.citywallet.repository.CardRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class CardService
{
    private final CardRepository cardRepository;
    private final WalletService walletService;
    private final UserService userService;

    private Wallet getCurrentWallet()
    {
        return walletService.getWalletbyUserId(userService.getCurrentUser().getId());
    }

    public CardResponseDto conversion(Card card)
    {
        CardResponseDto cardResponseDto = new CardResponseDto();
        cardResponseDto.setId(card.getId());
        cardResponseDto.setBalance(card.getBalance());
        cardResponseDto.setCurrency(card.getCurrency());
        cardResponseDto.setType(card.getType());
        cardResponseDto.setUpdatedAt(card.getUpdatedAt());
        return cardResponseDto;
    }

    public CardResponseDto createCard(CardCreateDto cardDto)
    {
        Card card = new Card();
        Wallet wallet = getCurrentWallet();
        card.setWallet(wallet);
        card.setCurrency(cardDto.getCurrency());
        card.setBalance(cardDto.getInitialBalance());
        card.setType(cardDto.getType());
        if (cardRepository.findByWalletIdAndType(wallet.getId(), card.getType()).isPresent())
        {
            log.error("Card with type: " + cardDto.getType() + " already exists");
            throw new CardTypeAlreadyExists("Card with type: " + cardDto.getType() + " already exists");
        }
        card.setUpdatedAt(LocalDateTime.now());
        cardRepository.save(card);
        return this.conversion(card);
    }


    public List<CardResponseDto> findAllByWallet()
    {
        return cardRepository.findByWalletId(getCurrentWallet().getId()).stream().map(this::conversion).toList();
    }

    public CardResponseDto findById(UUID cardID)
    {
        return cardRepository.findById(cardID).map(this::conversion).orElseThrow(() -> new ResourceNotFoundException("Card not found"));
    }

}
