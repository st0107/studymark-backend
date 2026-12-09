
package com.studymark.user.controller;

import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthTestController {

    @GetMapping("/api/v1/test/auth")
    public Map<String, Object> testAuth(
            Authentication authentication) {

        return Map.of(
            "authenticated", authentication.isAuthenticated(),
            "email", authentication.getName(),
            "authorities", authentication.getAuthorities()
        );
    }
}
