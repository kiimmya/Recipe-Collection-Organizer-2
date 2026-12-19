package com.example.demo;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {
        http.authorizeHttpRequests(auth -> auth

                        // Только администратор
                        .requestMatchers("/admin", "/admin/**").hasRole("ADMIN")

                        // Просмотр рецептов доступен всем
                        .requestMatchers(HttpMethod.GET, "/api/recipes", "/api/recipes/**").permitAll()

                        // Изменение данных только для администратора
                        .requestMatchers("/api/**").hasRole("ADMIN")

                        // Остальные страницы доступны всем
                        .anyRequest().permitAll()
                )

                // Форма входа администратора
                .formLogin(withDefaults())

                // Выход из аккаунта
                .logout(withDefaults());

        return http.build();
    }
}