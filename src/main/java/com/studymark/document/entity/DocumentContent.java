
package com.studymark.document.entity;

import java.util.Objects;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.*;

@Entity
@Table(name = "document_content")
public class DocumentContent {

    @Id
    @Column(name = "document_id")
    private UUID documentId;

    @MapsId
    @OneToOne(
        fetch = FetchType.LAZY,
        optional = false
    )
    @JoinColumn(name = "document_id")
    private Document document;

    @JdbcTypeCode(SqlTypes.VARBINARY)
    @Column(
        name = "pdf_bytes",
        nullable = false,
        updatable = false,
        columnDefinition = "BYTEA"
    )
    private byte[] pdfBytes;

    // Required by JPA
    protected DocumentContent() {
    }

    public DocumentContent(
            Document document,
            byte[] pdfBytes) {

        this.document =
                Objects.requireNonNull(document);

        this.pdfBytes =
                Objects.requireNonNull(pdfBytes);
    }

    public UUID getDocumentId() {
        return documentId;
    }

    public Document getDocument() {
        return document;
    }

    public byte[] getPdfBytes() {
        return pdfBytes;
    }
}
