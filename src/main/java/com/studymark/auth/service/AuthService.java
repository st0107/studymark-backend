
package com.studymark.auth.service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.studymark.auth.dto.RegisterRequest;
import com.studymark.common.exception.ApiException;
import com.studymark.user.dto.UserResponse;
import com.studymark.user.entity.User;
import com.studymark.user.repository.UserRepository;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        String displayName = request.displayName().trim();

        if (request.password()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ApiException(
                HttpStatus.BAD_REQUEST,
                "VALIDATION_ERROR",
                "Password must not exceed 72 UTF-8 bytes"
            );
        }

        if (userRepository.existsByEmail(email)) {
            throw duplicateEmailException();
        }

        String passwordHash = passwordEncoder.encode(
            request.password()
        );

        User user = new User(
            displayName,
            email,
            passwordHash
        );

        try {
            User savedUser = userRepository.saveAndFlush(user);

            return UserResponse.from(savedUser);

        } catch (DataIntegrityViolationException ex) {

            Throwable cause = ex;

            while (cause != null) {

                if (cause instanceof ConstraintViolationException violation
                        && "uk_users_email".equals(
                            violation.getConstraintName())) {

                    throw duplicateEmailException();
                }

                cause = cause.getCause();
            }

            throw ex;
        }
    }

    private ApiException duplicateEmailException() {

        return new ApiException(
            HttpStatus.CONFLICT,
            "EMAIL_ALREADY_EXISTS",
            "An account with this email already exists"
        );
    }
}
