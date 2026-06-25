package com.citywallet.citywallet.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CardCreateDto {

    @NotBlank(message = "Tipul cardului este obligatoriu")
    private String type;

    @NotNull(message = "Soldul inițial este obligatoriu")
    @DecimalMin(value = "0.0", message = "Soldul nu poate fi negativ")
    private BigDecimal initialBalance;

    @NotBlank(message = "Moneda este obligatorie")
    private String currency;

    @Pattern(regexp = "\\d{16}", message = "Numărul cardului trebuie să conțină exact 16 cifre")
    private String cardNumber;

    @Size(min = 2, max = 50, message = "Numele titularului trebuie să aibă între 2 și 50 de caractere")
    private String cardHolder;

    @Min(value = 1, message = "Luna trebuie să fie între 1 și 12")
    @Max(value = 12, message = "Luna trebuie să fie între 1 și 12")
    private Integer expiryMonth;

    @Min(value = 2025, message = "Anul de expirare nu este valid")
    private Integer expiryYear;

    @Pattern(regexp = "\\d{3,4}", message = "CVC-ul trebuie să conțină 3 sau 4 cifre")
    private String cvc;

    @AssertTrue(message = "Numărul cardului, titularul, expirarea și CVC-ul sunt obligatorii pentru cardurile de plată")
    public boolean isPaymentCardComplete() {
        if (!"PAYMENT".equals(type)) return true;
        return cardNumber != null && !cardNumber.isBlank()
                && cardHolder != null && !cardHolder.isBlank()
                && expiryMonth != null
                && expiryYear != null
                && cvc != null && !cvc.isBlank();
    }

    @AssertTrue(message = "Cardul este expirat")
    public boolean isExpiryValid() {
        if (expiryMonth == null || expiryYear == null) return true;
        if (expiryMonth < 1 || expiryMonth > 12) return true; // @Min/@Max prinde asta
        try {
            LocalDate expiry = LocalDate.of(expiryYear, expiryMonth, 1).plusMonths(1).minusDays(1);
            return !expiry.isBefore(LocalDate.now());
        } catch (Exception e) {
            return true;
        }
    }
}
