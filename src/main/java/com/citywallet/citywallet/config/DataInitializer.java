package com.citywallet.citywallet.config;

import com.citywallet.citywallet.Service.UserService;
import com.citywallet.citywallet.dto.RegisterDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;



@Component
@Slf4j
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner
{
    private final UserService userService;

    private void seedUser()
    {
        seedSingleUser("admin@citywallet.com", "admin123", "Admin", "CityWallet", "0700000000");
        seedSingleUser("user@citywallet.com", "user123", "Ion", "Popescu", "0711111111");
    }

    private void seedSingleUser(String email, String password, String firstName, String lastName, String phone)
    {
        try {
            userService.register(new RegisterDto(email, password, password, firstName, lastName, phone));
            log.info("Seed user created: {}", email);
        } catch (IllegalArgumentException e) {
            log.info("Seed user already exists, skipping: {}", email);
        }
    }

    @Override
    public void run(String... args) throws Exception
    {
        seedUser();
    }

}
