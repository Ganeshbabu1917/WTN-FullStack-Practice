package com.example.api_gateway.config;

import java.util.Base64;
import java.util.List;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;

import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import reactor.core.publisher.Mono;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Value("${jwt.secret}")
    private String jwtSecret;

    // JWT Decoder
    @Bean
    public ReactiveJwtDecoder jwtDecoder() {

        byte[] keyBytes =
                Base64.getDecoder().decode(jwtSecret);

        SecretKey secretKey =
                new SecretKeySpec(
                        keyBytes, "HmacSHA256");

        NimbusReactiveJwtDecoder decoder =
                NimbusReactiveJwtDecoder
                        .withSecretKey(secretKey)
                        .macAlgorithm(MacAlgorithm.HS256)
                        .build();

        decoder.setJwtValidator(
                JwtValidators.createDefaultWithIssuer(
                        "auth-service"));

        return decoder;
    }

    // Security Filter Chain
    @Bean
    public SecurityWebFilterChain securityWebFilterChain(
            ServerHttpSecurity http) {

        return http

            .csrf(ServerHttpSecurity.CsrfSpec::disable)

            .cors(cors -> cors.configurationSource(
                    corsConfigurationSource()))

            .httpBasic(
                    ServerHttpSecurity.HttpBasicSpec::disable)

            .formLogin(
                    ServerHttpSecurity.FormLoginSpec::disable)

            .securityContextRepository(
                    NoOpServerSecurityContextRepository
                            .getInstance())

            .authorizeExchange(auth -> auth

                // CORS Preflight
                .pathMatchers(
                        HttpMethod.OPTIONS, "/**")
                .permitAll()

                // Public Authentication APIs
                .pathMatchers(
                        HttpMethod.POST,
                        "/auth/register",
                        "/auth/login")
                .permitAll()

                // Admin Authentication APIs
                .pathMatchers("/auth/admin/**")
                .hasRole("ADMIN")

                // Current User
                .pathMatchers(
                        HttpMethod.GET, "/auth/me")
                .authenticated()

                // Course Read Access
                .pathMatchers(
                        HttpMethod.GET,
                        "/courses",
                        "/courses/**")
                .hasAnyRole("ADMIN", "STUDENT")

                // Student Profile Read Access
                .pathMatchers(
                        HttpMethod.GET,
                        "/students/{id}")
                .hasAnyRole("ADMIN", "STUDENT")

                // Student Marks Read Access
                .pathMatchers(
                        HttpMethod.GET,
                        "/marks/student/{studentId}",
                        "/marks/total/{studentId}",
                        "/marks/average/{studentId}")
                .hasAnyRole("ADMIN", "STUDENT")

                // Remaining Student Management APIs
                .pathMatchers(
                        "/students",
                        "/students/**")
                .hasRole("ADMIN")

                // Remaining Marks Management APIs
                .pathMatchers(
                        "/marks",
                        "/marks/**")
                .hasRole("ADMIN")

                // Course Write Access
                .pathMatchers(
                        "/courses",
                        "/courses/**")
                .hasRole("ADMIN")

                // Deny Unknown Endpoints
                .anyExchange()
                .denyAll()
            )

            // JWT Authentication
            .oauth2ResourceServer(oauth2 -> oauth2

                .jwt(jwt -> jwt

                    .jwtDecoder(jwtDecoder())

                    .jwtAuthenticationConverter(token -> {

                        String role =
                                token.getClaimAsString("role");

                        if (!"ADMIN".equals(role)
                                && !"STUDENT".equals(role)) {

                            return Mono.just(
                                    new JwtAuthenticationToken(
                                            token,
                                            List.of()));
                        }

                        return Mono.just(
                                new JwtAuthenticationToken(
                                        token,
                                        List.of(
                                            new SimpleGrantedAuthority(
                                                "ROLE_" + role)
                                        )
                                )
                        );
                    })
                )
            )

            .build();
    }

    // CORS Configuration
    @Bean
    public CorsConfigurationSource
            corsConfigurationSource() {

        CorsConfiguration configuration =
                new CorsConfiguration();

        configuration.setAllowedOrigins(List.of(
                "http://localhost:3000",
                "http://localhost:5173",
                "http://localhost:4200"
        ));

        configuration.setAllowedMethods(List.of(
                "GET",
                "POST",
                "PUT",
                "DELETE",
                "PATCH",
                "OPTIONS"
        ));

        configuration.setAllowedHeaders(List.of(
                "Authorization",
                "Content-Type"
        ));

        configuration.setAllowCredentials(false);

        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration(
                "/**", configuration);

        return source;
    }
}