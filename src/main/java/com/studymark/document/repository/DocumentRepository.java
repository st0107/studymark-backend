
package com.studymark.document.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.studymark.document.entity.Document;
import com.studymark.document.enums.DocumentScope;
import com.studymark.document.enums.PublicationStatus;

@Repository
public interface DocumentRepository
        extends JpaRepository<Document, UUID> {

    // Personal document library
    List<Document>
        findAllByScopeAndUploadedByOrderByCreatedAtDescIdDesc(
            DocumentScope scope,
            UUID uploadedBy,
            Pageable pageable
        );

    // Published shared document library
    List<Document>
        findAllByScopeAndPublicationStatusOrderByCreatedAtDescIdDesc(
            DocumentScope scope,
            PublicationStatus publicationStatus,
            Pageable pageable
        );

    // Admin shared document library
    List<Document> findAllByScopeOrderByCreatedAtDescIdDesc(
            DocumentScope scope,
            Pageable pageable
        );

    // Find personal document belonging to a specific user
    Optional<Document> findByIdAndScopeAndUploadedBy(
            UUID id,
            DocumentScope scope,
            UUID uploadedBy
        );

    // Find a published shared document
    Optional<Document> findByIdAndScopeAndPublicationStatus(
            UUID id,
            DocumentScope scope,
            PublicationStatus publicationStatus
        );

    // Find a shared document for admin management
    Optional<Document> findByIdAndScope(
            UUID id,
            DocumentScope scope
        );
}
