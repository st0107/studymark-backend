
package com.studymark.document.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.studymark.document.entity.DocumentContent;

@Repository
public interface DocumentContentRepository
        extends JpaRepository<DocumentContent, UUID> {
}
