package com.time.documentaccess.model;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("documents")
public class StoredDocument {
    @Id private String id;
    private String title;
    private String description;
    private String category;
    private String originalFileName;
    private String contentType;
    private long size;
    private String gridFsId;
    private String uploadedBy;
    private String uploadedByName;
    @Indexed private boolean active = true;
    private Instant uploadedAt = Instant.now();
    private Instant updatedAt = Instant.now();

    public String getId(){return id;} public void setId(String v){id=v;}
    public String getTitle(){return title;} public void setTitle(String v){title=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public String getCategory(){return category;} public void setCategory(String v){category=v;}
    public String getOriginalFileName(){return originalFileName;} public void setOriginalFileName(String v){originalFileName=v;}
    public String getContentType(){return contentType;} public void setContentType(String v){contentType=v;}
    public long getSize(){return size;} public void setSize(long v){size=v;}
    public String getGridFsId(){return gridFsId;} public void setGridFsId(String v){gridFsId=v;}
    public String getUploadedBy(){return uploadedBy;} public void setUploadedBy(String v){uploadedBy=v;}
    public String getUploadedByName(){return uploadedByName;} public void setUploadedByName(String v){uploadedByName=v;}
    public boolean isActive(){return active;} public void setActive(boolean v){active=v;}
    public Instant getUploadedAt(){return uploadedAt;} public void setUploadedAt(Instant v){uploadedAt=v;}
    public Instant getUpdatedAt(){return updatedAt;} public void setUpdatedAt(Instant v){updatedAt=v;}
}
