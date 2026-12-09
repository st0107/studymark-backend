
package com.studymark.document.entity;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import com.studymark.document.enums.DocumentScope;
import com.studymark.document.enums.PublicationStatus;

import jakarta.persistence.*;

@Entity
@Table(name = "documents")
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "uploaded_by",
            nullable = false,
            updatable = false)
    private UUID uploadedBy;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(nullable = false, length = 100)
    private String subject;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false,
            length = 20,
            updatable = false)
    private DocumentScope scope;

    @Enumerated(EnumType.STRING)
    @Column(name = "publication_status", length = 20)
    private PublicationStatus publicationStatus;

    @Column(name = "original_filename",
            nullable = false,
            length = 255,
            updatable = false)
    private String originalFilename;

    @Column(name = "size_bytes",
            nullable = false,
            updatable = false)
    private long sizeBytes;

    @Column(name = "page_count",
            nullable = false,
            updatable = false)
    private int pageCount;

    @Column(name = "content_version",
            nullable = false,
            updatable = false)
    private int contentVersion = 1;

    @Column(name = "created_at",
            nullable = false,
            updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    // Required by JPA
    protected Document() {
    }

    private Document(
            UUID uploadedBy,
            String title,
            String subject,
            DocumentScope scope,
            PublicationStatus publicationStatus,
            String originalFilename,
            long sizeBytes,
            int pageCount) {

        this.uploadedBy = Objects.requireNonNull(uploadedBy);
        this.title = title;
        this.subject = subject;
        this.scope = scope;
        this.publicationStatus = publicationStatus;
        this.originalFilename = originalFilename;
        this.sizeBytes = sizeBytes;
        this.pageCount = pageCount;
    }

    // Factory method for personal documents
    public static Document createPersonal(
            UUID uploadedBy,
            String title,
            String subject,
            String originalFilename,
            long sizeBytes,
            int pageCount) {

        return new Document(
            uploadedBy,
            title,
            subject,
            DocumentScope.PERSONAL,
            null,
            originalFilename,
            sizeBytes,
            pageCount
        );
    }

    // Factory method for shared documents
    public static Document createShared(
            UUID uploadedBy,
            String title,
            String subject,
            String originalFilename,
            long sizeBytes,
            int pageCount) {

        return new Document(
            uploadedBy,
            title,
            subject,
            DocumentScope.SHARED,
            PublicationStatus.DRAFT,
            originalFilename,
            sizeBytes,
            pageCount
        );
    }

    // Entity lifecycle callbacks

    @PrePersist
    private void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    private void onUpdate() {
        updatedAt = Instant.now();
    }

    // Controlled business operations

    public void updateTitle(String title) {

        if (scope != DocumentScope.PERSONAL) {
            throw new IllegalStateException(
                "Only personal documents can be renamed"
            );
        }

        this.title = title;
    }

    public void updatePublicationStatus(
            PublicationStatus status) {

        if (scope != DocumentScope.SHARED) {
            throw new IllegalStateException(
                "Only shared documents can be published"
            );
        }

        this.publicationStatus =
                Objects.requireNonNull(status);
    }

    // Getters

    public UUID getId() {
        return id;
    }

    public UUID getUploadedBy() {
        return uploadedBy;
    }

    public String getTitle() {
        return title;
    }

    public String getSubject() {
        return subject;
    }

    public DocumentScope getScope() {
        return scope;
    }

    public PublicationStatus getPublicationStatus() {
        return publicationStatus;
    }

    public String getOriginalFilename() {
        return originalFilename;
    }

    public long getSizeBytes() {
        return sizeBytes;
    }

    public int getPageCount() {
        return pageCount;
    }

    public int getContentVersion() {
        return contentVersion;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
