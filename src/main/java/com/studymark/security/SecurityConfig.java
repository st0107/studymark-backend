
package com.studymark.security;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.session.ChangeSessionIdAuthenticationStrategy;
import org.springframework.security.web.authentication.session.CompositeSessionAuthenticationStrategy;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfAuthenticationStrategy;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;

import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.security.web.authentication.logout.CompositeLogoutHandler;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.authentication.logout.CookieClearingLogoutHandler;
import org.springframework.security.web.csrf.CsrfLogoutHandler;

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
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    public CsrfTokenRepository csrfTokenRepository() {
        return new HttpSessionCsrfTokenRepository();
    }

    @Bean
    public SessionAuthenticationStrategy sessionAuthenticationStrategy(
            CsrfTokenRepository csrfTokenRepository) {

        return new CompositeSessionAuthenticationStrategy(
            List.of(
                new ChangeSessionIdAuthenticationStrategy(),
                new CsrfAuthenticationStrategy(csrfTokenRepository)
            )
        );
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            SecurityContextRepository securityContextRepository,
            CsrfTokenRepository csrfTokenRepository)
            throws Exception {

        http
            .csrf(csrf -> csrf
                .csrfTokenRepository(csrfTokenRepository)
            )

            .securityContext(context -> context
                .securityContextRepository(securityContextRepository)
                .requireExplicitSave(true)
            )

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
                        response.setContentType("application/json");

                        response.getWriter().write("""
                            {
                                "code": "UNAUTHORIZED",
                                "message": "Authentication required"
                            }
                            """);
                    }
                )

                .accessDeniedHandler(
                    (request, response, ex) -> {

                        response.setStatus(403);
                        response.setContentType("application/json");

                        response.getWriter().write("""
                            {
                                "code": "FORBIDDEN",
                                "message": "Access denied"
                            }
                            """);
                    }
                )
            )

            .logout(AbstractHttpConfigurer::disable);

        return http.build();
    }
    

	@Bean
	public LogoutHandler logoutHandler(
	        SecurityContextRepository securityContextRepository,
	        CsrfTokenRepository csrfTokenRepository) {
	
	    SecurityContextLogoutHandler securityLogoutHandler =
	            new SecurityContextLogoutHandler();
	
	    securityLogoutHandler.setInvalidateHttpSession(true);
	
	    securityLogoutHandler.setClearAuthentication(true);
	
	    securityLogoutHandler.setSecurityContextRepository(
	        securityContextRepository
	    );
	
	    return new CompositeLogoutHandler(
	        new CsrfLogoutHandler(csrfTokenRepository),
	        securityLogoutHandler,
	        new CookieClearingLogoutHandler("JSESSIONID")
	    );
	}

}
