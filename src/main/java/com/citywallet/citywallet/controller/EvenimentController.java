package com.citywallet.citywallet.controller;

import com.citywallet.citywallet.Service.EvenimentService;
import com.citywallet.citywallet.Service.TagEvenimentService;
import com.citywallet.citywallet.dto.EvenimentResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class EvenimentController {

    private final EvenimentService evenimentService;
    private final TagEvenimentService tagEvenimentService;

    @GetMapping("/evenimente")
    public String listEvenimente(Model model,
            @PageableDefault(size = 9, sort = "eventDate", direction = Sort.Direction.ASC) Pageable pageable,
            @RequestParam(required = false) UUID tagId) {
        Page<EvenimentResponseDto> page = tagId != null
                ? evenimentService.findAllPagedByTag(tagId, pageable)
                : evenimentService.findAllPaged(pageable);
        model.addAttribute("page", page);
        model.addAttribute("evenimente", page.getContent());
        model.addAttribute("allTags", tagEvenimentService.findAll());
        model.addAttribute("selectedTagId", tagId);
        return "evenimente/list";
    }
}
