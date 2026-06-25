package com.citywallet.citywallet.Service;

import com.citywallet.citywallet.domain.Card;
import com.citywallet.citywallet.domain.Tranzactie;
import com.citywallet.citywallet.dto.TranzactieDto;
import com.citywallet.citywallet.repository.TranzactieRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class PaymentService {

    private final TranzactieRepository tranzactieRepository;
    private final UserService userService;
    private final CardService cardService;

    private TranzactieDto conversion(Tranzactie tranzactie) {
        TranzactieDto dto = new TranzactieDto();
        dto.setId(tranzactie.getId());
        dto.setAmount(tranzactie.getAmount());
        dto.setType(tranzactie.getType());
        dto.setCategory(tranzactie.getCategory());
        dto.setStatus(tranzactie.getStatus());
        dto.setCreatedAt(tranzactie.getCreatedAt());
        dto.setDescription(tranzactie.getDescription());
        dto.setCard(tranzactie.getCard());
        return dto;
    }

    public List<TranzactieDto> findAllTransactionbyUserId(UUID userId) {
        return tranzactieRepository.findByUserId(userId)
                .stream().map(this::conversion).toList();
    }

    public Page<TranzactieDto> findAllTransactionsByUserIdPage(UUID userId, Pageable pageable) {
        return tranzactieRepository.findByUserIdPage(userId, pageable).map(this::conversion);
    }

    public Tranzactie pay(Card card, BigDecimal amount, String category, String description) {
        cardService.updateCard(card, amount);
        Tranzactie tranzactie = new Tranzactie();
        tranzactie.setCard(card);
        tranzactie.setAmount(amount);
        tranzactie.setType("DEBIT");
        tranzactie.setCategory(category);
        tranzactie.setDescription(description);
        tranzactie.setStatus("COMPLETED");
        tranzactie.setCreatedAt(LocalDateTime.now());
        tranzactieRepository.save(tranzactie);
        log.info("Payment processed: amount={}, category={}", amount, category);
        return tranzactie;
    }

    public Tranzactie credit(Card card, BigDecimal amount, String category, String description) {
        cardService.creditCard(card, amount);
        Tranzactie tranzactie = new Tranzactie();
        tranzactie.setCard(card);
        tranzactie.setAmount(amount);
        tranzactie.setType("CREDIT");
        tranzactie.setCategory(category);
        tranzactie.setDescription(description);
        tranzactie.setStatus("COMPLETED");
        tranzactie.setCreatedAt(LocalDateTime.now());
        tranzactieRepository.save(tranzactie);
        log.info("Credit processed: amount={}, category={}", amount, category);
        return tranzactie;
    }
}
