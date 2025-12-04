package com.parts.management;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable()) //
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/products").authenticated() //
                        .anyRequest().permitAll() //
                )
                .httpBasic(Customizer.withDefaults()); // Login popup

        return http.build();
    }
}

// package com.parts.management;

// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import
// org.springframework.security.config.annotation.web.builders.HttpSecurity;
// import org.springframework.security.web.SecurityFilterChain;

// @Configuration
// public class SecurityConfig {

// @Bean
// public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

// http
// .csrf(csrf -> csrf.disable())
// .authorizeHttpRequests(auth -> auth
// .anyRequest().permitAll() // Allow EVERYTHING without login
// )
// .httpBasic(httpBasic -> httpBasic.disable()) // Disable login popup
// .formLogin(form -> form.disable()); // Disable form login too

// return http.build();
// }
// }
