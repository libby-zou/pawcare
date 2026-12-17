package com.pawcare.admin;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/** Separate login for /admin/**. Everything else is still handled by SecurityConfig. */
@Configuration
public class AdminSecurityConfig {

    @Bean
    @Order(1)
    public SecurityFilterChain adminFilterChain(HttpSecurity http, PasswordEncoder encoder,
            @Value("${pawcare.admin.email}") String email,
            @Value("${pawcare.admin.password}") String password) throws Exception {

        DaoAuthenticationProvider admins = new DaoAuthenticationProvider();
        admins.setPasswordEncoder(encoder);
        admins.setUserDetailsService(new InMemoryUserDetailsManager(
                User.withUsername(email).password(encoder.encode(password)).roles("ADMIN").build()));

        http
                .securityMatcher("/admin/**")
                .authenticationManager(new ProviderManager(admins))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/admin/css/**", "/admin/image/**",
                                "/admin/banned.html", "/admin/error.html").permitAll()
                        .anyRequest().hasRole("ADMIN"))
                .formLogin(form -> form
                        .loginPage("/admin/login")
                        .usernameParameter("email")
                        .defaultSuccessUrl("/admin/adminPanel", true)
                        .failureUrl("/admin/error.html")
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/admin/logout")
                        .logoutSuccessUrl("/admin/login"));

        return http.build();
    }
}
