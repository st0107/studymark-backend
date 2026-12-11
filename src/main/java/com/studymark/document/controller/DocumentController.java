
package com.studymark.document.controller;

import java.net.URI;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.studymark.document.dto.DocumentResponse;
import com.studymark.document.service.DocumentService;

@RestController
@RequestMapping("/api/v1/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(
            DocumentService documentService) {

        this.documentService = documentService;
    }

    @PostMapping(
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<DocumentResponse> uploadDocument(

            Authentication authentication,

            @RequestParam(
                value = "title",
                required = false
            ) String title,

            @RequestParam(
                value = "subject",
                required = false
            ) String subject,

            @RequestParam(
                value = "file",
                required = false
            ) MultipartFile file) {

        DocumentResponse document =
                documentService.uploadPersonalDocument(
                    authentication.getName(),
                    title,
                    subject,
                    file
                );

        URI location = URI.create(
            "/api/v1/documents/" + document.id()
        );

        return ResponseEntity
                .created(location)
                .body(document);
    }
}
