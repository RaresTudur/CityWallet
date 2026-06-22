package com.citywallet.citywallet.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration

public class SecurityConfig
{
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception
    {
        try
        {
            http.authorizeHttpRequests(authorize -> authorize.requestMatchers("/h2-console/**", "/register", "/login", "/css/**", "/js/**").permitAll().anyRequest().authenticated());
            http.csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**","/register", "/login"));
            http.headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));
            http.formLogin(form -> form
                    .loginPage("/login")
                    .defaultSuccessUrl("/dashboard", true)
                    .failureUrl("/login?error")
                    .permitAll()
            );

            return http.build();
        }
        catch (Exception e)
        {
            System.out.println("The app returned an error: " + e.getMessage());
        }
        return null;
    }

    @Bean
    public PasswordEncoder passwordEncoder()
    {
        return new BCryptPasswordEncoder();
    }
}
