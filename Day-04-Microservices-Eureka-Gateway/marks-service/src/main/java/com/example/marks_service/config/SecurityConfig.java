
package com.example.marks_service.config;

import java.util.Base64;
import java.util.List;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.core.authority.SimpleGrantedAuthority;

import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;

import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import org.springframework.security.web.SecurityFilterChain;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Value("${jwt.secret}")
    private String jwtSecret;

    // JWT Decoder
    @Bean
    public JwtDecoder jwtDecoder() {

        byte[] keyBytes =
                Base64.getDecoder().decode(jwtSecret);

        SecretKey secretKey =
                new SecretKeySpec(keyBytes, "HmacSHA256");

        NimbusJwtDecoder decoder =
                NimbusJwtDecoder.withSecretKey(secretKey)
                        .macAlgorithm(MacAlgorithm.HS256)
                        .build();

        decoder.setJwtValidator(
                JwtValidators.createDefaultWithIssuer(
                        "auth-service"));

        return decoder;
    }

    // JWT Role Converter
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(jwt -> {

            String role = jwt.getClaimAsString("role");

            if ("ADMIN".equals(role)
                    || "STUDENT".equals(role)) {

                return List.of(
                        new SimpleGrantedAuthority(
                                "ROLE_" + role));
            }

            return List.of();
        });

        return converter;
    }

    // Security Filter Chain
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)

                .cors(cors -> cors.configurationSource(
                        corsConfigurationSource()))

                .httpBasic(AbstractHttpConfigurer::disable)

                .formLogin(AbstractHttpConfigurer::disable)

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                HttpMethod.OPTIONS, "/**")
                        .permitAll()

                        // Students can access only their own marks
                        .requestMatchers(
                                HttpMethod.GET,
                                "/marks/student/{studentId}",
                                "/marks/total/{studentId}",
                                "/marks/average/{studentId}")

                        .access((authentication, context) -> {

                            var currentUser =
                                    authentication.get();

                            if (currentUser == null
                                    || !currentUser.isAuthenticated()) {

                                return new AuthorizationDecision(false);
                            }

                            boolean isAdmin =
                                    currentUser.getAuthorities()
                                            .stream()
                                            .anyMatch(authority ->
                                                    authority.getAuthority()
                                                            .equals("ROLE_ADMIN"));

                            if (isAdmin) {

                                return new AuthorizationDecision(true);
                            }

                            if (!(currentUser instanceof
                                    JwtAuthenticationToken jwtAuth)) {

                                return new AuthorizationDecision(false);
                            }

                            boolean isStudent =
                                    currentUser.getAuthorities()
                                            .stream()
                                            .anyMatch(authority ->
                                                    authority.getAuthority()
                                                            .equals("ROLE_STUDENT"));

                            if (!isStudent) {

                                return new AuthorizationDecision(false);
                            }

                            Object studentId =
                                    jwtAuth.getToken()
                                            .getClaims()
                                            .get("studentId");

                            String requestedId =
                                    context.getVariables()
                                            .get("studentId");

                            boolean allowed =
                                    studentId != null
                                            && requestedId != null
                                            && requestedId.equals(
                                                    studentId.toString());

                            return new AuthorizationDecision(allowed);
                        })

                        // Remaining marks APIs: ADMIN only
                        .requestMatchers(
                                "/marks",
                                "/marks/**")
                        .hasRole("ADMIN")

                        // Actuator endpoints: ADMIN only
                        .requestMatchers(
                                "/actuator",
                                "/actuator/**")
                        .hasRole("ADMIN")

                        .anyRequest()
                        .denyAll())

                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt ->
                                jwt.decoder(jwtDecoder())
                                        .jwtAuthenticationConverter(
                                                jwtAuthenticationConverter())));

        return http.build();
    }

    // CORS Configuration
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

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
