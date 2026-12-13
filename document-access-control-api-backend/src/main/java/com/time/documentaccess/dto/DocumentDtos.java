package com.time.documentaccess.dto;

import java.time.Instant;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class DocumentDtos {
    private DocumentDtos() {}
    public record DocumentView(String id, String title, String description, String category, String originalFileName,
                               String contentType, long size, String uploadedByName, boolean active, Instant uploadedAt) {}
    public record UpdateDocumentRequest(@NotBlank @Size(max=160) String title,
                                        @Size(max=2000) String description, @Size(max=80) String category,
                                        Boolean active) {}
}
