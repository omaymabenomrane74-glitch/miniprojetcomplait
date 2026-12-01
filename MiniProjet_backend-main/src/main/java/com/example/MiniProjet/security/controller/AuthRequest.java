package com.example.MiniProjet.security.controller;

public class AuthRequest {
    private String nom;
    private String prenom;
    private String email;
    private String motDePasse;
    private String role;

    // Compatibilité avec le format username/password de l'Atelier 5
    private String username;
    private String password;

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getEmail() {
        return (email != null && !email.isEmpty()) ? email : username;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMotDePasse() {
        return (motDePasse != null && !motDePasse.isEmpty()) ? motDePasse : password;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
