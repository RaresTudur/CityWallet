package com.citywallet.citywallet.controller;

import com.citywallet.citywallet.Service.CardService;
import com.citywallet.citywallet.dto.CardCreateDto;
import com.citywallet.citywallet.dto.CardResponseDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

import java.util.List;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class CardController {

    private final CardService cardService;

    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }

    @GetMapping("/cards")
    public String getCards(Model model) {
        List<CardResponseDto> cards = cardService.findAllByWallet();
        model.addAttribute("cards", cards);
        return "cards/list";
    }

    @GetMapping("/card/new")
    public String showAddCardForm(Model model) {
        model.addAttribute("cardCreateDto", new CardCreateDto());
        return "cards/new";
    }

    @PostMapping("/card")
    public String addCard(@Valid @ModelAttribute("cardCreateDto") CardCreateDto cardCreateDto,
                          BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            return "cards/new";
        }
        cardService.createCard(cardCreateDto);
        return "redirect:/dashboard";
    }

    @GetMapping("/card/{id}")
    public String getCard(@PathVariable UUID id, Model model) {
        model.addAttribute("card", cardService.findByIdGetResponse(id));
        return "card";
    }

    @PostMapping("/card/{id}/topup")
    public String topUp(@PathVariable UUID id,
                        @RequestParam BigDecimal amount,
                        RedirectAttributes redirectAttributes) {
        try {
            cardService.topUp(id, amount);
            redirectAttributes.addFlashAttribute("successMessage", "Soldul cardului a fost alimentat!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/cards";
    }

    @PostMapping("/card/{id}/delete")
    public String deleteCard(@PathVariable UUID id, RedirectAttributes redirectAttributes) {
        try {
            cardService.deleteCard(id);
            redirectAttributes.addFlashAttribute("successMessage", "Cardul a fost șters");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/dashboard";
    }
}
