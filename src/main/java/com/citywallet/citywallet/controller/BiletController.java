package com.citywallet.citywallet.controller;

import com.citywallet.citywallet.Service.BiletService;
import com.citywallet.citywallet.Service.CardService;
import com.citywallet.citywallet.Service.EvenimentService;
import com.citywallet.citywallet.dto.BiletCreateDto;
import com.citywallet.citywallet.dto.BiletResponseDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class BiletController {

    private final BiletService biletService;
    private final EvenimentService evenimentService;
    private final CardService cardService;

    @GetMapping("/bilete")
    public String listBilete(Model model,
            @PageableDefault(size = 10, sort = "purchasedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<BiletResponseDto> page = biletService.findAllByUserPaged(pageable);
        Sort.Order order = pageable.getSort().stream().findFirst()
                .orElse(Sort.Order.desc("purchasedAt"));
        model.addAttribute("page", page);
        model.addAttribute("bilete", page.getContent());
        model.addAttribute("sortField", order.getProperty());
        model.addAttribute("sortDir", order.getDirection().name());
        return "bilete/list";
    }

    @GetMapping("/bilete/new")
    public String showPurchaseForm(@RequestParam UUID evenimentId, Model model) {
        model.addAttribute("eveniment", evenimentService.findById(evenimentId));
        model.addAttribute("cards", cardService.findPaymentCardsByWallet());
        model.addAttribute("biletCreateDto", new BiletCreateDto(evenimentId, null));
        return "bilete/new";
    }

    @PostMapping("/bilete")
    public String purchaseBilet(@Valid @ModelAttribute("biletCreateDto") BiletCreateDto dto,
                                BindingResult bindingResult, Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("eveniment", evenimentService.findById(dto.getEvenimentId()));
            model.addAttribute("cards", cardService.findPaymentCardsByWallet());
            return "bilete/new";
        }
        try {
            biletService.purchase(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Bilet cumpărat cu succes!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/bilete/new?evenimentId=" + dto.getEvenimentId();
        }
        return "redirect:/bilete";
    }

    @PostMapping("/bilete/{id}/cancel")
    public String cancelBilet(@PathVariable UUID id, RedirectAttributes redirectAttributes) {
        biletService.cancel(id);
        redirectAttributes.addFlashAttribute("successMessage", "Biletul a fost anulat");
        return "redirect:/bilete";
    }
}
