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
public class SecurityConfig {

    @Bean
    public static PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // ❗ Disable CSRF only for development
                .csrf(csrf -> csrf.disable())

                // ❗ Allow frontend and auth APIs
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/index.html", "/app.js", "/api/auth/**").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()
                        // Allow admin APIs only to ADMIN
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        // Allow user and transaction endpoints to USER or ADMIN
                        .requestMatchers("/api/user/**", "/api/transactions/**", "/api/dashboard/**")
                        .hasAnyRole("USER", "ADMIN")
                        .anyRequest().authenticated()
                )

                // ✅ Proper login config
                .formLogin(form -> form
                        .loginPage("/index.html")
                        .loginProcessingUrl("/api/auth/login")
                        .successHandler((request, response, authentication) -> {
                            // Write success response with JSON message
                            response.setContentType("application/json");
                            response.getWriter().write("{\"message\":\"Login successful\"}");
                            response.setStatus(200);
                        })
                        .failureHandler((request, response, exception) ->
                                response.sendError(401, "Invalid credentials"))
                        .permitAll()
                )

                // ✅ Proper logout config
                .logout(logout -> logout
                        .logoutRequestMatcher(new AntPathRequestMatcher("/api/auth/logout", "POST"))
                        .logoutSuccessHandler((request, response, authentication) -> {
                            response.setContentType("application/json");
                            response.getWriter().write("{\"message\":\"Logout successful\"}");
                            response.setStatus(200);
                        })
                        .permitAll()
                )

                // Allow H2 console
                .headers(headers -> headers.frameOptions(frame -> frame.disable()));

        return http.build();
    }
}
