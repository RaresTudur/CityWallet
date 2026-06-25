package com.citywallet.citywallet.controller;

import com.citywallet.citywallet.Service.AbonamentService;
import com.citywallet.citywallet.Service.BiletService;
import com.citywallet.citywallet.Service.PaymentService;
import com.citywallet.citywallet.Service.UserService;
import com.citywallet.citywallet.Service.WalletService;
import com.citywallet.citywallet.domain.AppUser;
import com.citywallet.citywallet.dto.TranzactieDto;
import com.citywallet.citywallet.dto.WalletResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final UserService userService;
    private final WalletService walletService;
    private final AbonamentService abonamentService;
    private final BiletService biletService;
    private final PaymentService paymentService;

    @GetMapping("/")
    public String root() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String showDashboard(Model model) {
        AppUser user = userService.getCurrentUser();
        WalletResponseDto wallet = walletService.getWalletResponseDto(user.getId());
        model.addAttribute("wallet", wallet);

        long activeAbonamente = abonamentService.getAllAbonaments().stream()
                .filter(a -> a.getValidUntil() != null && !a.getValidUntil().isBefore(LocalDate.now()))
                .count();
        model.addAttribute("activeAbonamente", activeAbonamente);

        long validBilete = biletService.findAllByUser().stream()
                .filter(b -> "VALABIL".equals(b.getStatus()))
                .count();
        model.addAttribute("validBilete", validBilete);

        List<TranzactieDto> allTranzactii = paymentService.findAllTransactionbyUserId(user.getId());

        LocalDateTime startOfMonth = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        BigDecimal sgrThisMonth = allTranzactii.stream()
                .filter(t -> "SGR".equals(t.getCategory())
                        && "CREDIT".equals(t.getType())
                        && t.getCreatedAt() != null
                        && t.getCreatedAt().isAfter(startOfMonth))
                .map(TranzactieDto::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        model.addAttribute("sgrThisMonth", sgrThisMonth);

        List<TranzactieDto> recentTranzactii = allTranzactii.stream().limit(5).toList();
        model.addAttribute("recentTranzactii", recentTranzactii);

        return "dashboard";
    }
}
