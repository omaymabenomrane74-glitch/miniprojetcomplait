package com.example.MiniProjet.security.controller;

import com.example.MiniProjet.security.services.AppUserDetailsService;
import com.example.MiniProjet.security.tokenisation.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;
    private final AppUserDetailsService appUserDetailsService;

    @Autowired
    public AuthController(AuthenticationManager authManager,
                          JwtUtil jwtUtil,
                          AppUserDetailsService appUserDetailsService) {
        this.authManager = authManager;
        this.jwtUtil = jwtUtil;
        this.appUserDetailsService = appUserDetailsService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request) {
        try {
            if (request == null || request.getEmail() == null || request.getMotDePasse() == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Email et mot de passe obligatoires");
            }
            Authentication auth = authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail().trim(), request.getMotDePasse())
            );

            UserDetails user = appUserDetailsService.loadUserByUsername(request.getEmail().trim());
            String token = jwtUtil.generateToken(user);

            return ResponseEntity.ok(Map.of("token", token));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Email ou mot de passe incorrect");
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody AuthRequest request) {
        if (request == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Données d'inscription manquantes");
        }
        if (request.getNom() == null || request.getNom().trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Le nom est obligatoire");
        }
        if (request.getPrenom() == null || request.getPrenom().trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Le prénom est obligatoire");
        }
        if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("L'email est obligatoire");
        }
        if (request.getMotDePasse() == null || request.getMotDePasse().trim().length() < 4) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Le mot de passe doit contenir au moins 4 caractères");
        }
        if (appUserDetailsService.existsByEmail(request.getEmail().trim())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Email déjà utilisé");
        }

        // Sécurité : un visiteur qui s'inscrit obtient TOUJOURS le rôle USER (jamais ADMIN)
        appUserDetailsService.saveUser(
                request.getNom().trim(),
                request.getPrenom().trim(),
                request.getEmail().trim(),
                request.getMotDePasse(),
                "USER"
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", "Utilisateur créé avec succès"));
    }
}
