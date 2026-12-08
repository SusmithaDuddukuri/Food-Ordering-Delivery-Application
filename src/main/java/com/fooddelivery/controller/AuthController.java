package com.fooddelivery.controller;

import com.fooddelivery.model.User;
import com.fooddelivery.service.UserService;
import com.fooddelivery.util.Role;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute User user,
                           @RequestParam(defaultValue = "CUSTOMER") String role,
                           RedirectAttributes ra) {
        if (userService.existsByEmail(user.getEmail())) {
            ra.addFlashAttribute("error", "Email already registered");
            return "redirect:/register";
        }
        try {
            user.setRole(Role.valueOf(role.toUpperCase()));
        } catch (Exception e) {
            user.setRole(Role.CUSTOMER);
        }
        userService.register(user);
        ra.addFlashAttribute("success", "Registration successful! Please login.");
        return "redirect:/login";
    }
}
