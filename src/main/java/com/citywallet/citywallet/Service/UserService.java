package com.citywallet.citywallet.Service;

import com.citywallet.citywallet.domain.AppUser;
import com.citywallet.citywallet.dto.ProfilUpdateDto;
import com.citywallet.citywallet.dto.RegisterDto;
import com.citywallet.citywallet.dto.UserResponseDto;
import com.citywallet.citywallet.exception.ResourceNotFoundException;
import com.citywallet.citywallet.repository.AppUserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class UserService implements UserDetailsService {

    private final WalletService walletService;
    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    private UserResponseDto toDto(AppUser u) {
        return new UserResponseDto(u.getId(), u.getEmail(),
                u.getFirstName(), u.getLastName(), u.getRole(), u.getCreatedAt());
    }

    public List<UserResponseDto> findAll() {
        return appUserRepository.findAll().stream().map(this::toDto).toList();
    }

    public void deleteUser(UUID id) {
        AppUser target = appUserRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilizatorul nu a fost găsit"));
        AppUser current = getCurrentUser();
        if (target.getId().equals(current.getId())) {
            throw new IllegalArgumentException("Nu îți poți șterge propriul cont");
        }
        appUserRepository.delete(target);
        log.info("User deleted by admin: id={}", target.getId());
    }

    public AppUser getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            throw new ResourceNotFoundException("Utilizatorul nu a fost găsit");
        }
        return appUserRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Utilizatorul nu a fost găsit"));
    }

    public void register(RegisterDto registerDto) {
        if (!registerDto.getPassword().equals(registerDto.getConfirmPassword())) {
            log.warn("Password mismatch during registration");
            throw new IllegalArgumentException("Parolele nu coincid!");
        }
        if (appUserRepository.existsByEmail(registerDto.getEmail())) {
            log.warn("Registration attempted with existing email");
            throw new IllegalArgumentException("Email-ul este deja înregistrat!");
        }
        AppUser appUser = new AppUser();
        appUser.setFirstName(registerDto.getFirstName());
        appUser.setLastName(registerDto.getLastName());
        appUser.setEmail(registerDto.getEmail());
        appUser.setPasswordHash(passwordEncoder.encode(registerDto.getPassword()));
        appUser.setPhoneNumber(registerDto.getPhoneNumber());
        appUser.setRole("USER");
        appUser.setCreatedAt(LocalDateTime.now());
        appUserRepository.save(appUser);
        walletService.createWallet(appUser);
        log.info("User registered");
    }

    public void changePassword(String oldPassword, String newPassword) {
        AppUser user = getCurrentUser();
        if (!passwordEncoder.matches(oldPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Parola curentă este incorectă");
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        appUserRepository.save(user);
        log.info("Password changed for user");
    }

    public void updateProfile(ProfilUpdateDto dto) {
        AppUser user = getCurrentUser();
        if (!user.getEmail().equals(dto.getEmail())
                && appUserRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Email-ul este deja folosit de alt cont");
        }
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setPhoneNumber(dto.getPhoneNumber());
        user.setEmail(dto.getEmail());
        appUserRepository.save(user);
        log.info("Profile updated for user");
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        AppUser user = appUserRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Utilizatorul nu a fost găsit"));
        return User.builder()
                .username(user.getEmail())
                .password(user.getPasswordHash())
                .roles(user.getRole())
                .build();
    }
}
