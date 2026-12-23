package com.placement.controller;

import com.placement.dto.RegisterForm;
import com.placement.model.Role;
import com.placement.model.User;
import com.placement.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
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
        this.users = users; this.encoder = encoder;
    }

    @GetMapping("/")
    public String root(Authentication auth) {
        if (auth != null && auth.isAuthenticated()) {
            boolean admin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            return admin ? "redirect:/admin/dashboard" : "redirect:/student/dashboard";
        }
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("form", new RegisterForm());
        return "register";
    }

    @PostMapping("/register")
    public String doRegister(@Valid @ModelAttribute("form") RegisterForm form, BindingResult br) {
        if (form.getEmail() != null) form.setEmail(form.getEmail().trim().toLowerCase());
        if (!br.hasErrors() && users.existsByEmail(form.getEmail())) {
            br.rejectValue("email", "duplicate", "This email is already registered.");
        }
        if (br.hasErrors()) return "register";
        users.save(new User(form.getName().trim(), form.getEmail(), encoder.encode(form.getPassword()), Role.STUDENT));
        return "redirect:/login?registered";
    }
}
