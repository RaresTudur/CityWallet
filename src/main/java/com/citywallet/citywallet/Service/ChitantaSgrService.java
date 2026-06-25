package com.citywallet.citywallet.Service;

import com.citywallet.citywallet.domain.AppUser;
import com.citywallet.citywallet.domain.Card;
import com.citywallet.citywallet.domain.ChitantaSgr;
import com.citywallet.citywallet.domain.Tranzactie;
import com.citywallet.citywallet.dto.ChitantaSgrCreateDto;
import com.citywallet.citywallet.dto.ChitantaSgrResponseDto;
import com.citywallet.citywallet.repository.ChitantaSgrRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class ChitantaSgrService {

    private final ChitantaSgrRepository chitantaSgrRepository;
    private final UserService userService;
    private final CardService cardService;
    private final PaymentService paymentService;

    public ChitantaSgrResponseDto toDto(ChitantaSgr c) {
        ChitantaSgrResponseDto dto = new ChitantaSgrResponseDto();
        dto.setId(c.getId());
        dto.setSgrCode(c.getSgrCode());
        dto.setValoare(c.getValoare());
        dto.setStatus(c.getStatus());
        dto.setIssuerLocation(c.getIssuerLocation());
        dto.setRedeemedAt(c.getRedeemedAt());
        return dto;
    }

    public List<ChitantaSgrResponseDto> findAllByUser() {
        return chitantaSgrRepository
                .findByAppUserIdOrderByRedeemedAtDesc(userService.getCurrentUser().getId())
                .stream().map(this::toDto).toList();
    }

    public Page<ChitantaSgrResponseDto> findAllByUserPaged(Pageable pageable) {
        return chitantaSgrRepository
                .findByAppUserId(userService.getCurrentUser().getId(), pageable)
                .map(this::toDto);
    }

    public ChitantaSgrResponseDto redeem(ChitantaSgrCreateDto dto) {
        if (chitantaSgrRepository.findBySgrCode(dto.getSgrCode()).isPresent()) {
            throw new IllegalArgumentException("Codul SGR a fost deja folosit");
        }
        AppUser currentUser = userService.getCurrentUser();
        Card paymentCard = cardService.findPaymentCard();
        Tranzactie tranzactie = paymentService.credit(
                paymentCard, dto.getValoare(), "SGR", "SGR: " + dto.getSgrCode());
        ChitantaSgr chitanta = new ChitantaSgr();
        chitanta.setAppUser(currentUser);
        chitanta.setSgrCode(dto.getSgrCode());
        chitanta.setValoare(dto.getValoare());
        chitanta.setStatus("CREDITAT");
        chitanta.setIssuerLocation(dto.getIssuerLocation());
        chitanta.setRedeemedAt(LocalDateTime.now());
        chitanta.setTranzactie(tranzactie);
        chitantaSgrRepository.save(chitanta);
        log.info("SGR redeemed: code={}****", dto.getSgrCode().substring(0, Math.min(4, dto.getSgrCode().length())));
        return toDto(chitanta);
    }

}
