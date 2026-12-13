package com.time.documentaccess.model;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("revoked_tokens")
public class RevokedToken {
    @Id private String id;
    private String jti;
    @Indexed(expireAfter = "0s")
    private Instant expiresAt;
    public String getId(){return id;} public void setId(String v){id=v;}
    public String getJti(){return jti;} public void setJti(String v){jti=v;}
    public Instant getExpiresAt(){return expiresAt;} public void setExpiresAt(Instant v){expiresAt=v;}
}
