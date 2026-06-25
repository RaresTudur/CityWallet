package com.citywallet.citywallet.Service;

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
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class BiletService {

    private final BiletRepository biletRepository;
    private final UserService userService;
    private final CardService cardService;
    private final EvenimentService evenimentService;
    private final PaymentService paymentService;

    public BiletResponseDto toDto(Bilet b) {
        BiletResponseDto dto = new BiletResponseDto();
        dto.setId(b.getId());
        dto.setEvenimentName(b.getEveniment().getName());
        dto.setEvenimentLocation(b.getEveniment().getLocation());
        dto.setEvenimentDate(b.getEveniment().getEventDate());
        dto.setPrice(b.getEveniment().getPrice());
        dto.setLinie(b.getLinie());
        dto.setTip(b.getTip());
        dto.setQrCode(b.getQrCode());
        dto.setStatus(b.getStatus());
        dto.setPurchasedAt(b.getPurchasedAt());
        return dto;
    }

    public List<BiletResponseDto> findAllByUser() {
        return biletRepository
                .findByAppUserIdOrderByPurchasedAtDesc(userService.getCurrentUser().getId())
                .stream().map(this::toDto).toList();
    }

    public Page<BiletResponseDto> findAllByUserPaged(Pageable pageable) {
        return biletRepository
                .findByAppUserId(userService.getCurrentUser().getId(), pageable)
                .map(this::toDto);
    }

    public BiletResponseDto purchase(BiletCreateDto dto) {
        AppUser currentUser = userService.getCurrentUser();
        Eveniment eveniment = evenimentService.findEntityById(dto.getEvenimentId());
        if (eveniment.getAvailableSeats() <= 0) {
            throw new InsufficientBalanceException("Nu mai sunt locuri disponibile pentru acest eveniment");
        }
        Card card = cardService.findById(dto.getCardId());
        if (!"PAYMENT".equals(card.getType())) {
            throw new InsufficientBalanceException("Biletele la evenimente pot fi achiziționate doar cu carduri de tip PAYMENT");
        }
        Tranzactie tranzactie = paymentService.pay(
                card, eveniment.getPrice(), "BILET", "Bilet: " + eveniment.getName());
        Bilet bilet = new Bilet();
        bilet.setAppUser(currentUser);
        bilet.setEveniment(eveniment);
        bilet.setTranzactie(tranzactie);
        bilet.setTip("GENERAL");
        bilet.setQrCode(UUID.randomUUID().toString());
        bilet.setStatus("VALABIL");
        bilet.setPurchasedAt(LocalDateTime.now());
        biletRepository.save(bilet);
        eveniment.setAvailableSeats(eveniment.getAvailableSeats() - 1);
        log.info("Bilet purchased: event={}", eveniment.getName());
        return toDto(bilet);
    }

    public void cancel(UUID id) {
        Bilet bilet = biletRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Biletul nu a fost găsit"));
        AppUser currentUser = userService.getCurrentUser();
        if (!bilet.getAppUser().getId().equals(currentUser.getId())) {
            throw new ResourceNotFoundException("Biletul nu aparține utilizatorului curent");
        }
        bilet.setStatus("ANULAT");
        biletRepository.save(bilet);
        Eveniment eveniment = bilet.getEveniment();
        eveniment.setAvailableSeats(eveniment.getAvailableSeats() + 1);
        if (bilet.getTranzactie() != null && bilet.getTranzactie().getCard() != null) {
            paymentService.credit(
                    bilet.getTranzactie().getCard(),
                    eveniment.getPrice(),
                    "REFUND_BILET",
                    "Rambursare bilet: " + eveniment.getName());
        }
        log.info("Bilet cancelled and refunded: id={}, event={}", id, eveniment.getName());
    }
}
