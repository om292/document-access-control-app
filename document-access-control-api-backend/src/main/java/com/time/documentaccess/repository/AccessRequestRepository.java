package com.time.documentaccess.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
import com.time.documentaccess.model.AccessRequest;
import com.time.documentaccess.model.AccessStatus;

public interface AccessRequestRepository extends MongoRepository<AccessRequest, String> {
    List<AccessRequest> findByUserIdOrderByRequestedAtDesc(String userId);
    List<AccessRequest> findByStatusOrderByRequestedAtAsc(AccessStatus status);
    Optional<AccessRequest> findFirstByUserIdAndDocumentIdAndStatusIn(String userId, String documentId, List<AccessStatus> statuses);
    Optional<AccessRequest> findFirstByUserIdAndDocumentIdAndStatus(String userId, String documentId, AccessStatus status);
}
