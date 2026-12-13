package com.time.documentaccess.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.time.documentaccess.dto.AccessRequestDtos;
import com.time.documentaccess.dto.ApiResponse;
import com.time.documentaccess.dto.DocumentDtos;
import com.time.documentaccess.service.AccessRequestService;
import com.time.documentaccess.service.DocumentService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final DocumentService documents; private final AccessRequestService requests;
    public AdminController(DocumentService documents,AccessRequestService requests){this.documents=documents;this.requests=requests;}
    @PostMapping(value="/documents",consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<DocumentDtos.DocumentView>> upload(@RequestParam String title,
            @RequestParam(required=false) String description,@RequestParam(required=false) String category,
            @RequestPart("file") MultipartFile file){
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Document uploaded",documents.upload(title,description,category,file)));
    }
    @GetMapping("/documents") public ApiResponse<List<DocumentDtos.DocumentView>> allDocuments(){return ApiResponse.ok("All documents",documents.listAll());}
    @PatchMapping("/documents/{id}") public ApiResponse<DocumentDtos.DocumentView> update(@PathVariable String id,@Valid @RequestBody DocumentDtos.UpdateDocumentRequest body){
        return ApiResponse.ok("Document updated",documents.update(id,body));
    }
    @DeleteMapping("/documents/{id}") public ApiResponse<Void> deactivate(@PathVariable String id){documents.deactivate(id);return ApiResponse.ok("Document deactivated",null);}
    @GetMapping("/access-requests") public ApiResponse<List<AccessRequestDtos.AccessRequestView>> accessRequests(@RequestParam(defaultValue="PENDING") String status){
        if(!"PENDING".equalsIgnoreCase(status)) throw com.time.documentaccess.exception.ApiException.badRequest("This endpoint currently lists PENDING requests only");
        return ApiResponse.ok("Pending access requests",requests.pending());
    }
    @PatchMapping("/access-requests/{id}/decision") public ApiResponse<AccessRequestDtos.AccessRequestView> decide(@PathVariable String id,@Valid @RequestBody AccessRequestDtos.DecisionRequest body){
        return ApiResponse.ok("Access request reviewed",requests.decide(id,body));
    }
}
