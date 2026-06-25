package com.citywallet.citywallet.integration;

import com.citywallet.citywallet.Service.CardService;
import com.citywallet.citywallet.Service.EvenimentService;
import com.citywallet.citywallet.Service.UserService;
import com.citywallet.citywallet.dto.CardCreateDto;
import com.citywallet.citywallet.dto.CardResponseDto;
import com.citywallet.citywallet.dto.EvenimentCreateDto;
import com.citywallet.citywallet.dto.EvenimentResponseDto;
import com.citywallet.citywallet.dto.RegisterDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class EvenimentBiletFlowTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    UserService userService;

    @Autowired
    CardService cardService;

    @Autowired
    EvenimentService evenimentService;

    private static final String TEST_EMAIL = "bilet.flow@citywallet.com";
    private static boolean seeded = false;

    @BeforeEach
    void seedData() {
        if (!seeded) {
            try {
                userService.register(new RegisterDto(
                        "Bilet", "Flow", TEST_EMAIL, "Password123!", "Password123!", "0712345678"));
                seeded = true;
            } catch (Exception ignored) {}
        }
    }

    private void setSecurityContext(String email) {
        var auth = new UsernamePasswordAuthenticationToken(
                email, null, List.of(new SimpleGrantedAuthority("ROLE_USER")));
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @Test
    void purchaseBiletDecrementsAvailableSeats() throws Exception {
        setSecurityContext(TEST_EMAIL);
        EvenimentResponseDto eveniment = evenimentService.create(new EvenimentCreateDto(
                "Integration Concert", "Test Arena",
                LocalDateTime.now().plusDays(30),
                BigDecimal.valueOf(50), 100, null));
        int seatsBefore = eveniment.getAvailableSeats();

        setSecurityContext(TEST_EMAIL);
        CardResponseDto card = cardService.createCard(
                new CardCreateDto("PAYMENT", BigDecimal.valueOf(200), "RON",
                        "1111222233334444", "Bilet Flow", 12, 2027, "321"));

        mockMvc.perform(post("/bilete")
                        .with(user(TEST_EMAIL).roles("USER"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("evenimentId", eveniment.getId().toString())
                        .param("cardId", card.getId().toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/bilete"));

        EvenimentResponseDto updated = evenimentService.findById(eveniment.getId());
        assertThat(updated.getAvailableSeats()).isEqualTo(seatsBefore - 1);
    }
}
