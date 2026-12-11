
package com.studymark.storage;

import java.util.UUID;

import com.studymark.document.entity.Document;

public interface DocumentStorage {

    void store(Document document, byte[] bytes);

    byte[] load(UUID documentId);
}
