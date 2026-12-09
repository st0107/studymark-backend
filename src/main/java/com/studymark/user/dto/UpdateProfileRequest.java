
package com.studymark.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(

    @NotBlank(message = "Display name is required")
    @Size(max = 100, message = "Display name is too long")
    String displayName

) {}
