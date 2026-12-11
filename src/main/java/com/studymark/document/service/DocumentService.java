
package com.studymark.document.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.studymark.common.exception.ApiException;
import com.studymark.document.dto.DocumentResponse;
import com.studymark.document.validation.PdfValidationService;
import com.studymark.document.validation.ValidatedPdf;

@Service
public class DocumentService {

    private final PdfValidationService pdfValidationService;

    private final DocumentUploadPersistenceService
            uploadPersistenceService;

    public DocumentService(
            PdfValidationService pdfValidationService,
            DocumentUploadPersistenceService
                    uploadPersistenceService) {

        this.pdfValidationService = pdfValidationService;
        this.uploadPersistenceService =
                uploadPersistenceService;
    }

    public DocumentResponse uploadPersonalDocument(
            String email,
            String title,
            String subject,
            MultipartFile file) {

        // 1. Validate document title
        String normalizedTitle = validateText(
            title,
            "Title",
            255
        );

        // 2. Validate document subject
        String normalizedSubject = validateText(
            subject,
            "Subject",
            100
        );

        // 3. Validate PDF and calculate metadata
        ValidatedPdf pdf =
                pdfValidationService.validate(file);

        // 4. Persist metadata and PDF atomically
        return uploadPersistenceService
                .persistPersonalDocument(
                    email,
                    normalizedTitle,
                    normalizedSubject,
                    pdf
                );
    }

    private String validateText(
            String value,
            String fieldName,
            int maxLength) {

        if (value == null || value.isBlank()) {

            throw new ApiException(
                HttpStatus.BAD_REQUEST,
                "VALIDATION_ERROR",
                fieldName + " is required"
            );
        }

        String normalized = value.strip();

        if (normalized.length() > maxLength) {

            throw new ApiException(
                HttpStatus.BAD_REQUEST,
                "VALIDATION_ERROR",
                fieldName + " must not exceed "
                    + maxLength + " characters"
            );
        }

        if (normalized.indexOf('\0') >= 0) {

            throw new ApiException(
                HttpStatus.BAD_REQUEST,
                "VALIDATION_ERROR",
                fieldName + " contains invalid characters"
            );
        }

        return normalized;
    }
}
