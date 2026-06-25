package com.citywallet.citywallet.controller;

import com.citywallet.citywallet.Service.ChitantaSgrService;
import com.citywallet.citywallet.dto.ChitantaSgrCreateDto;
import com.citywallet.citywallet.dto.ChitantaSgrResponseDto;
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
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class ChitantaSgrController {

    private final ChitantaSgrService chitantaSgrService;

    @GetMapping("/sgr")
    public String listSgr(Model model,
            @PageableDefault(size = 10, sort = "redeemedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<ChitantaSgrResponseDto> page = chitantaSgrService.findAllByUserPaged(pageable);
        Sort.Order order = pageable.getSort().stream().findFirst()
                .orElse(Sort.Order.desc("redeemedAt"));
        model.addAttribute("page", page);
        model.addAttribute("chitante", page.getContent());
        model.addAttribute("chitantaSgrCreateDto", new ChitantaSgrCreateDto());
        model.addAttribute("sortField", order.getProperty());
        model.addAttribute("sortDir", order.getDirection().name());
        return "sgr/list";
    }

    @PostMapping("/sgr")
    public String redeemSgr(@Valid @ModelAttribute("chitantaSgrCreateDto") ChitantaSgrCreateDto dto,
                            BindingResult bindingResult, Model model,
                            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            Page<ChitantaSgrResponseDto> page = chitantaSgrService.findAllByUserPaged(
                    org.springframework.data.domain.PageRequest.of(0, 10));
            model.addAttribute("page", page);
            model.addAttribute("chitante", page.getContent());
            return "sgr/list";
        }
        try {
            chitantaSgrService.redeem(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Chitanța a fost adăugată și soldul creditat!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/sgr";
    }

}
