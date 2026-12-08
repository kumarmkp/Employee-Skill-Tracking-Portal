
package com.example.controller;

import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.example.employeeportal.dto.LoginRequest;
import com.example.employeeportal.dto.LoginResponse;
import com.example.repository.UserRepository;
import com.example.entity.User;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "http://localhost:3000")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {

        System.out.println("Login Request Received");

        User user = userRepository.findByEmail(request.getEmail());

        if (user == null) {
            return ResponseEntity.badRequest()
                    .body("User not found");
        }

        String enteredPassword = request.getPassword();
        String storedPassword = user.getPassword();

        if (enteredPassword == null || storedPassword == null) {
            return ResponseEntity.badRequest()
                    .body("Invalid password");
        }

        boolean passwordMatches;

        // Check BCrypt encrypted passwords
        if (storedPassword.startsWith("$2a$")
                || storedPassword.startsWith("$2b$")
                || storedPassword.startsWith("$2y$")) {

            passwordMatches = passwordEncoder.matches(
                    enteredPassword, storedPassword);

        } else {

            // Support existing plain-text accounts
            passwordMatches = Objects.equals(
                    enteredPassword, storedPassword);

            // Convert old password to BCrypt after successful login
            if (passwordMatches) {

                user.setPassword(
                        passwordEncoder.encode(enteredPassword));

                userRepository.save(user);

                System.out.println(
                        "Existing password upgraded to BCrypt");
            }
        }

        if (!passwordMatches) {
            return ResponseEntity.badRequest()
                    .body("Invalid password");
        }

        System.out.println("Login successful for: " + user.getEmail());

        LoginResponse response = new LoginResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getEmployeeId()
        );

        return ResponseEntity.ok(response);
    }
}
