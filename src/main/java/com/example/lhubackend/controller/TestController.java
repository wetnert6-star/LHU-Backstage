package com.example.lhubackend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
public class TestController {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/bcrypt")
    public String testBCrypt(@RequestParam String raw, @RequestParam String hashed) {
        boolean matches = passwordEncoder.matches(raw, hashed);
        return String.format("Raw: [%s], Hashed: [%s], Matches: %s", raw, hashed, matches);
    }
    
    @GetMapping("/generate-bcrypt")
    public String generateBCrypt(@RequestParam String password) {
        String hashed = passwordEncoder.encode(password);
        return String.format("Password: [%s], BCrypt Hash: [%s]", password, hashed);
    }
}
