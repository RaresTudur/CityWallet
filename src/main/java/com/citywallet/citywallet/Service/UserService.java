package com.citywallet.citywallet.Service;

import com.citywallet.citywallet.domain.AppUser;
import com.citywallet.citywallet.domain.Wallet;
import com.citywallet.citywallet.dto.CardCreateDto;
import com.citywallet.citywallet.dto.RegisterDto;
import com.citywallet.citywallet.exception.ResourceNotFoundException;
import com.citywallet.citywallet.repository.AppUserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.User;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class UserService implements UserDetailsService
{
    private final WalletService walletService;
    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public AppUser getCurrentUser()
    {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return appUserRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public void register(RegisterDto registerDto)
    {
        if (!registerDto.getPassword().equals(registerDto.getConfirmPassword()))
        {
            log.error("Passwords do not match");
            throw new IllegalArgumentException("Passwords don't match!");
        }
        if (appUserRepository.existsByEmail(registerDto.getEmail()))
        {
            log.error("Email already exists");
            throw new IllegalArgumentException("Email already exists!");
        }
        AppUser appUser = new AppUser();
        appUser.setFirstName(registerDto.getFirstName());
        appUser.setLastName(registerDto.getLastName());
        appUser.setEmail(registerDto.getEmail());
        appUser.setPasswordHash(passwordEncoder.encode(registerDto.getPassword()));
        appUser.setPhoneNumber(registerDto.getPhoneNumber());
        appUser.setRole("user".toUpperCase());
        appUser.setCreatedAt(LocalDateTime.now());
        try
        {
            appUserRepository.save(appUser);
        }
        catch (Exception ex)
        {
            log.error("ERROR: ", ex.getMessage());
        }
        walletService.createWallet(appUser);
    }


    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException
    {
        AppUser user = appUserRepository.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException(email));
        return User.builder().username(user.getEmail()).password(user.getPasswordHash()).roles(user.getRole()).build();
    }
}
