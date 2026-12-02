package com.example.MiniProjet.security.services;

import com.example.MiniProjet.model.Role;
import com.example.MiniProjet.model.Utilisateur;
import com.example.MiniProjet.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AppUserDetailsService implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public AppUserDetailsService(UtilisateurRepository utilisateurRepository,
                                 @Lazy PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        Utilisateur utilisateur = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé"));

        Role role = utilisateur.getRole() != null ? utilisateur.getRole() : Role.USER;

        return org.springframework.security.core.userdetails.User
                .withUsername(utilisateur.getEmail())
                .password(utilisateur.getMotDePasse())
                .roles(role.name())
                .build();
    }

    public boolean existsByEmail(String email) {
        return utilisateurRepository.findByEmail(email).isPresent();
    }

    public Utilisateur saveUser(String nom, String prenom, String email, String motDePasse, String role) {
        Utilisateur user = new Utilisateur();
        user.setNom(nom != null ? nom : "");
        user.setPrenom(prenom != null ? prenom : "");
        user.setEmail(email);
        user.setMotDePasse(passwordEncoder.encode(motDePasse));
        if (role != null && !role.trim().isEmpty()) {
            user.setRole(Role.valueOf(role.toUpperCase()));
        } else {
            user.setRole(Role.USER);
        }
        return utilisateurRepository.save(user);
    }
}
