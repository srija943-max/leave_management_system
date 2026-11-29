package com.lms.config;

import com.lms.model.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Makes "me" (the logged-in user) available to every page for the top bar. */
@ControllerAdvice
public class GlobalModel {

    private final CurrentUser currentUser;

    public GlobalModel(CurrentUser currentUser) { this.currentUser = currentUser; }

    @ModelAttribute("me")
    public User me(HttpSession session) {
        return currentUser.get(session);
    }
}
