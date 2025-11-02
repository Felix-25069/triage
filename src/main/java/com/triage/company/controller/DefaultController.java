package com.triage.company.controller;

import com.triage.company.entities.User;
import com.triage.company.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DefaultController {

    private final UserRepository userRepository;

    public DefaultController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Redirect user after login based on role
     */
    @GetMapping("/default")
    public String redirectAfterLogin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || auth.getAuthorities().isEmpty()) {
            return "redirect:/login";
        }

        String username = auth.getName();
        User user = userRepository.findByUsername(username).orElse(null);

        if (user == null) {
            return "redirect:/login?error=true";
        }

        return switch (user.getRole()) {
            case ADMIN -> "redirect:/admin/dashboard";
            case HOSPITAL -> "redirect:/hospital/dashboard";
            case COMMANDER -> "redirect:/commander/dashboard";
            case RESPONDER -> "redirect:/responder";
            default -> "redirect:/login?error=true";
        };
    }
}
