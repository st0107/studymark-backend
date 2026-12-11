
package com.studymark.document.validation;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.studymark.common.exception.ApiException;

@Service
public class PdfValidationService {

    private static final int MAX_FILE_SIZE =
            25 * 1024 * 1024;

    private static final int MAX_PAGE_COUNT = 1000;

    public ValidatedPdf validate(MultipartFile file) {

        // 1. Validate file presence
        if (file == null || file.isEmpty()) {
            throw new ApiException(
                HttpStatus.BAD_REQUEST,
                "VALIDATION_ERROR",
                "PDF file is required"
            );
        }

        // 2. Validate reported file size
        if (file.getSize() > MAX_FILE_SIZE) {
            throw fileTooLarge();
        }

        // 3. Read uploaded bytes with an upper limit
        byte[] bytes;

        try (InputStream input = file.getInputStream()) {

            bytes = input.readNBytes(MAX_FILE_SIZE + 1);

        } catch (IOException ex) {

            throw new ApiException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "FILE_READ_ERROR",
                "Unable to read uploaded file"
            );
        }

        // 4. Validate actual file size
        if (bytes.length > MAX_FILE_SIZE) {
            throw fileTooLarge();
        }

        // 5. Validate PDF signature
        if (!hasPdfSignature(bytes)) {
            throw invalidPdf("Only PDF files are supported");
        }

        // 6. Sanitize original filename
        String filename = sanitizeFilename(
            file.getOriginalFilename()
        );

        // 7. Parse PDF using PDFBox
        try (PDDocument pdf = Loader.loadPDF(bytes)) {

            // 8. Reject encrypted documents
            if (pdf.isEncrypted()) {
                throw invalidPdf(
                    "Encrypted PDF files are not supported"
                );
            }

            // 9. Calculate actual page count
            int pageCount = pdf.getNumberOfPages();

            if (pageCount < 1) {
                throw invalidPdf(
                    "PDF must contain at least one page"
                );
            }

            if (pageCount > MAX_PAGE_COUNT) {
                throw invalidPdf(
                    "PDF must not exceed 1000 pages"
                );
            }

            // 10. Return validated content
            return new ValidatedPdf(
                bytes,
                filename,
                pageCount,
                bytes.length
            );

        } catch (InvalidPasswordException ex) {

            throw invalidPdf(
                "Password-protected PDFs are not supported"
            );

        } catch (IOException ex) {

            throw invalidPdf(
                "Unable to parse PDF file"
            );
        }
    }

    private boolean hasPdfSignature(byte[] bytes) {

        if (bytes.length < 5) {
            return false;
        }

        String signature = new String(
            bytes,
            0,
            5,
            StandardCharsets.US_ASCII
        );

        return "%PDF-".equals(signature);
    }

    private String sanitizeFilename(String filename) {

        if (filename == null || filename.isBlank()) {
            return "document.pdf";
        }

        String normalized = filename.replace('\\', '/');

        normalized = normalized.substring(
            normalized.lastIndexOf('/') + 1
        );

        normalized = normalized
                .replaceAll("\\p{Cntrl}", "")
                .strip();

        if (normalized.isBlank()
                || normalized.equals(".")
                || normalized.equals("..")) {

            return "document.pdf";
        }

        if (normalized.length() > 255) {
            throw new ApiException(
                HttpStatus.BAD_REQUEST,
                "VALIDATION_ERROR",
                "Filename is too long"
            );
        }

        return normalized;
    }

    private ApiException fileTooLarge() {

        return new ApiException(
            HttpStatus.valueOf(413),
            "FILE_TOO_LARGE",
            "PDF must not exceed 25 MiB"
        );
    }

    private ApiException invalidPdf(String message) {

        return new ApiException(
            HttpStatus.BAD_REQUEST,
            "INVALID_PDF",
            message
        );
    }
}
