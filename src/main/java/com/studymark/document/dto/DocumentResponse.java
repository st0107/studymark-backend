
package com.studymark.document.dto;

import java.time.Instant;
import java.util.UUID;

import com.studymark.document.entity.Document;
import com.studymark.document.enums.DocumentScope;

public record DocumentResponse(

    UUID id,
    String title,
    String description,
    String subject,
    DocumentScope scope,
    DocumentStatus status,
    UUID uploadedBy,
    int pageCount,
    long sizeBytes,
    int contentVersion,
    Instant createdAt,
    Instant updatedAt,
    int lastPage,
    long annotationCount

) {

    public static DocumentResponse from(
            Document document,
            int lastPage,
            long annotationCount) {

        DocumentStatus status =
                document.getScope() == DocumentScope.PERSONAL
                ? DocumentStatus.ACTIVE
                : switch (document.getPublicationStatus()) {
                    case DRAFT -> DocumentStatus.DRAFT;
                    case PUBLISHED -> DocumentStatus.PUBLISHED;
                };

        return new DocumentResponse(
            document.getId(),
            document.getTitle(),
            "",
            document.getSubject(),
            document.getScope(),
            status,
            document.getUploadedBy(),
            document.getPageCount(),
            document.getSizeBytes(),
            document.getContentVersion(),
            document.getCreatedAt(),
            document.getUpdatedAt(),
            lastPage,
            annotationCount
        );
    }
}
