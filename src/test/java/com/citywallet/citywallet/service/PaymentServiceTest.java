package com.citywallet.citywallet.service;

import com.citywallet.citywallet.Service.CardService;
import com.citywallet.citywallet.Service.PaymentService;
import com.citywallet.citywallet.Service.UserService;
import com.citywallet.citywallet.domain.AppUser;
import com.citywallet.citywallet.domain.Card;
import com.citywallet.citywallet.domain.Tranzactie;
import com.citywallet.citywallet.exception.InsufficientBalanceException;
import com.citywallet.citywallet.repository.TranzactieRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PaymentServiceTest {

    @Mock
    TranzactieRepository tranzactieRepository;

    @Mock
    UserService userService;

    @Mock
    CardService cardService;

    @InjectMocks
    PaymentService paymentService;

    AppUser user;
    Card card;

    @BeforeEach
    void setUp() {
        user = new AppUser();
        user.setId(UUID.randomUUID());
        card = new Card();
        card.setId(UUID.randomUUID());
        card.setBalance(BigDecimal.valueOf(200));
        card.setType("PAYMENT");
    }

    @Test
    void shouldProcessPayment() {
        Tranzactie result = paymentService.pay(card, BigDecimal.valueOf(45), "ABONAMENT", "Test");
        verify(tranzactieRepository).save(any(Tranzactie.class));
        assertNotNull(result);
        assertEquals("DEBIT", result.getType());
        assertEquals("COMPLETED", result.getStatus());
    }

    @Test
    void shouldThrowWhenInsufficientBalance() {
        doThrow(new InsufficientBalanceException("Sold insuficient"))
                .when(cardService).updateCard(any(), any());
        assertThrows(InsufficientBalanceException.class,
                () -> paymentService.pay(card, BigDecimal.valueOf(500), "ABONAMENT", "Test"));
    }

    @Test
    void shouldProcessCredit() {
        Tranzactie result = paymentService.credit(card, BigDecimal.valueOf(2.5), "SGR", "Test SGR");
        verify(tranzactieRepository).save(any(Tranzactie.class));
        assertEquals("CREDIT", result.getType());
    }
}
