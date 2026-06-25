package com.citywallet.citywallet.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CardCreateDtoValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    private CardCreateDto valid() {
        return new CardCreateDto("PAYMENT", BigDecimal.valueOf(100), "RON",
                "1234567890123456", "Ion Popescu", 12, 2027, "123");
    }

    private boolean hasViolationOn(CardCreateDto dto, String field) {
        return validator.validate(dto).stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals(field));
    }

    @Test
    void validDtoPassesAllValidations() {
        assertTrue(validator.validate(valid()).isEmpty());
    }

    @Test
    void blankCardNumberFailsValidation() {
        CardCreateDto dto = valid();
        dto.setCardNumber("");
        assertTrue(hasViolationOn(dto, "cardNumber"));
    }

    @Test
    void cardNumberWith15DigitsFailsValidation() {
        CardCreateDto dto = valid();
        dto.setCardNumber("123456789012345");
        assertTrue(hasViolationOn(dto, "cardNumber"));
    }

    @Test
    void cardNumberWith17DigitsFailsValidation() {
        CardCreateDto dto = valid();
        dto.setCardNumber("12345678901234567");
        assertTrue(hasViolationOn(dto, "cardNumber"));
    }

    @Test
    void cardNumberWithLettersFailsValidation() {
        CardCreateDto dto = valid();
        dto.setCardNumber("123456789012345A");
        assertTrue(hasViolationOn(dto, "cardNumber"));
    }

    @Test
    void blankCardHolderFailsValidation() {
        CardCreateDto dto = valid();
        dto.setCardHolder("");
        assertTrue(hasViolationOn(dto, "cardHolder"));
    }

    @Test
    void cardHolderWithOneCharacterFailsValidation() {
        CardCreateDto dto = valid();
        dto.setCardHolder("A");
        assertTrue(hasViolationOn(dto, "cardHolder"));
    }

    @Test
    void expiryMonthZeroFailsValidation() {
        CardCreateDto dto = valid();
        dto.setExpiryMonth(0);
        assertTrue(hasViolationOn(dto, "expiryMonth"));
    }

    @Test
    void expiryMonth13FailsValidation() {
        CardCreateDto dto = valid();
        dto.setExpiryMonth(13);
        assertTrue(hasViolationOn(dto, "expiryMonth"));
    }

    @Test
    void expiryYearInPastFailsValidation() {
        CardCreateDto dto = valid();
        dto.setExpiryYear(2020);
        assertFalse(validator.validate(dto).isEmpty());
    }

    @Test
    void expiredCardFailsExpiryValidCheck() {
        CardCreateDto dto = valid();
        int lastMonth = LocalDate.now().minusMonths(1).getMonthValue();
        int lastYear = LocalDate.now().minusMonths(1).getYear();
        dto.setExpiryMonth(lastMonth);
        dto.setExpiryYear(lastYear);
        assertTrue(hasViolationOn(dto, "expiryValid"));
    }

    @Test
    void currentMonthAndYearPassesExpiryCheck() {
        CardCreateDto dto = valid();
        dto.setExpiryMonth(LocalDate.now().getMonthValue());
        dto.setExpiryYear(LocalDate.now().getYear());
        assertFalse(hasViolationOn(dto, "expiryValid"));
    }

    @Test
    void cvcWith2DigitsFailsValidation() {
        CardCreateDto dto = valid();
        dto.setCvc("12");
        assertTrue(hasViolationOn(dto, "cvc"));
    }

    @Test
    void cvcWith5DigitsFailsValidation() {
        CardCreateDto dto = valid();
        dto.setCvc("12345");
        assertTrue(hasViolationOn(dto, "cvc"));
    }

    @Test
    void cvcWithLettersFailsValidation() {
        CardCreateDto dto = valid();
        dto.setCvc("12A");
        assertTrue(hasViolationOn(dto, "cvc"));
    }

    @Test
    void cvcWith4DigitsPassesValidation() {
        CardCreateDto dto = valid();
        dto.setCvc("1234");
        assertFalse(hasViolationOn(dto, "cvc"));
    }

    @Test
    void blankCvcFailsValidation() {
        CardCreateDto dto = valid();
        dto.setCvc("");
        assertTrue(hasViolationOn(dto, "cvc"));
    }

    @Test
    void nullInitialBalanceFailsValidation() {
        CardCreateDto dto = valid();
        dto.setInitialBalance(null);
        assertTrue(hasViolationOn(dto, "initialBalance"));
    }

    @Test
    void negativeInitialBalanceFailsValidation() {
        CardCreateDto dto = valid();
        dto.setInitialBalance(BigDecimal.valueOf(-1));
        assertTrue(hasViolationOn(dto, "initialBalance"));
    }
}
