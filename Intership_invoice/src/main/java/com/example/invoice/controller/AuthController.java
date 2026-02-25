package com.example.invoice.controller;

import com.example.invoice.model.User;
import com.example.invoice.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        try {
            User registeredUser = userService.registerUser(user);
            return ResponseEntity.ok(registeredUser);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> creds, HttpServletRequest request) {
        String email = creds.get("email");
        String password = creds.get("password");

        Optional<User> userOpt = userService.findByEmail(email);

        if (userOpt.isPresent() && userService.checkPassword(password, userOpt.get().getPasswordHash())) {
            User user = userOpt.get();
            if (!"active".equalsIgnoreCase(user.getStatus())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Account is inactive"));
            }

            // Create Session
            HttpSession session = request.getSession(true);
            session.setAttribute("USER_ID", user.getUserId());
            session.setAttribute("ROLE", user.getRole());
            session.setAttribute("FULL_NAME", user.getFullName());

            return ResponseEntity.ok(Map.of(
                    "message", "Login successful",
                    "role", user.getRole(),
                    "redirect", "/dashboard.html"));
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid credentials"));
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(HttpSession session) {
        Object userId = session.getAttribute("USER_ID");
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Not logged in"));
        }
        return ResponseEntity.ok(Map.of(
                "userId", userId,
                "role", session.getAttribute("ROLE"),
                "fullName", session.getAttribute("FULL_NAME")));
    }
}
