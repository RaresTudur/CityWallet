package com.citywallet.citywallet.config;

import com.citywallet.citywallet.Service.WalletService;
import com.citywallet.citywallet.domain.Abonament;
import com.citywallet.citywallet.domain.AppUser;
import com.citywallet.citywallet.domain.Card;
import com.citywallet.citywallet.domain.Eveniment;
import com.citywallet.citywallet.domain.TagEveniment;
import com.citywallet.citywallet.domain.Wallet;
import com.citywallet.citywallet.repository.AbonamentRepository;
import com.citywallet.citywallet.repository.AppUserRepository;
import com.citywallet.citywallet.repository.CardRepository;
import com.citywallet.citywallet.repository.EvenimentRepository;
import com.citywallet.citywallet.repository.TagEvenimentRepository;
import com.citywallet.citywallet.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
@Slf4j
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final AppUserRepository appUserRepository;
    private final WalletService walletService;
    private final PasswordEncoder passwordEncoder;
    private final EvenimentRepository evenimentRepository;
    private final WalletRepository walletRepository;
    private final CardRepository cardRepository;
    private final AbonamentRepository abonamentRepository;
    private final TagEvenimentRepository tagEvenimentRepository;

    @Override
    public void run(String... args) {
        seedUser("admin@citywallet.com", "admin123", "Admin", "CityWallet", "0700000000", "ADMIN");
        seedUser("user@citywallet.com", "user123", "Ion", "Popescu", "0711111111", "USER");
        seedEvenimente();
        seedDemoData("user@citywallet.com");
    }

    private void seedDemoData(String email) {
        appUserRepository.findByEmail(email).ifPresent(user -> {
            walletRepository.findByAppUserId(user.getId()).ifPresent(wallet -> {
                seedPaymentCard(wallet, user);
                seedStbCard(wallet, user);
                seedAbonamente(user);
            });
        });
    }

    private void seedPaymentCard(Wallet wallet, AppUser user) {
        cardRepository.findByWalletIdAndType(wallet.getId(), "PAYMENT")
                .orElseGet(() -> {
                    Card c = new Card();
                    c.setWallet(wallet);
                    c.setType("PAYMENT");
                    c.setBalance(BigDecimal.valueOf(1000));
                    c.setCurrency("RON");
                    c.setCardNumber("4111111111111111");
                    c.setCardHolder((user.getFirstName() + " " + user.getLastName()).toUpperCase());
                    c.setExpiryMonth(12);
                    c.setExpiryYear(2028);
                    c.setUpdatedAt(LocalDateTime.now());
                    Card saved = cardRepository.save(c);
                    log.info("Seeded PAYMENT card for {}", user.getEmail());
                    return saved;
                });
    }

    private void seedStbCard(Wallet wallet, AppUser user) {
        cardRepository.findByWalletIdAndType(wallet.getId(), "STB")
                .orElseGet(() -> {
                    Card c = new Card();
                    c.setWallet(wallet);
                    c.setType("STB");
                    c.setBalance(BigDecimal.valueOf(200));
                    c.setCurrency("RON");
                    c.setUpdatedAt(LocalDateTime.now());
                    Card saved = cardRepository.save(c);
                    log.info("Seeded STB card for {}", user.getEmail());
                    return saved;
                });
    }

    private void seedAbonamente(AppUser user) {
        if (!abonamentRepository.findByAppUserId(user.getId()).isEmpty()) return;
        Abonament expirat = new Abonament();
        expirat.setAppUser(user);
        expirat.setTip("BUS");
        expirat.setValidFrom(LocalDate.now().minusDays(60));
        expirat.setValidUntil(LocalDate.now().minusDays(30));
        expirat.setStatus("EXPIRAT");
        expirat.setQrCode(UUID.randomUUID().toString());
        abonamentRepository.save(expirat);

        Abonament activ = new Abonament();
        activ.setAppUser(user);
        activ.setTip("TRAM");
        activ.setValidFrom(LocalDate.now().minusDays(5));
        activ.setValidUntil(LocalDate.now().plusDays(25));
        activ.setStatus("ACTIV");
        activ.setQrCode(UUID.randomUUID().toString());
        abonamentRepository.save(activ);
        log.info("Seeded abonamente for {}", user.getEmail());
    }

    private void seedEvenimente() {
        if (evenimentRepository.count() > 0) return;

        TagEveniment concert = tag("Concert");
        TagEveniment standup = tag("Stand-up");
        TagEveniment film    = tag("Film");
        TagEveniment gratuit = tag("Gratuit");
        TagEveniment festival = tag("Festival");
        TagEveniment muzica  = tag("Muzică");
        tagEvenimentRepository.saveAll(List.of(concert, standup, film, gratuit, festival, muzica));

        LocalDateTime now = LocalDateTime.now();
        List<Eveniment> events = List.of(
                eveniment("Concert Vama — Turneu 30 de ani", "Arenele Romane, București",
                        now.plusDays(15), new BigDecimal("149.00"), 3000, List.of(concert, muzica)),
                eveniment("Stand-up Comedy — Teo, Vio & Costel", "Sala Palatului, București",
                        now.plusDays(22), new BigDecimal("85.00"), 1200, List.of(standup)),
                eveniment("Festivalul Filmului European", "Cinema Pro, București",
                        now.plusDays(8), new BigDecimal("35.00"), 200, List.of(film, festival)),
                eveniment("Târgul de Crăciun București", "Piața Constituției",
                        now.plusDays(45), new BigDecimal("0.00"), 50000, List.of(gratuit, festival)),
                eveniment("Noapte Albă a Muzeelor", "Muzeul Național de Artă",
                        now.plusDays(30), new BigDecimal("0.00"), 5000, List.of(gratuit)),
                eveniment("SummerWell Festival", "Domeniul Știrbey, Buftea",
                        now.plusDays(60), new BigDecimal("299.00"), 8000, List.of(muzica, festival, concert))
        );
        evenimentRepository.saveAll(events);
        log.info("Seeded {} evenimente cu taguri", events.size());
    }

    private TagEveniment tag(String name) {
        TagEveniment t = new TagEveniment();
        t.setName(name);
        return t;
    }

    private Eveniment eveniment(String name, String location, LocalDateTime date,
                                BigDecimal price, int seats, List<TagEveniment> tags) {
        Eveniment e = new Eveniment();
        e.setName(name);
        e.setLocation(location);
        e.setEventDate(date);
        e.setPrice(price);
        e.setTotalSeats(seats);
        e.setAvailableSeats(seats);
        e.setBilete(new ArrayList<>());
        e.setTagEvenimente(new ArrayList<>(tags));
        return e;
    }

    private void seedUser(String email, String password, String firstName, String lastName,
                          String phone, String role) {
        if (appUserRepository.existsByEmail(email)) {
            log.info("Seed user already exists, skipping: {}", email);
            return;
        }
        AppUser user = new AppUser();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setPhoneNumber(phone);
        user.setRole(role);
        user.setCreatedAt(LocalDateTime.now());
        appUserRepository.save(user);
        walletService.createWallet(user);
        log.info("Seed user created: {} (role={})", email, role);
    }
}
