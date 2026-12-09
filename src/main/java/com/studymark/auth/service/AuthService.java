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

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import com.studymark.auth.dto.LoginRequest;
import com.studymark.user.dto.UpdateProfileRequest;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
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
    

	public Authentication authenticate(LoginRequest request) {
	
	    String email = request.email()
	            .trim()
	            .toLowerCase(Locale.ROOT);
	
	    if (request.password()
	            .getBytes(StandardCharsets.UTF_8).length > 72) {
	
	        throw invalidCredentialsException();
	    }
	
	    try {
	
	        return authenticationManager.authenticate(
	            UsernamePasswordAuthenticationToken.unauthenticated(
	                email,
	                request.password()
	            )
	        );
	
	    } catch (BadCredentialsException ex) {
	
	        throw invalidCredentialsException();
	    }
	}
	
	@Transactional(readOnly = true)
	public UserResponse getCurrentUser(String email) {
	
	    User user = userRepository.findByEmail(email)
	            .orElseThrow(() -> new ApiException(
	                HttpStatus.UNAUTHORIZED,
	                "UNAUTHORIZED",
	                "Authentication required"
	            ));
	
	    return UserResponse.from(user);
	}
	
	private ApiException invalidCredentialsException() {
	
	    return new ApiException(
	        HttpStatus.UNAUTHORIZED,
	        "INVALID_CREDENTIALS",
	        "Invalid email or password"
	    );
	}

	

	@Transactional
	public UserResponse updateProfile(
	        String email,
	        UpdateProfileRequest request) {
	
	    User user = userRepository.findByEmail(email)
	            .orElseThrow(() -> new ApiException(
	                HttpStatus.UNAUTHORIZED,
	                "UNAUTHORIZED",
	                "Authentication required"
	            ));
	
	    String displayName = request.displayName().trim();
	
	    if (!displayName.equals(user.getDisplayName())) {
	
	        user.updateDisplayName(displayName);
	
	        userRepository.flush();
	    }
	
	    return UserResponse.from(user);
	}

}
