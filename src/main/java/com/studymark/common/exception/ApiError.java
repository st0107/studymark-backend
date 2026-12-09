
package com.studymark.common.exception;

public record ApiError(
    String code,
    String message
) {}
