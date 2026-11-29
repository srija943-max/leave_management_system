package com.lms.service;

import com.lms.model.Role;
import com.lms.model.User;
import com.lms.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepo;
    private final PasswordEncoder encoder;

    public UserService(UserRepository userRepo, PasswordEncoder encoder) {
        this.userRepo = userRepo;
        this.encoder = encoder;
    }

    public Optional<User> authenticate(String email, String rawPassword) {
        if (email == null || rawPassword == null) return Optional.empty();
        return userRepo.findByEmailIgnoreCase(email.trim())
                .filter(u -> encoder.matches(rawPassword, u.getPassword()));
    }

    public User create(String name, String email, String rawPassword, Role role, String department, String idNumber) {
        if (isBlank(name) || isBlank(email) || isBlank(rawPassword) || role == null) {
            throw new IllegalArgumentException("Name, email, password and role are required.");
        }
        if (rawPassword.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters.");
        }
        if (userRepo.existsByEmailIgnoreCase(email.trim())) {
            throw new IllegalArgumentException("A user with email " + email.trim() + " already exists.");
        }
        User u = new User(name.trim(), email.trim().toLowerCase(), encoder.encode(rawPassword),
                role, trimOrNull(department), trimOrNull(idNumber));
        return userRepo.save(u);
    }

    public void changePassword(User user, String current, String next) {
        if (!encoder.matches(current, user.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }
        if (next == null || next.length() < 6) {
            throw new IllegalArgumentException("New password must be at least 6 characters.");
        }
        user.setPassword(encoder.encode(next));
        userRepo.save(user);
    }

    public User get(Long id) {
        return userRepo.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found."));
    }

    public List<User> byRole(Role role) { return userRepo.findByRoleOrderByNameAsc(role); }

    public long count(Role role) { return userRepo.countByRole(role); }

    private static boolean isBlank(String s) { return s == null || s.isBlank(); }
    private static String trimOrNull(String s) { return isBlank(s) ? null : s.trim(); }
}
