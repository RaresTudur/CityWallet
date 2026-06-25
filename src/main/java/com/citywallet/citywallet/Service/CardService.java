package com.citywallet.citywallet.Service;

import com.citywallet.citywallet.domain.Card;
import com.citywallet.citywallet.domain.Wallet;
import com.citywallet.citywallet.dto.CardCreateDto;
import com.citywallet.citywallet.dto.CardResponseDto;
import com.citywallet.citywallet.exception.CardTypeAlreadyExists;
import com.citywallet.citywallet.exception.InsufficientBalanceException;
import com.citywallet.citywallet.exception.ResourceNotFoundException;
import com.citywallet.citywallet.repository.CardRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class CardService {

    private static final Map<String, BigDecimal> RATES_FROM_RON = Map.of(
            "RON", BigDecimal.ONE,
            "EUR", new BigDecimal("0.2008"),
            "USD", new BigDecimal("0.2174"),
            "GBP", new BigDecimal("0.1721")
    );

    private final CardRepository cardRepository;
    private final WalletService walletService;
    private final UserService userService;

    private Wallet getCurrentWallet() {
        return walletService.getWalletbyUserId(userService.getCurrentUser().getId());
    }

    public CardResponseDto conversion(Card card) {
        CardResponseDto dto = new CardResponseDto();
        dto.setId(card.getId());
        dto.setBalance(card.getBalance());
        dto.setCurrency(card.getCurrency());
        dto.setType(card.getType());
        dto.setUpdatedAt(card.getUpdatedAt());
        dto.setCardHolder(card.getCardHolder());
        dto.setExpiryMonth(card.getExpiryMonth());
        dto.setExpiryYear(card.getExpiryYear());
        if (card.getCardNumber() != null && card.getCardNumber().length() == 16) {
            dto.setMaskedNumber("•••• •••• •••• " + card.getCardNumber().substring(12));
        }
        return dto;
    }

    public CardResponseDto createCard(CardCreateDto cardDto) {
        Card card = new Card();
        Wallet wallet = getCurrentWallet();
        card.setWallet(wallet);
        card.setCurrency(cardDto.getCurrency());
        card.setBalance(cardDto.getInitialBalance());
        card.setType(cardDto.getType());
        if ("PAYMENT".equals(cardDto.getType())) {
            card.setCardNumber(cardDto.getCardNumber());
            card.setCardHolder(cardDto.getCardHolder().toUpperCase());
            card.setExpiryMonth(cardDto.getExpiryMonth());
            card.setExpiryYear(cardDto.getExpiryYear());
        }
        boolean isUnique = !"PAYMENT".equals(card.getType());
        if (isUnique && cardRepository.findByWalletIdAndType(wallet.getId(), card.getType()).isPresent()) {
            log.warn("Card with type {} already exists", cardDto.getType());
            throw new CardTypeAlreadyExists("Card cu tipul " + cardDto.getType() + " există deja");
        }
        card.setUpdatedAt(LocalDateTime.now());
        cardRepository.save(card);
        log.info("Card created: type={}", card.getType());
        return conversion(card);
    }

    public List<CardResponseDto> findAllByWallet() {
        return cardRepository.findByWalletId(getCurrentWallet().getId())
                .stream().map(this::conversion).toList();
    }

    public List<CardResponseDto> findPaymentCardsByWallet() {
        return cardRepository.findByWalletId(getCurrentWallet().getId())
                .stream()
                .filter(c -> "PAYMENT".equals(c.getType()))
                .map(this::conversion)
                .toList();
    }

    public CardResponseDto findByIdGetResponse(UUID cardId) {
        return cardRepository.findById(cardId)
                .map(this::conversion)
                .orElseThrow(() -> new ResourceNotFoundException("Cardul nu a fost găsit"));
    }

    public Card findById(UUID cardId) {
        return cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Cardul nu a fost găsit"));
    }

    public void updateCard(Card card, BigDecimal amountRon) {
        String currency = card.getCurrency() != null ? card.getCurrency() : "RON";
        BigDecimal rate = RATES_FROM_RON.getOrDefault(currency, BigDecimal.ONE);
        BigDecimal amountInCardCurrency = amountRon.multiply(rate).setScale(2, RoundingMode.HALF_UP);
        if (card.getBalance().compareTo(amountInCardCurrency) < 0) {
            throw new InsufficientBalanceException("Sold insuficient pe card");
        }
        card.setBalance(card.getBalance().subtract(amountInCardCurrency));
        card.setUpdatedAt(LocalDateTime.now());
        cardRepository.save(card);
        log.info("Card debited");
    }

    public void creditCard(Card card, BigDecimal amountRon) {
        String currency = card.getCurrency() != null ? card.getCurrency() : "RON";
        BigDecimal rate = RATES_FROM_RON.getOrDefault(currency, BigDecimal.ONE);
        BigDecimal amountInCardCurrency = amountRon.multiply(rate).setScale(2, RoundingMode.HALF_UP);
        card.setBalance(card.getBalance().add(amountInCardCurrency));
        card.setUpdatedAt(LocalDateTime.now());
        cardRepository.save(card);
        log.info("Card credited");
    }

    public Card findPaymentCard() {
        Wallet wallet = getCurrentWallet();
        return cardRepository.findByWalletIdAndType(wallet.getId(), "PAYMENT")
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Nu ai un card PAYMENT. Adaugă unul pentru a primi credite SGR."));
    }

    public void topUp(UUID cardId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ONE) < 0) {
            throw new IllegalArgumentException("Suma minimă de alimentare este 1 RON");
        }
        Card card = findById(cardId);
        Wallet currentWallet = getCurrentWallet();
        if (!card.getWallet().getId().equals(currentWallet.getId())) {
            throw new ResourceNotFoundException("Cardul nu aparține portofelului curent");
        }
        creditCard(card, amount);
        log.info("Card topped up: id={}, amount={}", cardId, amount);
    }

    public void deleteCard(UUID cardId) {
        Card card = findById(cardId);
        Wallet currentWallet = getCurrentWallet();
        if (!card.getWallet().getId().equals(currentWallet.getId())) {
            throw new ResourceNotFoundException("Cardul nu aparține portofelului curent");
        }
        cardRepository.deleteById(cardId);
        log.info("Card deleted: id={}", cardId);
    }
}
