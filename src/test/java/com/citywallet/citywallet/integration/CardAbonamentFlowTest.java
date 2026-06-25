package com.citywallet.citywallet.integration;

import com.citywallet.citywallet.Service.CardService;
import com.citywallet.citywallet.Service.UserService;
import com.citywallet.citywallet.dto.CardCreateDto;
import com.citywallet.citywallet.dto.CardResponseDto;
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
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class CardAbonamentFlowTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    UserService userService;

    @Autowired
    CardService cardService;

    private static final String TEST_EMAIL = "card.flow@citywallet.com";
    private static boolean userSeeded = false;

    @BeforeEach
    void seedUser() {
        if (!userSeeded) {
            try {
                userService.register(new RegisterDto(
                        "Card", "Flow", TEST_EMAIL, "Password123!", "Password123!", "0712345678"));
                userSeeded = true;
            } catch (Exception ignored) {}
        }
    }

    private void setSecurityContext(String email) {
        var auth = new UsernamePasswordAuthenticationToken(
                email, null, List.of(new SimpleGrantedAuthority("ROLE_USER")));
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @Test
    void createCardAndViewDashboard() throws Exception {
        mockMvc.perform(post("/card")
                        .with(user(TEST_EMAIL).roles("USER"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("type", "PAYMENT")
                        .param("initialBalance", "100.00")
                        .param("currency", "RON")
                        .param("cardNumber", "1234567890123456")
                        .param("cardHolder", "Card Flow")
                        .param("expiryMonth", "12")
                        .param("expiryYear", "2027")
                        .param("cvc", "123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));

        mockMvc.perform(get("/dashboard")
                        .with(user(TEST_EMAIL).roles("USER")))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard"));
    }

    @Test
    void createCardWithMissingFieldsReturnsForm() throws Exception {
        mockMvc.perform(post("/card")
                        .with(user(TEST_EMAIL).roles("USER"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("type", "PAYMENT")
                        .param("initialBalance", "100.00")
                        .param("currency", "RON"))
                .andExpect(status().isOk())
                .andExpect(view().name("cards/new"));
    }

    @Test
    void createCardWithInvalidCardNumberReturnsForm() throws Exception {
        mockMvc.perform(post("/card")
                        .with(user(TEST_EMAIL).roles("USER"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("type", "PAYMENT")
                        .param("initialBalance", "100.00")
                        .param("currency", "RON")
                        .param("cardNumber", "123")
                        .param("cardHolder", "Card Flow")
                        .param("expiryMonth", "12")
                        .param("expiryYear", "2027")
                        .param("cvc", "123"))
                .andExpect(status().isOk())
                .andExpect(view().name("cards/new"));
    }

    @Test
    void purchaseAbonamentDebitsCard() throws Exception {
        setSecurityContext(TEST_EMAIL);
        CardResponseDto card = cardService.createCard(new CardCreateDto("STB", BigDecimal.valueOf(100), "RON",
                "9876543210987654", "Card Flow", 12, 2027, "456"));
        BigDecimal balanceBefore = card.getBalance();

        mockMvc.perform(post("/abonamente")
                        .with(user(TEST_EMAIL).roles("USER"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("cardId", card.getId().toString())
                        .param("type", "BUS"))
                .andExpect(status().is3xxRedirection());

        setSecurityContext(TEST_EMAIL);
        CardResponseDto updated = cardService.findByIdGetResponse(card.getId());
        assertThat(updated.getBalance()).isLessThan(balanceBefore);
    }
}
