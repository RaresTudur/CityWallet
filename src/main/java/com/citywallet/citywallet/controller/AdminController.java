package com.citywallet.citywallet.controller;

import com.citywallet.citywallet.Service.EvenimentService;
import com.citywallet.citywallet.Service.TagEvenimentService;
import com.citywallet.citywallet.Service.UserService;
import com.citywallet.citywallet.dto.EvenimentCreateDto;
import com.citywallet.citywallet.dto.EvenimentResponseDto;
import com.citywallet.citywallet.dto.TagEvenimentDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final EvenimentService evenimentService;
    private final TagEvenimentService tagEvenimentService;
    private final UserService userService;

    @GetMapping
    public String adminDashboard() {
        return "redirect:/admin/evenimente";
    }

    @GetMapping("/evenimente")
    public String listEvenimente(Model model) {
        model.addAttribute("evenimente", evenimentService.findAll());
        return "admin/eveniment-list";
    }

    @GetMapping("/evenimente/new")
    public String newEvenimentForm(Model model) {
        model.addAttribute("evenimentCreateDto", new EvenimentCreateDto());
        model.addAttribute("allTags", tagEvenimentService.findAll());
        return "admin/eveniment-form";
    }

    @GetMapping("/evenimente/{id}/edit")
    public String editEvenimentForm(@PathVariable UUID id, Model model) {
        EvenimentResponseDto e = evenimentService.findById(id);
        EvenimentCreateDto dto = new EvenimentCreateDto(
                e.getName(), e.getLocation(), e.getEventDate(), e.getPrice(), e.getTotalSeats(), e.getTagIds());
        model.addAttribute("evenimentCreateDto", dto);
        model.addAttribute("evenimentId", id);
        model.addAttribute("allTags", tagEvenimentService.findAll());
        return "admin/eveniment-form";
    }

    @PostMapping("/evenimente")
    public String createEveniment(@Valid @ModelAttribute("evenimentCreateDto") EvenimentCreateDto dto,
                                  BindingResult bindingResult, Model model,
                                  RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "admin/eveniment-form";
        }
        evenimentService.create(dto);
        redirectAttributes.addFlashAttribute("successMessage", "Evenimentul a fost creat!");
        return "redirect:/admin/evenimente";
    }

    @PostMapping("/evenimente/{id}")
    public String updateEveniment(@PathVariable UUID id,
                                  @Valid @ModelAttribute("evenimentCreateDto") EvenimentCreateDto dto,
                                  BindingResult bindingResult, Model model,
                                  RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("evenimentId", id);
            return "admin/eveniment-form";
        }
        evenimentService.update(id, dto);
        redirectAttributes.addFlashAttribute("successMessage", "Evenimentul a fost actualizat!");
        return "redirect:/admin/evenimente";
    }

    @PostMapping("/evenimente/{id}/delete")
    public String deleteEveniment(@PathVariable UUID id, RedirectAttributes redirectAttributes) {
        evenimentService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Evenimentul a fost șters!");
        return "redirect:/admin/evenimente";
    }

    @GetMapping("/tags")
    public String listTags(Model model) {
        model.addAttribute("tags", tagEvenimentService.findAll());
        model.addAttribute("tagDto", new TagEvenimentDto());
        return "admin/tag-list";
    }

    @PostMapping("/tags")
    public String createTag(@Valid @ModelAttribute("tagDto") TagEvenimentDto dto,
                            BindingResult bindingResult, Model model,
                            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("tags", tagEvenimentService.findAll());
            return "admin/tag-list";
        }
        tagEvenimentService.create(dto);
        redirectAttributes.addFlashAttribute("successMessage", "Tag creat!");
        return "redirect:/admin/tags";
    }

    @PostMapping("/tags/{id}/delete")
    public String deleteTag(@PathVariable UUID id, RedirectAttributes redirectAttributes) {
        tagEvenimentService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Tag șters!");
        return "redirect:/admin/tags";
    }

    @GetMapping("/users")
    public String listUsers(Model model) {
        model.addAttribute("users", userService.findAll());
        return "admin/user-list";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable UUID id, RedirectAttributes redirectAttributes) {
        try {
            userService.deleteUser(id);
            redirectAttributes.addFlashAttribute("successMessage", "Utilizatorul a fost șters.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/users";
    }
}
