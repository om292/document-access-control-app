package com.time.documentaccess.model;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("access_requests")
@CompoundIndex(name="user_document_status_idx", def="{'userId':1,'documentId':1,'status':1}")
public class AccessRequest {
    @Id private String id;
    private String documentId;
    private String documentTitle;
    private String userId;
    private String userName;
    private String userEmail;
    private String reason;
    private AccessStatus status = AccessStatus.PENDING;
    private String reviewedBy;
    private String reviewedByName;
    private String reviewComment;
    private Instant requestedAt = Instant.now();
    private Instant reviewedAt;

    public String getId(){return id;} public void setId(String v){id=v;}
    public String getDocumentId(){return documentId;} public void setDocumentId(String v){documentId=v;}
    public String getDocumentTitle(){return documentTitle;} public void setDocumentTitle(String v){documentTitle=v;}
    public String getUserId(){return userId;} public void setUserId(String v){userId=v;}
    public String getUserName(){return userName;} public void setUserName(String v){userName=v;}
    public String getUserEmail(){return userEmail;} public void setUserEmail(String v){userEmail=v;}
    public String getReason(){return reason;} public void setReason(String v){reason=v;}
    public AccessStatus getStatus(){return status;} public void setStatus(AccessStatus v){status=v;}
    public String getReviewedBy(){return reviewedBy;} public void setReviewedBy(String v){reviewedBy=v;}
    public String getReviewedByName(){return reviewedByName;} public void setReviewedByName(String v){reviewedByName=v;}
    public String getReviewComment(){return reviewComment;} public void setReviewComment(String v){reviewComment=v;}
    public Instant getRequestedAt(){return requestedAt;} public void setRequestedAt(Instant v){requestedAt=v;}
    public Instant getReviewedAt(){return reviewedAt;} public void setReviewedAt(Instant v){reviewedAt=v;}
}
