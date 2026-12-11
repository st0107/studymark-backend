
package com.studymark.document.service;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.studymark.common.exception.ApiException;
import com.studymark.document.entity.Document;
import com.studymark.document.enums.DocumentScope;
import com.studymark.document.enums.PublicationStatus;
import com.studymark.document.repository.DocumentRepository;
import com.studymark.user.entity.User;
import com.studymark.user.repository.UserRepository;

@Service
public class DocumentAccessService {

    private final UserRepository userRepository;

    private final DocumentRepository documentRepository;

    public DocumentAccessService(
            UserRepository userRepository,
            DocumentRepository documentRepository) {

        this.userRepository = userRepository;
        this.documentRepository = documentRepository;
    }

    // Resolve current authenticated user's UUID
    public UUID requireCurrentUserId(String email) {

        return userRepository.findByEmail(email)
                .map(User::getId)
                .orElseThrow(() -> new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "UNAUTHORIZED",
                    "Authentication required"
                ));
    }

    // Read access: owned personal or published shared
    public Document requireReadableDocument(
            UUID documentId,
            UUID userId) {

        return documentRepository
                .findByIdAndScopeAndUploadedBy(
                    documentId,
                    DocumentScope.PERSONAL,
                    userId
                )
                .or(() -> documentRepository
                    .findByIdAndScopeAndPublicationStatus(
                        documentId,
                        DocumentScope.SHARED,
                        PublicationStatus.PUBLISHED
                    ))
                .orElseThrow(this::documentNotFound);
    }

    // Write access: owned personal documents only
    public Document requireOwnedPersonalDocument(
            UUID documentId,
            UUID userId) {

        return documentRepository
                .findByIdAndScopeAndUploadedBy(
                    documentId,
                    DocumentScope.PERSONAL,
                    userId
                )
                .orElseThrow(this::documentNotFound);
    }

    private ApiException documentNotFound() {

        return new ApiException(
            HttpStatus.NOT_FOUND,
            "DOCUMENT_NOT_FOUND",
            "Document not found"
        );
    }
}
