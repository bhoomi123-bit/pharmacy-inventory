package com.pharmacy.inventory.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    /** Admin login check: send HTTP Basic credentials; 200 = valid, 401 = invalid. */
    @GetMapping("/login")
    public Map<String, Object> login(Authentication auth) {
        return Map.of("message", "Login successful", "username", auth.getName());
    }
}
