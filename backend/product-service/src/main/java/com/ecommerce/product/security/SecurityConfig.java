package com.ecommerce.product.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.List;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authorizeHttpRequests(auth -> auth

            // Anyone can view products (public storefront)
            .requestMatchers(HttpMethod.GET, "/api/products/**")
            .permitAll()

            // Internal stock deduction
            .requestMatchers(
                HttpMethod.PATCH,
                "/api/products/*/stock/deduct"
            ).permitAll()

            // Internal inventory reservation APIs
            .requestMatchers(
                HttpMethod.POST,
                "/api/products/inventory/reservations"
            ).permitAll()

            .requestMatchers(
                HttpMethod.PATCH,
                "/api/products/inventory/reservations/**"
            ).permitAll()

            // Only ADMIN can create products
            .requestMatchers(HttpMethod.POST, "/api/products/**")
            .hasRole("ADMIN")

            // Only ADMIN can update products
            .requestMatchers(HttpMethod.PUT, "/api/products/**")
            .hasRole("ADMIN")

            // Only ADMIN can delete products
            .requestMatchers(HttpMethod.DELETE, "/api/products/**")
            .hasRole("ADMIN")

            .anyRequest().authenticated()
        )

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
            List.of("http://localhost:5173")
        );

        configuration.setAllowedMethods(
            List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
        );

        configuration.setAllowedHeaders(
            List.of("Authorization", "Content-Type", "X-Internal-Service-Token")
        );

        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
            new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}
