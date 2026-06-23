package com.citywallet.citywallet.controller;

import com.citywallet.citywallet.Service.UserService;
import com.citywallet.citywallet.Service.WalletService;
import com.citywallet.citywallet.domain.AppUser;
import com.citywallet.citywallet.dto.WalletResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;


@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final UserService userService;
    private final WalletService walletService;
    @GetMapping("/dashboard")
    public String showDashboard(Model model) {
        AppUser user = userService.getCurrentUser();
        WalletResponseDto wallet = walletService.getWalletResponseDto(user.getId());
        model.addAttribute("wallet", wallet);

        String initials = String.valueOf(user.getFirstName().charAt(0))
                + user.getLastName().charAt(0);

        model.addAttribute("userFirstName", user.getFirstName());
        model.addAttribute("userName", user.getFirstName() + " " + user.getLastName());
        model.addAttribute("userInitials", initials.toUpperCase());

        return "dashboard";
    }
}
