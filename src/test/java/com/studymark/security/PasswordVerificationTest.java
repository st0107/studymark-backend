
package com.studymark.security;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.studymark.user.entity.User;
import com.studymark.user.repository.UserRepository;

@SpringBootTest
class PasswordVerificationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void shouldVerifyAlexPassword() {
        verifyPassword("alex@studymark.app");
    }

    @Test
    void shouldVerifySamPassword() {
        verifyPassword("sam@studymark.app");
    }

    @Test
    void shouldVerifyAdminPassword() {
        verifyPassword("admin@studymark.app");
    }

    private void verifyPassword(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow();

        assertTrue(
            passwordEncoder.matches(
                "StudyMark123!",
                user.getPasswordHash()
            )
        );

        assertFalse(
            passwordEncoder.matches(
                "WrongPassword",
                user.getPasswordHash()
            )
        );
    }
}
