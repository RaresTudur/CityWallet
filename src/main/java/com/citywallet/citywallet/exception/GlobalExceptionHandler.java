package com.citywallet.citywallet.exception;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice
public class GlobalExceptionHandler
{
    @ExceptionHandler(CardTypeAlreadyExists.class)
    public String handleDuplicateCard(CardTypeAlreadyExists e, RedirectAttributes redirectAttributes)
    {
        redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        return "redirect:/card/new";
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public String handleResourceNotFound(ResourceNotFoundException e, RedirectAttributes redirectAttributes)
    {
        redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        return "redirect:/dashboard";
    }
}
