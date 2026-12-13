package com.time.documentaccess.dto;

import java.time.Instant;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import com.time.documentaccess.model.AccessStatus;

public final class AccessRequestDtos {
    private AccessRequestDtos() {}
    public record CreateRequest(@NotBlank @Size(max=1000) String reason) {}
    public record DecisionRequest(AccessStatus status, @Size(max=1000) String reviewComment) {}
    public record AccessRequestView(String id, String documentId, String documentTitle, String userId,
                                    String userName, String userEmail, String reason, AccessStatus status,
                                    String reviewedByName, String reviewComment, Instant requestedAt, Instant reviewedAt) {}
}
