package com.time.documentaccess.service;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.time.documentaccess.model.AccessRequest;
import com.time.documentaccess.model.AccessStatus;
import com.time.documentaccess.repository.AccessRequestRepository;

@ExtendWith(MockitoExtension.class)
class AccessRequestServiceTest {
    @Mock AccessRequestRepository requests;
    @Mock DocumentService documents;
    @Mock CurrentUserService current;

    @Test void approvalLookupMustMatchUserDocumentAndApprovedStatus() {
        when(requests.findFirstByUserIdAndDocumentIdAndStatus("user-1", "doc-1", AccessStatus.APPROVED))
                .thenReturn(Optional.empty());
        AccessRequestService service = new AccessRequestService(requests, documents, current);
        assertFalse(service.isApproved("user-1", "doc-1"));
        verify(requests).findFirstByUserIdAndDocumentIdAndStatus("user-1", "doc-1", AccessStatus.APPROVED);
    }

    @Test void approvedRequestLookupReturnsTrueOnlyForExactUserAndDocument() {
        when(requests.findFirstByUserIdAndDocumentIdAndStatus("user-1", "doc-1", AccessStatus.APPROVED))
                .thenReturn(Optional.of(new AccessRequest()));
        AccessRequestService service = new AccessRequestService(requests, documents, current);
        assertTrue(service.isApproved("user-1", "doc-1"));
    }
}
