package com.time.documentaccess.repository;

import org.springframework.data.mongodb.repository.MongoRepository;
import com.time.documentaccess.model.RevokedToken;

public interface RevokedTokenRepository extends MongoRepository<RevokedToken, String> {
    boolean existsByJti(String jti);
}
