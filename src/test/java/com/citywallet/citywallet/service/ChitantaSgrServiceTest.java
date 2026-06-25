package com.citywallet.citywallet.service;

import com.citywallet.citywallet.Service.CardService;
import com.citywallet.citywallet.Service.ChitantaSgrService;
import com.citywallet.citywallet.Service.PaymentService;
import com.citywallet.citywallet.Service.UserService;
import com.citywallet.citywallet.domain.AppUser;
import com.citywallet.citywallet.domain.Card;
import com.citywallet.citywallet.domain.ChitantaSgr;
import com.citywallet.citywallet.domain.Tranzactie;
import com.citywallet.citywallet.dto.ChitantaSgrCreateDto;
import com.citywallet.citywallet.repository.ChitantaSgrRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class ChitantaSgrServiceTest {

    @Mock
    ChitantaSgrRepository chitantaSgrRepository;

    @Mock
    UserService userService;

    @Mock
    CardService cardService;

    @Mock
    PaymentService paymentService;

    @InjectMocks
    ChitantaSgrService chitantaSgrService;

    AppUser user;
    Card paymentCard;

    @BeforeEach
    void setUp() {
        user = new AppUser();
        user.setId(UUID.randomUUID());
        paymentCard = new Card();
        paymentCard.setId(UUID.randomUUID());
        paymentCard.setType("PAYMENT");
        paymentCard.setBalance(BigDecimal.valueOf(50));
        when(userService.getCurrentUser()).thenReturn(user);
    }

    @Test
    void shouldRedeemChitanta() {
        ChitantaSgrCreateDto dto = new ChitantaSgrCreateDto("SGR-1234", BigDecimal.valueOf(2.5), "Kaufland");
        when(chitantaSgrRepository.findBySgrCode("SGR-1234")).thenReturn(Optional.empty());
        when(cardService.findPaymentCard()).thenReturn(paymentCard);
        when(paymentService.credit(any(), any(), any(), any())).thenReturn(new Tranzactie());
        chitantaSgrService.redeem(dto);
        verify(chitantaSgrRepository).save(any(ChitantaSgr.class));
    }

    @Test
    void shouldThrowWhenDuplicateSgrCode() {
        ChitantaSgrCreateDto dto = new ChitantaSgrCreateDto("SGR-DUPE", BigDecimal.valueOf(1.0), "Mega");
        when(chitantaSgrRepository.findBySgrCode("SGR-DUPE")).thenReturn(Optional.of(new ChitantaSgr()));
        assertThrows(IllegalArgumentException.class, () -> chitantaSgrService.redeem(dto));
    }

}
