package com.citywallet.citywallet.controller;

import com.citywallet.citywallet.Service.UserService;
import com.citywallet.citywallet.dto.ChangePasswordDto;
import com.citywallet.citywallet.dto.ProfilUpdateDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class ProfilController {

    private final UserService userService;

    @GetMapping("/profil")
    public String showProfil(Model model) {
        var user = userService.getCurrentUser();
        ProfilUpdateDto dto = new ProfilUpdateDto(
                user.getFirstName(), user.getLastName(),
                user.getPhoneNumber(), user.getEmail());
        model.addAttribute("profilUpdateDto", dto);
        return "profil";
    }

    @PostMapping("/profil")
    public String updateProfil(@Valid @ModelAttribute("profilUpdateDto") ProfilUpdateDto dto,
                               BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "profil";
        }
        try {
            userService.updateProfile(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Profilul a fost actualizat!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/profil";
    }

    @GetMapping("/profil/parola")
    public String showChangePassword(Model model) {
        model.addAttribute("changePasswordDto", new ChangePasswordDto());
        return "profil/parola";
    }

    @PostMapping("/profil/parola")
    public String changePassword(@Valid @ModelAttribute("changePasswordDto") ChangePasswordDto dto,
                                 BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "profil/parola";
        }
        try {
            userService.changePassword(dto.getOldPassword(), dto.getNewPassword());
            redirectAttributes.addFlashAttribute("successMessage", "Parola a fost schimbată cu succes!");
            return "redirect:/profil";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/profil/parola";
        }
    }
}
