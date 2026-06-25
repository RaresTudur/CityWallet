package com.citywallet.citywallet.service;

import com.citywallet.citywallet.Service.AbonamentService;
import com.citywallet.citywallet.Service.CardService;
import com.citywallet.citywallet.Service.PaymentService;
import com.citywallet.citywallet.Service.UserService;
import com.citywallet.citywallet.domain.Abonament;
import com.citywallet.citywallet.domain.AppUser;
import com.citywallet.citywallet.domain.Card;
import com.citywallet.citywallet.domain.Tranzactie;
import com.citywallet.citywallet.dto.AbonamentCreateDto;
import com.citywallet.citywallet.dto.AbonamentResponseDto;
import com.citywallet.citywallet.exception.InsufficientBalanceException;
import com.citywallet.citywallet.repository.AbonamentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AbonamentServiceTest {

    @Mock
    AbonamentRepository abonamentRepository;

    @Mock
    UserService userService;

    @Mock
    CardService cardService;

    @Mock
    PaymentService paymentService;

    @InjectMocks
    AbonamentService abonamentService;

    AppUser user;
    Card stbCard;

    @BeforeEach
    void setUp() {
        user = new AppUser();
        user.setId(UUID.randomUUID());
        stbCard = new Card();
        stbCard.setId(UUID.randomUUID());
        stbCard.setType("STB");
        stbCard.setBalance(BigDecimal.valueOf(100));
        lenient().when(userService.getCurrentUser()).thenReturn(user);
    }

    @Test
    void shouldPurchaseAbonamentBus() {
        AbonamentCreateDto dto = new AbonamentCreateDto(stbCard.getId(), "BUS");
        when(cardService.findById(stbCard.getId())).thenReturn(stbCard);
        Tranzactie tranzactie = new Tranzactie();
        when(paymentService.pay(any(), any(), any(), any())).thenReturn(tranzactie);
        AbonamentResponseDto result = abonamentService.purchaseAbonament(dto);
        verify(abonamentRepository).save(any(Abonament.class));
        assertEquals("BUS", result.getType());
    }

    @Test
    void shouldThrowWhenCardIncompatibleWithAbonament() {
        Card metrorexCard = new Card();
        metrorexCard.setId(UUID.randomUUID());
        metrorexCard.setType("METROREX");
        AbonamentCreateDto dto = new AbonamentCreateDto(metrorexCard.getId(), "BUS");
        when(cardService.findById(metrorexCard.getId())).thenReturn(metrorexCard);
        assertThrows(InsufficientBalanceException.class, () -> abonamentService.purchaseAbonament(dto));
    }

    @Test
    void shouldRejectTramWithMetrorexCard() {
        Card metrorexCard = new Card();
        metrorexCard.setId(UUID.randomUUID());
        metrorexCard.setType("METROREX");
        AbonamentCreateDto dto = new AbonamentCreateDto(metrorexCard.getId(), "TRAM");
        when(cardService.findById(metrorexCard.getId())).thenReturn(metrorexCard);
        assertThrows(InsufficientBalanceException.class, () -> abonamentService.purchaseAbonament(dto));
    }

    @Test
    void shouldAcceptMetroWithPaymentCard() {
        Card paymentCard = new Card();
        paymentCard.setId(UUID.randomUUID());
        paymentCard.setType("PAYMENT");
        paymentCard.setBalance(BigDecimal.valueOf(100));
        AbonamentCreateDto dto = new AbonamentCreateDto(paymentCard.getId(), "METRO");
        when(cardService.findById(paymentCard.getId())).thenReturn(paymentCard);
        when(paymentService.pay(any(), any(), any(), any())).thenReturn(new Tranzactie());
        abonamentService.purchaseAbonament(dto);
        verify(abonamentRepository).save(any(Abonament.class));
    }

    @Test
    void shouldExpireActiveAbonamente() {
        Abonament a1 = new Abonament();
        a1.setStatus("ACTIV");
        a1.setTip("BUS");

        Abonament a2 = new Abonament();
        a2.setStatus("ACTIV");
        a2.setTip("METRO");

        when(abonamentRepository.findByStatusAndValidUntilBefore(eq("ACTIV"), any(LocalDate.class)))
                .thenReturn(List.of(a1, a2));

        abonamentService.expireAbonamente();

        assertEquals("EXPIRAT", a1.getStatus());
        assertEquals("EXPIRAT", a2.getStatus());
        verify(abonamentRepository).saveAll(List.of(a1, a2));
    }

    @Test
    void shouldDoNothingWhenNoAbonamenteExpired() {
        when(abonamentRepository.findByStatusAndValidUntilBefore(eq("ACTIV"), any(LocalDate.class)))
                .thenReturn(Collections.emptyList());

        abonamentService.expireAbonamente();

        verify(abonamentRepository).saveAll(Collections.emptyList());
    }
}
