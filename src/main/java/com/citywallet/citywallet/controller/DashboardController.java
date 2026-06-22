package com.citywallet.citywallet.controller;


import com.citywallet.citywallet.Service.UserService;
import com.citywallet.citywallet.dto.RegisterDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class DashboardController
{
    @GetMapping("/dashboard")
    public String showDashboard(Model model)
    {
        return "dashboard";
    }
}
