package com.example.invoice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            // Disable CSRF (important for H2 + APIs)
            .csrf(csrf -> csrf
                    .ignoringRequestMatchers("/h2-console/**")
                    .disable()
            )

            // Allow H2 Console frames
            .headers(headers -> headers
                    .frameOptions(frame -> frame.disable())
            )

            .authorizeHttpRequests(auth -> auth
                    .requestMatchers(
                            "/",
                            "/login.html",
                            "/register.html",
                            "/dashboard.html",
                            "/css/**",
                            "/js/**",
                            "/images/**",
                            "/api/auth/**",
                            "/h2-console/**"
                    ).permitAll()

                    .anyRequest().authenticated()
            )

            .sessionManagement(session ->
                    session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
            )

            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable());

        return http.build();
    }

    // ✅ ADD THIS BACK (VERY IMPORTANT)
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}