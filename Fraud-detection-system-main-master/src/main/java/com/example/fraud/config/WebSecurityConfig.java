package com.example.fraud.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig { // RENAMED CLASS HERE

    @Bean
    public static PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Disabling CSRF for this demo's API interactions
                .csrf(csrf -> csrf.disable())

                // Define Authorization Rules
                .authorizeHttpRequests(auth -> auth
                        // Public Endpoints (accessible without login)
                        .requestMatchers("/", "/index.html", "/app.js", "/api/auth/**").permitAll()
                        // H2 console for development
                        .requestMatchers("/h2-console/**").permitAll()

                        // Admin Endpoints (requires ROLE_ADMIN)
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")

                        // User Endpoints (requires login, USER or ADMIN role)
                        .requestMatchers("/api/user/**", "/api/transactions/**", "/api/dashboard/**").hasAnyRole("USER", "ADMIN")

                        // All other requests must be authenticated
                        .anyRequest().authenticated()
                )

                // Configure Form Login for session management
                .formLogin(form -> form
                        .loginPage("/index.html")
                        .loginProcessingUrl("/api/auth/login")
                        .successHandler((request, response, authentication) -> response.setStatus(200)) // Send 200 OK
                        .failureHandler((request, response, exception) -> response.sendError(401, "Invalid credentials")) // Send 401 Unauthorized
                        .permitAll()
                )

                // Configure Logout
                .logout(logout -> logout
                        .logoutRequestMatcher(new AntPathRequestMatcher("/api/auth/logout", "POST"))
                        .logoutSuccessHandler((request, response, authentication) -> response.setStatus(200)) // Send 200 OK
                        .permitAll()
                )

                // Allow frames for H2 console
                .headers(headers -> headers.frameOptions(frame -> frame.disable()));

        return http.build();
    }
}