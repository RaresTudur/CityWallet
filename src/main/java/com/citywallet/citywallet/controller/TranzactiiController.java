package com.citywallet.citywallet.controller;

import com.citywallet.citywallet.Service.PaymentService;
import com.citywallet.citywallet.Service.UserService;
import com.citywallet.citywallet.dto.TranzactieDto;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class TranzactiiController {

    private final PaymentService paymentService;
    private final UserService userService;

    @GetMapping("/tranzactii")
    public String listTranzactii(Model model,
            @PageableDefault(size = 15, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<TranzactieDto> page = paymentService.findAllTransactionsByUserIdPage(
                userService.getCurrentUser().getId(), pageable);
        Sort.Order order = pageable.getSort().stream().findFirst()
                .orElse(Sort.Order.desc("createdAt"));
        model.addAttribute("page", page);
        model.addAttribute("tranzactii", page.getContent());
        model.addAttribute("sortField", order.getProperty());
        model.addAttribute("sortDir", order.getDirection().name());
        return "tranzactii/list";
    }
}
