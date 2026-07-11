package com.henrikac.heartbeatmonitor.controllers.web;

import com.henrikac.heartbeatmonitor.dtos.SignupForm;
import com.henrikac.heartbeatmonitor.exceptions.UserAlreadyExistsException;
import com.henrikac.heartbeatmonitor.services.AuthService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
public class AuthenticationController {
    private final AuthService authService;

    public AuthenticationController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/signup")
    public String signup(Model model) {
        model.addAttribute("form", new SignupForm("", "", ""));
        return "auth/signup";
    }

    @PostMapping("/signup")
    public String signup(
            @Valid @ModelAttribute("form") SignupForm signupForm,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            return "auth/signup";
        }

        try {
            this.authService.register(signupForm);
        } catch (UserAlreadyExistsException e) {
            bindingResult.rejectValue("email", "email.exist", e.getMessage());

            return "auth/signup";
        }

        redirectAttributes.addFlashAttribute("success", "Account created successfully");

        return "redirect:/auth/login";
    }
}
