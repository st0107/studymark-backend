
CREATE TABLE documents (
    id UUID PRIMARY KEY,
    uploaded_by UUID NOT NULL,
    title VARCHAR(255) NOT NULL,
    subject VARCHAR(100) NOT NULL,
    scope VARCHAR(20) NOT NULL,
    publication_status VARCHAR(20),
    original_filename VARCHAR(255) NOT NULL,
    size_bytes BIGINT NOT NULL,
    page_count INTEGER NOT NULL,
    content_version INTEGER NOT NULL DEFAULT 1,

    created_at TIMESTAMPTZ NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMPTZ NOT NULL
        DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_documents_uploaded_by
        FOREIGN KEY (uploaded_by)
        REFERENCES users(id)
        ON DELETE RESTRICT,

    CONSTRAINT chk_documents_scope
        CHECK (scope IN ('SHARED', 'PERSONAL')),

    CONSTRAINT chk_documents_publication
        CHECK (
            (
                scope = 'PERSONAL'
                AND publication_status IS NULL
            )
            OR
            (
                scope = 'SHARED'
                AND publication_status IS NOT NULL
                AND publication_status
                    IN ('DRAFT', 'PUBLISHED')
            )
        ),

    CONSTRAINT chk_documents_title
        CHECK (CHAR_LENGTH(TRIM(title)) > 0),

    CONSTRAINT chk_documents_subject
        CHECK (CHAR_LENGTH(TRIM(subject)) > 0),

    CONSTRAINT chk_documents_size
        CHECK (size_bytes BETWEEN 1 AND 26214400),

    CONSTRAINT chk_documents_page_count
        CHECK (page_count BETWEEN 1 AND 1000),

    CONSTRAINT chk_documents_content_version
        CHECK (content_version >= 1)
);

CREATE TABLE document_content (
    document_id UUID PRIMARY KEY,
    pdf_bytes BYTEA NOT NULL,

    CONSTRAINT fk_document_content_document
        FOREIGN KEY (document_id)
        REFERENCES documents(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_document_content_size
        CHECK (
            OCTET_LENGTH(pdf_bytes)
            BETWEEN 1 AND 26214400
        )
);

CREATE INDEX idx_documents_uploaded_by
    ON documents(uploaded_by);

CREATE INDEX idx_documents_personal_library
    ON documents(uploaded_by, created_at DESC)
    WHERE scope = 'PERSONAL';

CREATE INDEX idx_documents_shared_library
    ON documents(created_at DESC)
    WHERE scope = 'SHARED'
      AND publication_status = 'PUBLISHED';

CREATE INDEX idx_documents_admin_library
    ON documents(created_at DESC)
    WHERE scope = 'SHARED';
