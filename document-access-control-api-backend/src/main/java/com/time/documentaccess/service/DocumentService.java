package com.time.documentaccess.service;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsResource;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.mongodb.client.gridfs.model.GridFSFile;
import com.time.documentaccess.dto.DocumentDtos;
import com.time.documentaccess.exception.ApiException;
import com.time.documentaccess.model.StoredDocument;
import com.time.documentaccess.repository.DocumentRepository;

@Service
public class DocumentService {
    private static final List<String> ALLOWED_TYPES=List.of("application/pdf","text/plain","image/png","image/jpeg",
            "application/msword","application/vnd.openxmlformats-officedocument.wordprocessingml.document");
    private final DocumentRepository documents; private final GridFsTemplate gridFs; private final CurrentUserService current;
    public DocumentService(DocumentRepository documents, GridFsTemplate gridFs, CurrentUserService current){this.documents=documents;this.gridFs=gridFs;this.current=current;}
    public DocumentDtos.DocumentView upload(String title,String description,String category,MultipartFile file) {
        if(title==null || title.isBlank()) throw ApiException.badRequest("Document title is required");
        if(file==null || file.isEmpty()) throw ApiException.badRequest("A non-empty document file is required");
        String type=file.getContentType()==null?"application/octet-stream":file.getContentType();
        if(!ALLOWED_TYPES.contains(type)) throw ApiException.badRequest("Unsupported file type. Upload PDF, DOC, DOCX, TXT, PNG or JPEG files.");
        String filename=file.getOriginalFilename()==null?"document":file.getOriginalFilename().replaceAll("[\\r\\n\\\\/]","_");
        try {
            ObjectId fileId=gridFs.store(file.getInputStream(),filename,type);
            StoredDocument d=new StoredDocument(); d.setTitle(title.trim()); d.setDescription(description); d.setCategory(category);
            d.setOriginalFileName(filename); d.setContentType(type); d.setSize(file.getSize()); d.setGridFsId(fileId.toHexString());
            var uploader=current.require(); d.setUploadedBy(uploader.getId()); d.setUploadedByName(uploader.getName());
            return view(documents.save(d));
        } catch(IOException ex){throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR,"Could not store uploaded document");}
    }
    public List<DocumentDtos.DocumentView> listActive(){return documents.findByActiveTrueOrderByUploadedAtDesc().stream().map(DocumentService::view).toList();}
    public List<DocumentDtos.DocumentView> listAll(){return documents.findAll().stream().map(DocumentService::view).toList();}
    public StoredDocument requireActive(String id){StoredDocument d=documents.findById(id).orElseThrow(()->ApiException.notFound("Document not found")); if(!d.isActive()) throw ApiException.notFound("Document not found"); return d;}
    public DocumentDtos.DocumentView update(String id,DocumentDtos.UpdateDocumentRequest request){
        StoredDocument d=documents.findById(id).orElseThrow(()->ApiException.notFound("Document not found"));
        d.setTitle(request.title().trim()); d.setDescription(request.description()); d.setCategory(request.category());
        if(request.active()!=null)d.setActive(request.active()); d.setUpdatedAt(Instant.now()); return view(documents.save(d));
    }
    public void deactivate(String id){StoredDocument d=documents.findById(id).orElseThrow(()->ApiException.notFound("Document not found")); d.setActive(false); d.setUpdatedAt(Instant.now()); documents.save(d);}
    public GridFsResource loadFile(StoredDocument d){
        GridFSFile file=gridFs.findOne(Query.query(Criteria.where("_id").is(new ObjectId(d.getGridFsId()))));
        if(file==null) throw ApiException.notFound("Document file is missing from storage");
        return gridFs.getResource(file);
    }
    public static DocumentDtos.DocumentView view(StoredDocument d){return new DocumentDtos.DocumentView(d.getId(),d.getTitle(),d.getDescription(),d.getCategory(),d.getOriginalFileName(),d.getContentType(),d.getSize(),d.getUploadedByName(),d.isActive(),d.getUploadedAt());}
}
