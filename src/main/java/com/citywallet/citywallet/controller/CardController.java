package com.citywallet.citywallet.controller;


import com.citywallet.citywallet.Service.CardService;
import com.citywallet.citywallet.dto.CardCreateDto;
import com.citywallet.citywallet.dto.CardResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class CardController
{
    private final CardService cardService;

    @GetMapping("/cards")
    public String getCards(Model model)
    {
        List<CardResponseDto> cards = cardService.findAllByWallet();
        model.addAttribute("cards", cards);
        return "cards";
    }

    @GetMapping("/card/new")
    public String showAddCardForm(Model model) {
        model.addAttribute("cardCreateDto", new CardCreateDto());
        return "cards/new";
    }

    @PostMapping("/card")
    public String addCard(@ModelAttribute CardCreateDto cardCreateDto, Model model)
    {
        cardService.createCard(cardCreateDto);
        return "redirect:/dashboard";
    }

    @GetMapping("/card/{id}")
    public String getCard(@PathVariable UUID id, Model model) {
        model.addAttribute("card", cardService.findById(id));
        return "card";
    }
}
