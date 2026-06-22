package com.citywallet.citywallet.service;

import com.citywallet.citywallet.Service.UserService;
import com.citywallet.citywallet.Service.WalletService;
import com.citywallet.citywallet.domain.AppUser;
import com.citywallet.citywallet.dto.RegisterDto;
import com.citywallet.citywallet.repository.AppUserRepository;
import com.citywallet.citywallet.repository.WalletRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
public class UserServiceTest
{
    @Mock
    AppUserRepository appUserRepository;

    @Mock
    WalletService walletService;

    @Mock
    PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    RegisterDto registerDto = new RegisterDto(
            "ion.popescu@citywallet.com",
            "Parola123!",
            "Parola123!",
            "Ion",
            "Popescu",
            "0712345678"
    );

    @Test
    void shouldThrowExceptionWhenPasswordsDoNotMatch()
    {
        RegisterDto registerDto = new RegisterDto(
                "ion.popescu@citywallet.com",
                "Parola123!",
                "Parola123",
                "Ion",
                "Popescu",
                "0712345678"
        );
        assertThrows(IllegalArgumentException.class, () -> userService.register(registerDto));
    }

    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists()
    {
        when(appUserRepository.existsByEmail(registerDto.getEmail())).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> userService.register(registerDto));
    }

    @Test
    void shouldSaveUser()
    {
        userService.register(registerDto);
        verify(appUserRepository).save(any(AppUser.class));
    }
}
