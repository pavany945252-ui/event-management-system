package com.example.events.controller;

import com.example.events.model.User;
import com.example.events.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    private final UserRepository users;
    private final PasswordEncoder encoder;

    public AuthController(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    /** Sends each signed-in person to the right starting page. */
    @GetMapping("/")
    public String home(Authentication auth) {
        boolean admin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return admin ? "redirect:/admin/create" : "redirect:/events";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("form", new RegisterForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterForm form, BindingResult result) {
        String email = form.getEmail() == null ? "" : form.getEmail().trim().toLowerCase(java.util.Locale.ROOT);
        form.setEmail(email);
        if (form.getName() != null) form.setName(form.getName().trim());
        if (!result.hasFieldErrors("email") && users.existsByEmail(email)) {
            result.rejectValue("email", "duplicate", "That email is already registered. Log in instead.");
        }
        if (result.hasErrors()) {
            return "register";
        }
        try {
            users.saveAndFlush(new User(form.getName(), email, encoder.encode(form.getPassword()), "ROLE_USER"));
        } catch (DataIntegrityViolationException ex) {
            result.rejectValue("email", "duplicate", "That email is already registered. Log in instead.");
            return "register";
        }
        return "redirect:/login?registered";
    }
}
