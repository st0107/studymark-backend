
package com.studymark.storage;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.studymark.common.exception.ApiException;
import com.studymark.document.entity.Document;
import com.studymark.document.entity.DocumentContent;
import com.studymark.document.repository.DocumentContentRepository;

@Service
public class DatabaseDocumentStorage
        implements DocumentStorage {

    private final DocumentContentRepository
            contentRepository;

    public DatabaseDocumentStorage(
            DocumentContentRepository contentRepository) {

        this.contentRepository = contentRepository;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void store(
            Document document,
            byte[] bytes) {

        if (document.getSizeBytes() != bytes.length) {

            throw new IllegalStateException(
                "Document content size mismatch"
            );
        }

        DocumentContent content =
                new DocumentContent(document, bytes);

        contentRepository.save(content);
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] load(UUID documentId) {

        return contentRepository.findById(documentId)
                .map(DocumentContent::getPdfBytes)
                .orElseThrow(() -> new ApiException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "DOCUMENT_CONTENT_MISSING",
                    "Document content is unavailable"
                ));
    }
}
