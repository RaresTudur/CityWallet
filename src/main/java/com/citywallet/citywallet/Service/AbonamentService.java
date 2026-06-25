package com.citywallet.citywallet.Service;

import com.citywallet.citywallet.domain.Abonament;
import com.citywallet.citywallet.domain.AppUser;
import com.citywallet.citywallet.domain.Card;
import com.citywallet.citywallet.domain.Tranzactie;
import com.citywallet.citywallet.dto.AbonamentCreateDto;
import com.citywallet.citywallet.dto.AbonamentResponseDto;
import com.citywallet.citywallet.exception.InsufficientBalanceException;
import com.citywallet.citywallet.exception.ResourceNotFoundException;
import com.citywallet.citywallet.repository.AbonamentRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class AbonamentService {

    private static final BigDecimal ABONAMENT_PRICE = BigDecimal.valueOf(45);

    private final AbonamentRepository abonamentRepository;
    private final UserService userService;
    private final CardService cardService;
    private final PaymentService paymentService;

    private boolean checkCompatibility(String tipAbonament, String tipCard) {
        if ("BUS".equals(tipAbonament) || "TRAM".equals(tipAbonament)) {
            return "STB".equals(tipCard) || "PAYMENT".equals(tipCard);
        }
        if ("METRO".equals(tipAbonament)) {
            return "METROREX".equals(tipCard) || "PAYMENT".equals(tipCard);
        }
        return false;
    }

    public AbonamentResponseDto toDto(Abonament abonament) {
        AbonamentResponseDto dto = new AbonamentResponseDto();
        dto.setId(abonament.getId());
        dto.setType(abonament.getTip());
        dto.setValidFrom(abonament.getValidFrom());
        dto.setValidUntil(abonament.getValidUntil());
        dto.setQrCode(abonament.getQrCode());
        return dto;
    }

    public List<AbonamentResponseDto> getAllAbonaments() {
        return abonamentRepository
                .findByAppUserIdAndStatusNotOrderByValidFromDesc(
                        userService.getCurrentUser().getId(), "ANULAT")
                .stream().map(this::toDto).toList();
    }

    public Page<AbonamentResponseDto> getAllAbonamentsPaged(Pageable pageable) {
        return abonamentRepository
                .findByAppUserIdAndStatusNot(
                        userService.getCurrentUser().getId(), "ANULAT", pageable)
                .map(this::toDto);
    }

    public AbonamentResponseDto purchaseAbonament(AbonamentCreateDto dto) {
        AppUser currentUser = userService.getCurrentUser();
        Card selectedCard = cardService.findById(dto.getCardId());
        if (!checkCompatibility(dto.getType(), selectedCard.getType())) {
            log.warn("Card type {} incompatible with abonament type {}", selectedCard.getType(), dto.getType());
            throw new InsufficientBalanceException(
                    "Cardul ales nu este compatibil cu tipul de abonament selectat");
        }
        if (abonamentRepository.existsByAppUserIdAndTipAndValidUntilGreaterThanEqual(
                currentUser.getId(), dto.getType(), LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Ai deja un abonament activ de tip " + dto.getType());
        }
        Abonament abonament = new Abonament();
        abonament.setAppUser(currentUser);
        abonament.setTip(dto.getType());
        abonament.setValidFrom(LocalDate.now());
        abonament.setValidUntil(LocalDate.now().plusDays(30));
        abonament.setStatus("ACTIV");
        abonament.setQrCode(UUID.randomUUID().toString());
        Tranzactie tranzactie = paymentService.pay(selectedCard, ABONAMENT_PRICE, dto.getType(), "Abonament lunar");
        abonament.setTranzactie(tranzactie);
        abonamentRepository.save(abonament);

        abonamentRepository
                .findByAppUserIdAndTipAndStatus(currentUser.getId(), dto.getType(), "EXPIRAT")
                .forEach(old -> old.setStatus("ANULAT"));

        log.info("Abonament purchased: type={}", dto.getType());
        return toDto(abonament);
    }

    public void expireAbonamente() {
        List<Abonament> expired = abonamentRepository.findByStatusAndValidUntilBefore("ACTIV", LocalDate.now());
        expired.forEach(a -> a.setStatus("EXPIRAT"));
        abonamentRepository.saveAll(expired);
        log.info("Expired {} abonamente", expired.size());
    }

    public AbonamentResponseDto getById(UUID id) {
        return abonamentRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Abonamentul nu a fost găsit"));
    }
}
