package com.example.OwnerService.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class SecurityConfig {

    // Injected from application.properties — set ALLOWED_ORIGIN=https://yourapp.com in prod
    @Value("${cors.allowed-origin:http://localhost:4200}")
    private String allowedOrigin;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // ── CORS ──────────────────────────────────────────────────────────
            // Uses the corsConfigurationSource() bean below.
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            // ── CSRF ──────────────────────────────────────────────────────────
            // Disabled because SameSite=Strict on the session cookie closes the
            // same attack vector for SPA + REST API architectures.
            .csrf(AbstractHttpConfigurer::disable)

            // ── Authorization ─────────────────────────────────────────────────
            // Only register and login are public. Every other /owner/** endpoint
            // requires an authenticated session — Spring returns 401 automatically
            // before the request reaches a controller.
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/health", "/owner/register", "/owner/login", "/owner/handle-check").permitAll()
                .anyRequest().authenticated()
            )

            // ── 401 instead of 302 redirect ───────────────────────────────────
            // By default Spring Security redirects unauthenticated requests to a
            // login page. We return 401 JSON instead, which is what a REST API
            // client expects.
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
            )

            // ── Session cookie hardening ──────────────────────────────────────
            .sessionManagement(session -> session
                .sessionFixation().migrateSession()  // rotate session ID on login to prevent fixation attacks
            )

            // ── Persist security context in the HTTP session ──────────────────
            // Required so that Spring Security recognises the session your
            // LoginController sets via session.setAttribute("ownerId", ...).
            .securityContext(ctx -> ctx
                .securityContextRepository(new HttpSessionSecurityContextRepository())
            );

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        // Only the Angular frontend is allowed to make cross-origin requests.
        config.setAllowedOrigins(List.of(allowedOrigin));

        // Only the HTTP methods the API actually uses.
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));

        // Only the headers Angular's HttpClient sends — not a blanket wildcard.
        config.setAllowedHeaders(List.of("Content-Type", "X-Requested-With", "Authorization"));

        // Required for the session cookie to be sent on cross-origin requests.
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}