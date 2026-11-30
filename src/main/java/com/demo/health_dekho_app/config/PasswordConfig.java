package com.demo.health_dekho_app.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public String configuredPasswordHash(
            PasswordEncoder passwordEncoder,
            @Value("${app.insurance.admin.password}") String password) {

        return passwordEncoder.encode(password);
    }
}
