
package com.studymark.user.dto;

import java.time.Instant;
import java.util.UUID;

import com.studymark.user.entity.User;
import com.studymark.user.enums.Role;

public record UserResponse(

    UUID id,
    String displayName,
    String email,
    Role role,
    Instant createdAt,
    Instant updatedAt

) {

    public static UserResponse from(User user) {

        return new UserResponse(
            user.getId(),
            user.getDisplayName(),
            user.getEmail(),
            user.getRole(),
            user.getCreatedAt(),
            user.getUpdatedAt()
        );
    }
}
