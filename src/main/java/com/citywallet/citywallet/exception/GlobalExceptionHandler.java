package com.citywallet.citywallet.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CardTypeAlreadyExists.class)
    public String handleDuplicateCard(CardTypeAlreadyExists e, RedirectAttributes redirectAttributes) {
        log.warn("Duplicate card type attempted: {}", e.getMessage());
        redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        return "redirect:/card/new";
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public String handleResourceNotFound(ResourceNotFoundException e, RedirectAttributes redirectAttributes) {
        log.warn("Resource not found: {}", e.getMessage());
        if (!isAuthenticated()) {
            return "redirect:/login";
        }
        redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        return "redirect:/dashboard";
    }

    @ExceptionHandler(InsufficientBalanceException.class)
    public String handleInsufficientBalance(InsufficientBalanceException e,
                                             HttpServletRequest request,
                                             RedirectAttributes redirectAttributes) {
        log.warn("Insufficient balance: {}", e.getMessage());
        redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        String referer = request.getHeader("Referer");
        return "redirect:" + (referer != null ? referer : "/dashboard");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public String handleIllegalArgument(IllegalArgumentException e, RedirectAttributes redirectAttributes) {
        log.warn("Illegal argument: {}", e.getMessage());
        redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        return "redirect:/dashboard";
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public String handleDataIntegrity(DataIntegrityViolationException e, RedirectAttributes redirectAttributes) {
        log.error("Data integrity violation: {}", e.getMostSpecificCause().getClass().getSimpleName());
        redirectAttributes.addFlashAttribute("errorMessage",
                "Operațiunea nu a putut fi finalizată din cauza unor date invalide. Te rugăm să reîncerci.");
        return "redirect:/dashboard";
    }

    @ExceptionHandler(DataAccessException.class)
    public String handleDataAccess(DataAccessException e, RedirectAttributes redirectAttributes) {
        log.error("Data access error: {}", e.getMessage());
        redirectAttributes.addFlashAttribute("errorMessage",
                "A apărut o eroare la accesarea datelor. Te rugăm să reîncerci.");
        return "redirect:/dashboard";
    }

    @ExceptionHandler(AccessDeniedException.class)
    public String handleAccessDenied(AccessDeniedException e) throws AccessDeniedException {
        throw e;
    }

    @ExceptionHandler(Exception.class)
    public String handleGeneric(Exception e, RedirectAttributes redirectAttributes) {
        log.error("Unexpected error: {}", e.getMessage(), e);
        if (!isAuthenticated()) {
            return "redirect:/login";
        }
        redirectAttributes.addFlashAttribute("errorMessage",
                "A apărut o eroare neașteptată. Te rugăm să reîncerci.");
        return "redirect:/dashboard";
    }

    private boolean isAuthenticated() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken);
    }
}
