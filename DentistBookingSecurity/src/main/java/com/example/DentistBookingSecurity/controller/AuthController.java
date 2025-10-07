package com.example.DentistBookingSecurity.controller;


import com.example.DentistBookingSecurity.entity.User;
import com.example.DentistBookingSecurity.repository.RoleRepository;
import com.example.DentistBookingSecurity.repository.UserRepository;
import com.example.DentistBookingSecurity.security.JwtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired private UserRepository userRepo;
    @Autowired private RoleRepository roleRepo;
    @Autowired private PasswordEncoder encoder;
    @Autowired private JwtService jwtService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> req) {
        if (userRepo.findByEmail(req.get("email")).isPresent())
            return ResponseEntity.status(409).body("Email already registered");

        User user = new User();
        user.setUsername(req.get("username"));
        user.setEmail(req.get("email"));
        user.setPassword(encoder.encode(req.get("password")));
        user.getRoles().add(roleRepo.findByName("ROLE_USER").orElseThrow());
        userRepo.save(user);

        String token = jwtService.generateToken(user);
        return ResponseEntity.ok(Map.of("accessToken", token));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> req) {
        var user = userRepo.findByEmail(req.get("email"))
                .orElseThrow(() -> new RuntimeException("User not found with email " + req.get("email")));

        if (!encoder.matches(req.get("password"), user.getPassword()))
            return ResponseEntity.status(401).body("Invalid credentials");

        String token = jwtService.generateToken(user);
        return ResponseEntity.ok(Map.of("accessToken", token));
    }
}
