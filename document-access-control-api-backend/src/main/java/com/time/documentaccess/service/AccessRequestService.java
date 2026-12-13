package com.time.documentaccess.service;

import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import com.time.documentaccess.dto.AccessRequestDtos;
import com.time.documentaccess.exception.ApiException;
import com.time.documentaccess.model.AccessRequest;
import com.time.documentaccess.model.AccessStatus;
import com.time.documentaccess.repository.AccessRequestRepository;

@Service
public class AccessRequestService {
    private final AccessRequestRepository requests; private final DocumentService documents; private final CurrentUserService current;
    public AccessRequestService(AccessRequestRepository requests,DocumentService documents,CurrentUserService current){this.requests=requests;this.documents=documents;this.current=current;}
    public AccessRequestDtos.AccessRequestView create(String documentId,AccessRequestDtos.CreateRequest body){
        var user=current.require(); var document=documents.requireActive(documentId);
        var existing=requests.findFirstByUserIdAndDocumentIdAndStatusIn(user.getId(),documentId,List.of(AccessStatus.PENDING,AccessStatus.APPROVED));
        if(existing.isPresent()) throw ApiException.conflict("You already have a pending or approved request for this document");
        AccessRequest r=new AccessRequest(); r.setDocumentId(document.getId()); r.setDocumentTitle(document.getTitle());
        r.setUserId(user.getId()); r.setUserName(user.getName()); r.setUserEmail(user.getEmail()); r.setReason(body.reason().trim());
        return view(requests.save(r));
    }
    public List<AccessRequestDtos.AccessRequestView> mine(){return requests.findByUserIdOrderByRequestedAtDesc(current.require().getId()).stream().map(AccessRequestService::view).toList();}
    public List<AccessRequestDtos.AccessRequestView> pending(){return requests.findByStatusOrderByRequestedAtAsc(AccessStatus.PENDING).stream().map(AccessRequestService::view).toList();}
    public AccessRequestDtos.AccessRequestView decide(String id,AccessRequestDtos.DecisionRequest body){
        if(body.status()==null || (body.status()!=AccessStatus.APPROVED && body.status()!=AccessStatus.REJECTED))
            throw ApiException.badRequest("Decision status must be APPROVED or REJECTED");
        AccessRequest r=requests.findById(id).orElseThrow(()->ApiException.notFound("Access request not found"));
        if(r.getStatus()!=AccessStatus.PENDING) throw ApiException.conflict("Only pending requests can be reviewed");
        if(body.status()==AccessStatus.APPROVED) documents.requireActive(r.getDocumentId());
        var admin=current.require(); r.setStatus(body.status()); r.setReviewedBy(admin.getId()); r.setReviewedByName(admin.getName());
        r.setReviewComment(body.reviewComment()); r.setReviewedAt(Instant.now()); return view(requests.save(r));
    }
    public boolean isApproved(String userId,String documentId){return requests.findFirstByUserIdAndDocumentIdAndStatus(userId,documentId,AccessStatus.APPROVED).isPresent();}
    public static AccessRequestDtos.AccessRequestView view(AccessRequest r){return new AccessRequestDtos.AccessRequestView(r.getId(),r.getDocumentId(),r.getDocumentTitle(),r.getUserId(),r.getUserName(),r.getUserEmail(),r.getReason(),r.getStatus(),r.getReviewedByName(),r.getReviewComment(),r.getRequestedAt(),r.getReviewedAt());}
}
