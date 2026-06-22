package com.citywallet.citywallet.controller;


import com.citywallet.citywallet.Service.UserService;
import com.citywallet.citywallet.dto.RegisterDto;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class AuthController
{
    private final UserService userService;

    @GetMapping("/register")
    public String showRegister(Model model)
    {
        model.addAttribute("registerDto", new RegisterDto());
        return "auth/register";
    }

    @GetMapping("/login")
    public String showLogin()
    {
        return "auth/login";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute RegisterDto registerDto, Model model)
    {
        try
        {
            userService.register(registerDto);
            return "redirect:/login";
        }
        catch (Exception e)
        {
            model.addAttribute("error", e.getMessage());
            return "/auth/register";
        }
    }

}
