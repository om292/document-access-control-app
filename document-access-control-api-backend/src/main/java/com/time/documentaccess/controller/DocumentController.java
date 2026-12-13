package com.time.documentaccess.controller;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.time.documentaccess.dto.ApiResponse;
import com.time.documentaccess.dto.DocumentDtos;
import com.time.documentaccess.exception.ApiException;
import com.time.documentaccess.model.StoredDocument;
import com.time.documentaccess.service.AccessRequestService;
import com.time.documentaccess.service.CurrentUserService;
import com.time.documentaccess.service.DocumentService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api")
public class DocumentController {
    private final DocumentService documents; private final AccessRequestService requests; private final CurrentUserService current;
    public DocumentController(DocumentService documents,AccessRequestService requests,CurrentUserService current){this.documents=documents;this.requests=requests;this.current=current;}
    @GetMapping("/documents") @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ApiResponse<List<DocumentDtos.DocumentView>> list(){return ApiResponse.ok("Available documents",documents.listActive());}
    @PostMapping(value="/documents/{id}/access-requests",consumes=MediaType.APPLICATION_JSON_VALUE) @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<com.time.documentaccess.dto.AccessRequestDtos.AccessRequestView>> request(@PathVariable String id,@jakarta.validation.Valid @org.springframework.web.bind.annotation.RequestBody com.time.documentaccess.dto.AccessRequestDtos.CreateRequest body){
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Access request submitted",requests.create(id,body)));
    }
    @GetMapping("/access-requests/my") @PreAuthorize("hasRole('USER')")
    public ApiResponse<List<com.time.documentaccess.dto.AccessRequestDtos.AccessRequestView>> mine(){return ApiResponse.ok("Your access requests",requests.mine());}
    @GetMapping("/documents/{id}/download") @PreAuthorize("hasRole('USER')")
    public ResponseEntity<InputStreamResource> download(@PathVariable String id) throws IOException {
        var user=current.require(); StoredDocument document=documents.requireActive(id);
        if(!requests.isApproved(user.getId(),id)) throw ApiException.forbidden("Document download denied: access has not been approved");
        var resource=documents.loadFile(document);
        HttpHeaders headers=new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(document.getContentType()));
        headers.setContentLength(document.getSize());
        headers.setContentDisposition(ContentDisposition.attachment().filename(document.getOriginalFileName(),StandardCharsets.UTF_8).build());
        headers.set("X-Content-Type-Options","nosniff");
        return ResponseEntity.ok().headers(headers).body(new InputStreamResource(resource.getInputStream()));
    }
}
