
package com.studymark.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration)
            throws Exception {

        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .csrf(Customizer.withDefaults())

            .formLogin(AbstractHttpConfigurer::disable)

            .httpBasic(AbstractHttpConfigurer::disable)

            .requestCache(AbstractHttpConfigurer::disable)

            .sessionManagement(session -> session
                .sessionCreationPolicy(
                    SessionCreationPolicy.IF_REQUIRED
                )
            )

            .authorizeHttpRequests(auth -> auth

                .requestMatchers(
                    HttpMethod.GET,
                    "/api/v1/auth/csrf",
                    "/actuator/health"
                ).permitAll()

                .requestMatchers(
                    HttpMethod.POST,
                    "/api/v1/auth/register",
                    "/api/v1/auth/login"
                ).permitAll()

                .requestMatchers("/api/v1/admin/**")
                    .hasRole("ADMIN")

                .requestMatchers("/api/v1/**")
                    .authenticated()

                .anyRequest()
                    .denyAll()
            )

            .exceptionHandling(exception -> exception

                .authenticationEntryPoint(
                    (request, response, ex) -> {
                        response.setStatus(401);
                        response.setContentType(
                            "application/json"
                        );
                        response.getWriter().write(
                            """
                            {
                                "code": "UNAUTHORIZED",
                                "message": "Authentication required"
                            }
                            """
                        );
                    }
                )

                .accessDeniedHandler(
                    (request, response, ex) -> {
                        response.setStatus(403);
                        response.setContentType(
                            "application/json"
                        );
                        response.getWriter().write(
                            """
                            {
                                "code": "FORBIDDEN",
                                "message": "Access denied"
                            }
                            """
                        );
                    }
                )
            )

            .logout(AbstractHttpConfigurer::disable);

        return http.build();
    }
}
