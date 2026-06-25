package com.citywallet.citywallet.service;

import com.citywallet.citywallet.Service.BiletService;
import com.citywallet.citywallet.Service.CardService;
import com.citywallet.citywallet.Service.EvenimentService;
import com.citywallet.citywallet.Service.PaymentService;
import com.citywallet.citywallet.Service.UserService;
import com.citywallet.citywallet.domain.AppUser;
import com.citywallet.citywallet.domain.Bilet;
import com.citywallet.citywallet.domain.Card;
import com.citywallet.citywallet.domain.Eveniment;
import com.citywallet.citywallet.domain.Tranzactie;
import com.citywallet.citywallet.dto.BiletCreateDto;
import com.citywallet.citywallet.dto.BiletResponseDto;
import com.citywallet.citywallet.exception.InsufficientBalanceException;
import com.citywallet.citywallet.exception.ResourceNotFoundException;
import com.citywallet.citywallet.repository.BiletRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BiletServiceTest {

    @Mock
    BiletRepository biletRepository;

    @Mock
    UserService userService;

    @Mock
    CardService cardService;

    @Mock
    EvenimentService evenimentService;

    @Mock
    PaymentService paymentService;

    @InjectMocks
    BiletService biletService;

    AppUser user;
    Eveniment eveniment;
    Card card;

    @BeforeEach
    void setUp() {
        user = new AppUser();
        user.setId(UUID.randomUUID());
        eveniment = new Eveniment();
        eveniment.setId(UUID.randomUUID());
        eveniment.setName("Concert Test");
        eveniment.setLocation("Arenele Romane");
        eveniment.setPrice(BigDecimal.valueOf(120));
        eveniment.setAvailableSeats(50);
        eveniment.setBilete(new ArrayList<>());
        card = new Card();
        card.setId(UUID.randomUUID());
        card.setType("PAYMENT");
        card.setBalance(BigDecimal.valueOf(200));
        when(userService.getCurrentUser()).thenReturn(user);
    }

    @Test
    void shouldPurchaseBilet() {
        BiletCreateDto dto = new BiletCreateDto(eveniment.getId(), card.getId());
        when(evenimentService.findEntityById(eveniment.getId())).thenReturn(eveniment);
        when(cardService.findById(card.getId())).thenReturn(card);
        when(paymentService.pay(any(), any(), any(), any())).thenReturn(new Tranzactie());
        BiletResponseDto result = biletService.purchase(dto);
        verify(biletRepository).save(any(Bilet.class));
        assertEquals(49, eveniment.getAvailableSeats());
    }

    @Test
    void shouldThrowWhenNoSeatsAvailable() {
        eveniment.setAvailableSeats(0);
        BiletCreateDto dto = new BiletCreateDto(eveniment.getId(), card.getId());
        when(evenimentService.findEntityById(eveniment.getId())).thenReturn(eveniment);
        assertThrows(InsufficientBalanceException.class, () -> biletService.purchase(dto));
    }

    @Test
    void shouldCancelBilet() {
        UUID id = UUID.randomUUID();
        Bilet bilet = new Bilet();
        bilet.setId(id);
        bilet.setAppUser(user);
        bilet.setStatus("VALABIL");
        bilet.setEveniment(eveniment);
        when(biletRepository.findById(id)).thenReturn(Optional.of(bilet));
        biletService.cancel(id);
        assertEquals("ANULAT", bilet.getStatus());
    }

    @Test
    void shouldThrowWhenCancellingOtherUsersBilet() {
        UUID id = UUID.randomUUID();
        AppUser otherUser = new AppUser();
        otherUser.setId(UUID.randomUUID());
        Bilet bilet = new Bilet();
        bilet.setId(id);
        bilet.setAppUser(otherUser);
        bilet.setEveniment(eveniment);
        when(biletRepository.findById(id)).thenReturn(Optional.of(bilet));
        assertThrows(ResourceNotFoundException.class, () -> biletService.cancel(id));
    }
}
