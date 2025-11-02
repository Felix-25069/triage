package com.triage.company.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ViewController {

    // Login page
    @GetMapping("/login")
    public String login() {
        return "login"; // resolves to login.html in templates
    }

    // Register page
    @GetMapping("/register")
    public String register() {
        return "register"; // resolves to register.html in templates
    }

    // Home page or root redirect
    @GetMapping("/")
    public String home() {
        return "redirect:/login"; // redirect root to login
    }
}
