package com.citywallet.citywallet.config;

import com.citywallet.citywallet.Service.UserService;
import com.citywallet.citywallet.domain.AppUser;
import lombok.RequiredArgsConstructor;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
@RequiredArgsConstructor
public class AuthModelAdvice {

    private final UserService userService;

    @ModelAttribute
    public void addAuthAttributes(Model model) {
        try {
            AppUser user = userService.getCurrentUser();
            String initials = (String.valueOf(user.getFirstName().charAt(0))
                    + user.getLastName().charAt(0)).toUpperCase();
            model.addAttribute("userName", user.getFirstName() + " " + user.getLastName());
            model.addAttribute("userInitials", initials);
            model.addAttribute("userFirstName", user.getFirstName());
            model.addAttribute("userLastName", user.getLastName());
            model.addAttribute("userPhone", user.getPhoneNumber());
            model.addAttribute("userEmail", user.getEmail());
            model.addAttribute("isAdmin", "ADMIN".equals(user.getRole()));
        } catch (Exception ignored) {
        }
    }
}
