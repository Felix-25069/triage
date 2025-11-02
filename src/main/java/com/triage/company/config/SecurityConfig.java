package com.triage.company.config;

import com.triage.company.services.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@Configuration
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;

    public SecurityConfig(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/login", "/register", "/css/**", "/js/**").permitAll()
                .requestMatchers("/responder/**").hasRole("RESPONDER")
                .requestMatchers("/commander/**").hasRole("COMMANDER")
                .requestMatchers("/hospital/**").hasRole("HOSPITAL")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")           // Custom login page
                .successHandler(customSuccessHandler())  // Redirect based on role
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/auth/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )
            .csrf(csrf -> csrf.disable());

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationSuccessHandler customSuccessHandler() {
        return new AuthenticationSuccessHandler() {
            @Override
            public void onAuthenticationSuccess(HttpServletRequest request,
                                                HttpServletResponse response,
                                                org.springframework.security.core.Authentication authentication)
                    throws IOException, ServletException {

                String role = authentication.getAuthorities().iterator().next().getAuthority();

                // Remove ROLE_ prefix
                if (role.startsWith("ROLE_")) {
                    role = role.substring(5);
                }

                switch (role) {
                    case "RESPONDER":
                        response.sendRedirect("/responder");
                        break;
                    case "HOSPITAL":
                        response.sendRedirect("/hospital");
                        break;
                    case "COMMANDER":
                        response.sendRedirect("/commander");
                        break;
                    default:
                        response.sendRedirect("/login?error=true");
                        break;
                }
            }
        };
    }
}
