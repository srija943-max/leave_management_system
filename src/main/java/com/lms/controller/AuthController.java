package com.lms.controller;

import com.lms.config.CurrentUser;
import com.lms.model.User;
import com.lms.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserService userService;
    private final CurrentUser currentUser;

    public AuthController(UserService userService, CurrentUser currentUser) {
        this.userService = userService;
        this.currentUser = currentUser;
    }

    /** Home sends each role to its own dashboard. */
    @GetMapping("/")
    public String home(HttpSession session) {
        User u = currentUser.get(session);
        if (u == null) return "redirect:/login";
        return switch (u.getRole()) {
            case ADMIN -> "redirect:/admin/dashboard";
            case FACULTY -> "redirect:/faculty/dashboard";
            case STUDENT -> "redirect:/student/dashboard";
        };
    }

    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        return currentUser.get(session) != null ? "redirect:/" : "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam("email") String email, @RequestParam("password") String password,
                        HttpSession session, Model model) {
        return userService.authenticate(email, password)
                .map(u -> {
                    session.setAttribute(CurrentUser.SESSION_KEY, u.getId());
                    return "redirect:/";
                })
                .orElseGet(() -> {
                    model.addAttribute("error", "Email or password is incorrect.");
                    model.addAttribute("email", email);
                    return "login";
                });
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    @GetMapping("/account")
    public String account() { return "account"; }

    @PostMapping("/account/password")
    public String changePassword(@RequestParam("current") String current, @RequestParam("next") String next,
                                 HttpSession session, RedirectAttributes ra) {
        try {
            userService.changePassword(currentUser.get(session), current, next);
            ra.addFlashAttribute("success", "Password changed.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/account";
    }
}
