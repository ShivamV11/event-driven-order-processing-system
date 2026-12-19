
package com.example.order_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

import org.springframework.http.HttpMethod;

import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
@Configuration
@EnableWebSecurity
public class SecurityConfig {


    @Bean
    public JwtDecoder jwtDecoder() {

        String issuerUri =
                "http://localhost:8180/realms/order-processing";

        String jwkSetUri =
                issuerUri + "/protocol/openid-connect/certs";

        NimbusJwtDecoder decoder =
                NimbusJwtDecoder.withJwkSetUri(jwkSetUri).build();

        decoder.setJwtValidator(
                JwtValidators.createDefaultWithIssuer(issuerUri)
        );

        return decoder;
    }


    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            // REST APIs will use JWT, not browser sessions
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            // Disable CSRF for this stateless Bearer-token API
            .csrf(csrf -> csrf.disable())

            // Require authentication for every request
                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/orders"
                        ).hasRole("CUSTOMER")

                        .anyRequest().authenticated()
                )

            // Enable JWT Bearer token validation
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt
                                .jwtAuthenticationConverter(
                                        jwtAuthenticationConverter()
                                )
                        )
                );

        return http.build();
    }


    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter scopeConverter =
                new JwtGrantedAuthoritiesConverter();

        Converter<Jwt, Collection<GrantedAuthority>> authoritiesConverter =
                jwt -> {

                    Collection<GrantedAuthority> authorities =
                            new ArrayList<>();

                    // 1. Extract OAuth2 scopes
                    Collection<GrantedAuthority> scopeAuthorities =
                            scopeConverter.convert(jwt);

                    if (scopeAuthorities != null) {
                        authorities.addAll(scopeAuthorities);
                    }

                    // 2. Extract Keycloak realm roles
                    Map<String, Object> realmAccess =
                            jwt.getClaim("realm_access");

                    if (realmAccess != null) {

                        Object roles = realmAccess.get("roles");

                        if (roles instanceof Collection<?> roleNames) {

                            for (Object role : roleNames) {

                                authorities.add(
                                        new SimpleGrantedAuthority(
                                                "ROLE_" + role
                                        )
                                );
                            }
                        }
                    }

                    return authorities;
                };

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(
                authoritiesConverter
        );

        return converter;
    }

}
