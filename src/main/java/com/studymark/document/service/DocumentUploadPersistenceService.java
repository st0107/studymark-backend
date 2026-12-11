
package com.studymark.document.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.studymark.common.exception.ApiException;
import com.studymark.document.dto.DocumentResponse;
import com.studymark.document.entity.Document;
import com.studymark.document.repository.DocumentRepository;
import com.studymark.document.validation.ValidatedPdf;
import com.studymark.storage.DocumentStorage;
import com.studymark.user.entity.User;
import com.studymark.user.repository.UserRepository;

@Service
public class DocumentUploadPersistenceService {

    private final UserRepository userRepository;

    private final DocumentRepository documentRepository;

    private final DocumentStorage documentStorage;

    public DocumentUploadPersistenceService(
            UserRepository userRepository,
            DocumentRepository documentRepository,
            DocumentStorage documentStorage) {

        this.userRepository = userRepository;
        this.documentRepository = documentRepository;
        this.documentStorage = documentStorage;
    }

    @Transactional
    public DocumentResponse persistPersonalDocument(
            String email,
            String title,
            String subject,
            ValidatedPdf pdf) {

        // 1. Resolve authenticated user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "UNAUTHORIZED",
                    "Authentication required"
                ));

        // 2. Create personal document metadata
        Document document = Document.createPersonal(
            user.getId(),
            title,
            subject,
            pdf.originalFilename(),
            pdf.sizeBytes(),
            pdf.pageCount()
        );

        // 3. Persist document metadata
        Document savedDocument =
                documentRepository.save(document);

        // 4. Persist PDF binary content
        documentStorage.store(
            savedDocument,
            pdf.bytes()
        );

        // 5. Transform entity into response DTO
        return DocumentResponse.from(
            savedDocument,
            0,
            0
        );
    }
}
