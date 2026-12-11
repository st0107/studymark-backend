
package com.studymark.document.validation;

public record ValidatedPdf(
    byte[] bytes,
    String originalFilename,
    int pageCount,
    long sizeBytes
) {}
