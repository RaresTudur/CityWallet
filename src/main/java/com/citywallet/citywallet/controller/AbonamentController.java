package com.citywallet.citywallet.controller;

import com.citywallet.citywallet.Service.AbonamentService;
import com.citywallet.citywallet.Service.CardService;
import com.citywallet.citywallet.dto.AbonamentCreateDto;
import com.citywallet.citywallet.dto.AbonamentResponseDto;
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

import java.time.LocalDate;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class AbonamentController {

    private final AbonamentService abonamentService;
    private final CardService cardService;

    @GetMapping("/abonamente")
    public String getAllAbonaments(Model model,
            @PageableDefault(size = 10, sort = "validFrom", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<AbonamentResponseDto> page = abonamentService.getAllAbonamentsPaged(pageable);
        Sort.Order order = pageable.getSort().stream().findFirst()
                .orElse(Sort.Order.desc("validFrom"));
        model.addAttribute("page", page);
        model.addAttribute("abonamente", page.getContent());
        model.addAttribute("sortField", order.getProperty());
        model.addAttribute("sortDir", order.getDirection().name());
        return "abonamente/list";
    }

    @GetMapping("/abonamente/new")
    public String getAbonamentForm(Model model, @RequestParam(required = false) String tip) {
        AbonamentCreateDto dto = new AbonamentCreateDto();
        if (tip != null) dto.setType(tip);
        model.addAttribute("abonamentCreateDto", dto);
        model.addAttribute("cards", cardService.findAllByWallet());
        model.addAttribute("validFrom", LocalDate.now());
        model.addAttribute("validUntil", LocalDate.now().plusDays(30));
        return "abonamente/new";
    }

    @PostMapping("/abonamente")
    public String createAbonament(@Valid @ModelAttribute("abonamentCreateDto") AbonamentCreateDto dto,
                                  BindingResult bindingResult, Model model,
                                  RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("cards", cardService.findAllByWallet());
            model.addAttribute("validFrom", LocalDate.now());
            model.addAttribute("validUntil", LocalDate.now().plusDays(30));
            return "abonamente/new";
        }
        try {
            abonamentService.purchaseAbonament(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Abonament cumpărat cu succes!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/abonamente/new";
        }
        return "redirect:/abonamente";
    }

}
