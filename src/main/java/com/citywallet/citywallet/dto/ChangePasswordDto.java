package com.citywallet.citywallet.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ChangePasswordDto {

    @NotBlank(message = "Parola curentă este obligatorie")
    private String oldPassword;

    @NotBlank(message = "Parola nouă este obligatorie")
    @Size(min = 8, message = "Parola nouă trebuie să aibă cel puțin 8 caractere")
    private String newPassword;

    @NotBlank(message = "Confirmarea parolei este obligatorie")
    private String confirmPassword;

    @AssertTrue(message = "Parolele nu coincid")
    public boolean isPasswordMatch() {
        if (newPassword == null || confirmPassword == null) return true;
        return newPassword.equals(confirmPassword);
    }
}
