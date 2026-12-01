package com.example.MiniProjet.security.config;

import com.example.MiniProjet.security.services.AppUserDetailsService;
import com.example.MiniProjet.security.tokenisation.JwtFilter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtFilter jwtFilter;

    @Autowired
    public SecurityConfig(JwtFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // DaoAuthenticationProvider pour AuthenticationManager
    @Bean
    public DaoAuthenticationProvider authenticationProvider(AppUserDetailsService appUserDetailsService,
                                                            PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(appUserDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder);
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(DaoAuthenticationProvider authProvider) {
        return new ProviderManager(authProvider);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.cors(Customizer.withDefaults());
        http.csrf(csrf -> csrf.disable());
        http.sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        http.exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, authException) -> {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("text/plain;charset=UTF-8");
                    response.getWriter().write("Authentification requise");
                })
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    response.setContentType("text/plain;charset=UTF-8");
                    response.getWriter().write("Accès refusé : permissions insuffisantes");
                })
        );

        http.authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers("/auth/login").permitAll()
                .requestMatchers("/auth/register").permitAll()

                // Salles : consultation pour ADMIN & USER, gestion CRUD pour ADMIN uniquement
                .requestMatchers(HttpMethod.GET, "/salles/**").hasAnyRole("ADMIN", "USER")
                .requestMatchers(HttpMethod.POST, "/salles/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/salles/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/salles/**").hasRole("ADMIN")

                // Utilisateurs : ADMIN uniquement
                .requestMatchers("/utilisateurs/**").hasRole("ADMIN")

                // Réservations : règles fines ADMIN / USER
                .requestMatchers(HttpMethod.GET, "/reservations/calendrier").hasAnyRole("ADMIN", "USER")
                .requestMatchers(HttpMethod.GET, "/reservations/**").hasAnyRole("ADMIN", "USER")
                .requestMatchers(HttpMethod.POST, "/reservations").hasAnyRole("ADMIN", "USER")
                .requestMatchers(HttpMethod.PUT, "/reservations/*/annuler").hasAnyRole("ADMIN", "USER")
                .requestMatchers(HttpMethod.PUT, "/reservations/*/statut").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/reservations/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/reservations/**").hasRole("ADMIN")

                .anyRequest().authenticated()
        );

        http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
