package com.time.documentaccess.repository;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
import com.time.documentaccess.model.StoredDocument;

public interface DocumentRepository extends MongoRepository<StoredDocument, String> {
    List<StoredDocument> findByActiveTrueOrderByUploadedAtDesc();
}
