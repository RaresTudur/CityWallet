package com.citywallet.citywallet.service;

import com.citywallet.citywallet.Service.UserService;
import com.citywallet.citywallet.Service.WalletService;
import com.citywallet.citywallet.domain.AppUser;
import com.citywallet.citywallet.dto.ProfilUpdateDto;
import com.citywallet.citywallet.dto.RegisterDto;
import com.citywallet.citywallet.dto.UserResponseDto;
import com.citywallet.citywallet.exception.ResourceNotFoundException;
import com.citywallet.citywallet.repository.AppUserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    AppUserRepository appUserRepository;

    @Mock
    WalletService walletService;

    @Mock
    PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private AppUser makeUser(String email, UUID id) {
        AppUser u = new AppUser();
        u.setId(id);
        u.setEmail(email);
        u.setFirstName("Ion");
        u.setLastName("Popescu");
        u.setRole("USER");
        return u;
    }

    private void authenticateAs(String email, AppUser user) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(email, null, List.of()));
        when(appUserRepository.findByEmail(email)).thenReturn(Optional.of(user));
    }

    RegisterDto validDto = new RegisterDto(
            "Ion", "Popescu",
            "ion.popescu@citywallet.com",
            "Parola123!", "Parola123!",
            "0712345678"
    );

    @Test
    void shouldThrowExceptionWhenPasswordsDoNotMatch() {
        RegisterDto dto = new RegisterDto(
                "Ion", "Popescu",
                "ion.popescu@citywallet.com",
                "Parola123!", "AltaParola!",
                "0712345678"
        );
        assertThrows(IllegalArgumentException.class, () -> userService.register(dto));
    }

    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {
        when(appUserRepository.existsByEmail(validDto.getEmail())).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> userService.register(validDto));
    }

    @Test
    void shouldSaveUser() {
        when(passwordEncoder.encode(any())).thenReturn("encoded");
        userService.register(validDto);
        verify(appUserRepository).save(any(AppUser.class));
    }

    @Test
    void shouldCreateWalletAfterRegistration() {
        when(passwordEncoder.encode(any())).thenReturn("encoded");
        userService.register(validDto);
        verify(walletService).createWallet(any(AppUser.class));
    }

    @Test
    void shouldReturnAllUsersAsDto() {
        AppUser u1 = makeUser("a@test.com", UUID.randomUUID());
        AppUser u2 = makeUser("b@test.com", UUID.randomUUID());
        when(appUserRepository.findAll()).thenReturn(List.of(u1, u2));

        List<UserResponseDto> result = userService.findAll();

        assertEquals(2, result.size());
        assertEquals("a@test.com", result.get(0).getEmail());
        assertEquals("b@test.com", result.get(1).getEmail());
    }

    @Test
    void shouldDeleteUserSuccessfully() {
        AppUser admin = makeUser("admin@test.com", UUID.randomUUID());
        AppUser target = makeUser("target@test.com", UUID.randomUUID());
        when(appUserRepository.findById(target.getId())).thenReturn(Optional.of(target));
        authenticateAs("admin@test.com", admin);

        userService.deleteUser(target.getId());

        verify(appUserRepository).delete(target);
    }

    @Test
    void shouldThrowWhenDeletingOwnAccount() {
        UUID id = UUID.randomUUID();
        AppUser admin = makeUser("admin@test.com", id);
        when(appUserRepository.findById(id)).thenReturn(Optional.of(admin));
        authenticateAs("admin@test.com", admin);

        assertThrows(IllegalArgumentException.class, () -> userService.deleteUser(id));
        verify(appUserRepository, never()).delete(any());
    }

    @Test
    void shouldThrowWhenUserToDeleteNotFound() {
        UUID id = UUID.randomUUID();
        when(appUserRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.deleteUser(id));
    }

    @Test
    void shouldChangePasswordSuccessfully() {
        AppUser user = makeUser("ion@test.com", UUID.randomUUID());
        user.setPasswordHash("oldHash");
        authenticateAs("ion@test.com", user);
        when(passwordEncoder.matches("OldPass1!", "oldHash")).thenReturn(true);
        when(passwordEncoder.encode("NewPass1!")).thenReturn("newHash");

        userService.changePassword("OldPass1!", "NewPass1!");

        verify(appUserRepository).save(user);
        assertEquals("newHash", user.getPasswordHash());
    }

    @Test
    void shouldThrowWhenOldPasswordIsWrong() {
        AppUser user = makeUser("ion@test.com", UUID.randomUUID());
        user.setPasswordHash("oldHash");
        authenticateAs("ion@test.com", user);
        when(passwordEncoder.matches("WrongPass!", "oldHash")).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> userService.changePassword("WrongPass!", "NewPass1!"));
        verify(appUserRepository, never()).save(any());
    }

    @Test
    void shouldUpdateProfileSuccessfully() {
        AppUser user = makeUser("ion@test.com", UUID.randomUUID());
        authenticateAs("ion@test.com", user);
        ProfilUpdateDto dto = new ProfilUpdateDto("Ion", "Popescu", "0712345678", "ion@test.com");

        userService.updateProfile(dto);

        verify(appUserRepository).save(user);
        assertEquals("Ion", user.getFirstName());
        assertEquals("ion@test.com", user.getEmail());
    }

    @Test
    void shouldUpdateProfileWithNewEmail() {
        AppUser user = makeUser("old@test.com", UUID.randomUUID());
        authenticateAs("old@test.com", user);
        when(appUserRepository.existsByEmail("new@test.com")).thenReturn(false);
        ProfilUpdateDto dto = new ProfilUpdateDto("Ion", "Popescu", "0712345678", "new@test.com");

        userService.updateProfile(dto);

        verify(appUserRepository).save(user);
        assertEquals("new@test.com", user.getEmail());
    }

    @Test
    void shouldThrowWhenNewEmailAlreadyTaken() {
        AppUser user = makeUser("old@test.com", UUID.randomUUID());
        authenticateAs("old@test.com", user);
        when(appUserRepository.existsByEmail("taken@test.com")).thenReturn(true);
        ProfilUpdateDto dto = new ProfilUpdateDto("Ion", "Popescu", "0712345678", "taken@test.com");

        assertThrows(IllegalArgumentException.class, () -> userService.updateProfile(dto));
        verify(appUserRepository, never()).save(any());
    }

    @Test
    void shouldLoadUserByUsername() {
        AppUser user = makeUser("ion@test.com", UUID.randomUUID());
        user.setPasswordHash("hash");
        user.setRole("USER");
        when(appUserRepository.findByEmail("ion@test.com")).thenReturn(Optional.of(user));

        UserDetails details = userService.loadUserByUsername("ion@test.com");

        assertEquals("ion@test.com", details.getUsername());
        assertEquals("hash", details.getPassword());
        assertTrue(details.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_USER")));
    }

    @Test
    void shouldThrowWhenLoadUserByUsernameNotFound() {
        when(appUserRepository.findByEmail("ghost@test.com")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> userService.loadUserByUsername("ghost@test.com"));
    }
}
