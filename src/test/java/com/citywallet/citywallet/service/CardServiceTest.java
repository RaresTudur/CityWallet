package com.citywallet.citywallet.service;

import com.citywallet.citywallet.Service.CardService;
import com.citywallet.citywallet.Service.UserService;
import com.citywallet.citywallet.Service.WalletService;
import com.citywallet.citywallet.domain.AppUser;
import com.citywallet.citywallet.domain.Card;
import com.citywallet.citywallet.domain.Wallet;
import com.citywallet.citywallet.dto.CardCreateDto;
import com.citywallet.citywallet.dto.CardResponseDto;
import com.citywallet.citywallet.exception.CardTypeAlreadyExists;
import com.citywallet.citywallet.exception.InsufficientBalanceException;
import com.citywallet.citywallet.exception.ResourceNotFoundException;
import com.citywallet.citywallet.repository.CardRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class CardServiceTest {

    @Mock
    CardRepository cardRepository;

    @Mock
    WalletService walletService;

    @Mock
    UserService userService;

    @InjectMocks
    CardService cardService;

    AppUser user;
    Wallet wallet;

    @BeforeEach
    void setUp() {
        user = new AppUser();
        user.setId(UUID.randomUUID());
        user.setEmail("test@test.com");
        wallet = new Wallet();
        wallet.setId(UUID.randomUUID());
        wallet.setAppUser(user);
        when(userService.getCurrentUser()).thenReturn(user);
        when(walletService.getWalletbyUserId(user.getId())).thenReturn(wallet);
    }

    private CardCreateDto validDto(String type) {
        return new CardCreateDto(type, BigDecimal.valueOf(100), "RON",
                "1234567890123456", "Ion Popescu", 12, 2027, "123");
    }

    @Test
    void shouldCreateCardSuccessfully() {
        when(cardRepository.findByWalletIdAndType(wallet.getId(), "PAYMENT")).thenReturn(Optional.empty());
        CardResponseDto result = cardService.createCard(validDto("PAYMENT"));
        verify(cardRepository).save(any(Card.class));
        assertEquals("PAYMENT", result.getType());
    }

    @Test
    void shouldThrowWhenDuplicateCardType() {
        Card existing = new Card();
        when(cardRepository.findByWalletIdAndType(wallet.getId(), "STB")).thenReturn(Optional.of(existing));
        assertThrows(CardTypeAlreadyExists.class, () -> cardService.createCard(validDto("STB")));
    }

    @Test
    void shouldMaskCardNumberInResponse() {
        when(cardRepository.findByWalletIdAndType(any(), any())).thenReturn(Optional.empty());
        CardResponseDto result = cardService.createCard(validDto("PAYMENT"));
        assertEquals("•••• •••• •••• 3456", result.getMaskedNumber());
    }

    @Test
    void shouldStoreCardHolderInUpperCase() {
        when(cardRepository.findByWalletIdAndType(any(), any())).thenReturn(Optional.empty());
        CardResponseDto result = cardService.createCard(
                new CardCreateDto("PAYMENT", BigDecimal.valueOf(100), "RON",
                        "1234567890123456", "ion popescu", 12, 2027, "123"));
        assertEquals("ION POPESCU", result.getCardHolder());
    }

    @Test
    void shouldMapExpiryFieldsInResponse() {
        when(cardRepository.findByWalletIdAndType(any(), any())).thenReturn(Optional.empty());
        CardResponseDto result = cardService.createCard(validDto("PAYMENT"));
        assertEquals(12, result.getExpiryMonth());
        assertEquals(2027, result.getExpiryYear());
    }

    @Test
    void shouldDebitCard() {
        Card card = new Card();
        card.setCurrency("RON");
        card.setBalance(BigDecimal.valueOf(100));
        card.setTranzactii(new ArrayList<>());
        cardService.updateCard(card, BigDecimal.valueOf(45));
        assertEquals(new BigDecimal("55.00"), card.getBalance());
    }

    @Test
    void shouldDebitCardWithEurConversion() {
        // 45 RON * 0.2008 = 9.04 EUR
        Card card = new Card();
        card.setCurrency("EUR");
        card.setBalance(BigDecimal.valueOf(50));
        card.setTranzactii(new ArrayList<>());
        cardService.updateCard(card, BigDecimal.valueOf(45));
        assertEquals(new BigDecimal("40.96"), card.getBalance());
    }

    @Test
    void shouldThrowWhenInsufficientBalance() {
        Card card = new Card();
        card.setCurrency("RON");
        card.setBalance(BigDecimal.valueOf(10));
        assertThrows(InsufficientBalanceException.class,
                () -> cardService.updateCard(card, BigDecimal.valueOf(45)));
    }

    @Test
    void shouldCreditCard() {
        Card card = new Card();
        card.setCurrency("RON");
        card.setBalance(BigDecimal.valueOf(50));
        cardService.creditCard(card, BigDecimal.valueOf(10));
        assertEquals(new BigDecimal("60.00"), card.getBalance());
    }

    @Test
    void shouldDeleteCardWithNoTransactions() {
        Card card = new Card();
        card.setId(UUID.randomUUID());
        card.setWallet(wallet);
        card.setTranzactii(new ArrayList<>());
        when(cardRepository.findById(card.getId())).thenReturn(Optional.of(card));

        cardService.deleteCard(card.getId());

        verify(cardRepository).deleteById(card.getId());
    }

    @Test
    void shouldThrowWhenCardBelongsToDifferentWallet() {
        Wallet otherWallet = new Wallet();
        otherWallet.setId(UUID.randomUUID());
        Card card = new Card();
        card.setId(UUID.randomUUID());
        card.setWallet(otherWallet);
        when(cardRepository.findById(card.getId())).thenReturn(Optional.of(card));

        assertThrows(ResourceNotFoundException.class, () -> cardService.deleteCard(card.getId()));
        verify(cardRepository, never()).delete(any());
    }

    @Test
    void shouldDeleteCardById() {
        Card card = new Card();
        card.setId(UUID.randomUUID());
        card.setWallet(wallet);
        card.setTranzactii(new ArrayList<>());
        when(cardRepository.findById(card.getId())).thenReturn(Optional.of(card));

        cardService.deleteCard(card.getId());

        verify(cardRepository).deleteById(card.getId());
    }

    @Test
    void shouldTopUpCard() {
        Card card = new Card();
        card.setId(UUID.randomUUID());
        card.setWallet(wallet);
        card.setCurrency("RON");
        card.setBalance(BigDecimal.valueOf(100));
        when(cardRepository.findById(card.getId())).thenReturn(Optional.of(card));

        cardService.topUp(card.getId(), BigDecimal.valueOf(50));

        assertEquals(new BigDecimal("150.00"), card.getBalance());
        verify(cardRepository).save(card);
    }

    @Test
    void shouldThrowWhenTopUpAmountTooSmall() {
        UUID cardId = UUID.randomUUID();
        assertThrows(IllegalArgumentException.class,
                () -> cardService.topUp(cardId, BigDecimal.valueOf(0.5)));
    }

    @Test
    void shouldThrowWhenTopUpCardBelongsToDifferentWallet() {
        Wallet otherWallet = new Wallet();
        otherWallet.setId(UUID.randomUUID());
        Card card = new Card();
        card.setId(UUID.randomUUID());
        card.setWallet(otherWallet);
        when(cardRepository.findById(card.getId())).thenReturn(Optional.of(card));

        assertThrows(ResourceNotFoundException.class,
                () -> cardService.topUp(card.getId(), BigDecimal.valueOf(100)));
    }

    @Test
    void shouldReturnOnlyPaymentCards() {
        Card payment = new Card(); payment.setType("PAYMENT");
        Card stb = new Card();     stb.setType("STB");
        Card metro = new Card();   metro.setType("METROREX");
        when(cardRepository.findByWalletId(wallet.getId())).thenReturn(List.of(payment, stb, metro));

        List<CardResponseDto> result = cardService.findPaymentCardsByWallet();

        assertEquals(1, result.size());
        assertEquals("PAYMENT", result.get(0).getType());
    }
}
