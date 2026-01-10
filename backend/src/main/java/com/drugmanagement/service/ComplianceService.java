package com.drugmanagement.service;

import com.drugmanagement.dto.AutoValidationResponse;
import com.drugmanagement.dto.RegulatoryDocumentRequest;
import com.drugmanagement.dto.RegulatoryDocumentResponse;
import com.drugmanagement.entity.RegulatoryDocument;
import com.drugmanagement.enums.DocumentStatus;
import com.drugmanagement.repository.RegulatoryDocumentRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class ComplianceService {
    
    @Inject
    RegulatoryDocumentRepository documentRepository;
    
    /**
     * Get all regulatory documents
     */
    public List<RegulatoryDocumentResponse> getAllDocuments() {
        return documentRepository.listAll().stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }
    
    /**
     * Get document by ID
     */
    public RegulatoryDocumentResponse getDocumentById(Long id) {
        RegulatoryDocument document = documentRepository.findById(id);
        if (document == null) {
            throw new NotFoundException("Document not found with id: " + id);
        }
        return mapToResponse(document);
    }
    
    /**
     * Create a new regulatory document
     */
    @Transactional
    public RegulatoryDocumentResponse createDocument(RegulatoryDocumentRequest request) {
        RegulatoryDocument document = new RegulatoryDocument();
        document.setCompany(request.getCompany());
        document.setDocType(request.getDocType());
        document.setUploadDate(request.getUploadDate());
        document.setExpiryDate(request.getExpiryDate());
        document.setFileType(request.getFileType() != null ? request.getFileType() : "PDF");
        document.setFilePath(request.getFilePath());
        document.setFileName(request.getFileName());
        document.setStatus(DocumentStatus.PENDING_REVIEW);
        document.setAiScore(request.getAiScore());
        document.setAiIssues(request.getAiIssues());
        
        documentRepository.persist(document);
        return mapToResponse(document);
    }
    
    /**
     * Verify a document
     */
    @Transactional
    public RegulatoryDocumentResponse verifyDocument(Long id, String verifiedBy) {
        RegulatoryDocument document = documentRepository.findById(id);
        if (document == null) {
            throw new NotFoundException("Document not found with id: " + id);
        }
        
        document.setStatus(DocumentStatus.VERIFIED);
        document.setVerifiedBy(verifiedBy);
        document.setVerifiedAt(LocalDateTime.now());
        
        documentRepository.persist(document);
        return mapToResponse(document);
    }
    
    /**
     * Reject a document
     */
    @Transactional
    public RegulatoryDocumentResponse rejectDocument(Long id, String reason, String rejectedBy) {
        RegulatoryDocument document = documentRepository.findById(id);
        if (document == null) {
            throw new NotFoundException("Document not found with id: " + id);
        }
        
        document.setStatus(DocumentStatus.REJECTED);
        document.setRejectionReason(reason);
        document.setVerifiedBy(rejectedBy);
        document.setVerifiedAt(LocalDateTime.now());
        
        documentRepository.persist(document);
        return mapToResponse(document);
    }
    
    /**
     * Auto-verify documents based on AI score threshold
     */
    @Transactional
    public int autoVerifyDocuments(int threshold) {
        List<RegulatoryDocument> pendingDocs = documentRepository.findByStatus(DocumentStatus.PENDING_REVIEW);
        int count = 0;
        
        for (RegulatoryDocument doc : pendingDocs) {
            if (doc.getAiScore() != null && doc.getAiScore() >= threshold) {
                doc.setStatus(DocumentStatus.AUTO_VERIFIED);
                doc.setVerifiedAt(LocalDateTime.now());
                doc.setVerifiedBy("AI-Automation");
                documentRepository.persist(doc);
                count++;
            }
        }
        
        return count;
    }
    
    /**
     * Check for expiring documents and update status
     */
    @Transactional
    public int checkExpiringDocuments(int alertDays) {
        LocalDate today = LocalDate.now();
        LocalDate threshold = today.plusDays(alertDays);
        
        List<RegulatoryDocument> documents = documentRepository.listAll();
        int count = 0;
        
        for (RegulatoryDocument doc : documents) {
            if (doc.getExpiryDate() != null && 
                !doc.getStatus().equals(DocumentStatus.REJECTED) &&
                !doc.getStatus().equals(DocumentStatus.EXPIRING_SOON)) {
                
                LocalDate expiry = doc.getExpiryDate();
                if (expiry.isAfter(today) && expiry.isBefore(threshold) || expiry.isEqual(threshold)) {
                    doc.setStatus(DocumentStatus.EXPIRING_SOON);
                    documentRepository.persist(doc);
                    count++;
                }
            }
        }
        
        return count;
    }
    
    /**
     * Get document summary statistics
     */
    public DocumentSummaryResponse getSummary() {
        DocumentSummaryResponse summary = new DocumentSummaryResponse();
        summary.setPendingCount(documentRepository.countByStatus(DocumentStatus.PENDING_REVIEW));
        summary.setVerifiedCount(
            documentRepository.countByStatus(DocumentStatus.VERIFIED) +
            documentRepository.countByStatus(DocumentStatus.AUTO_VERIFIED)
        );
        summary.setExpiringCount(documentRepository.countByStatus(DocumentStatus.EXPIRING_SOON));
        summary.setTotalCount(documentRepository.count());
        return summary;
    }
    
    /**
     * Map entity to response DTO
     */
    private RegulatoryDocumentResponse mapToResponse(RegulatoryDocument document) {
        RegulatoryDocumentResponse response = new RegulatoryDocumentResponse();
        response.setId(document.getId());
        response.setCompany(document.getCompany());
        response.setDocType(document.getDocType());
        response.setUploadDate(document.getUploadDate());
        response.setExpiryDate(document.getExpiryDate());
        response.setStatus(document.getStatus());
        response.setFileType(document.getFileType());
        
        // Map AI validation
        AutoValidationResponse autoValidation = new AutoValidationResponse();
        autoValidation.setScore(document.getAiScore());
        
        // Parse AI issues from string (assuming comma-separated or JSON)
        List<String> issues = new ArrayList<>();
        if (document.getAiIssues() != null && !document.getAiIssues().trim().isEmpty()) {
            // Simple parsing - if it contains commas, split; otherwise treat as single issue
            if (document.getAiIssues().contains(",")) {
                issues = Arrays.asList(document.getAiIssues().split(","));
            } else {
                issues.add(document.getAiIssues());
            }
        }
        autoValidation.setIssues(issues);
        response.setAutoValidation(autoValidation);
        
        return response;
    }
    
    // Inner class for summary response
    public static class DocumentSummaryResponse {
        private long pendingCount;
        private long verifiedCount;
        private long expiringCount;
        private long totalCount;
        
        public long getPendingCount() {
            return pendingCount;
        }
        
        public void setPendingCount(long pendingCount) {
            this.pendingCount = pendingCount;
        }
        
        public long getVerifiedCount() {
            return verifiedCount;
        }
        
        public void setVerifiedCount(long verifiedCount) {
            this.verifiedCount = verifiedCount;
        }
        
        public long getExpiringCount() {
            return expiringCount;
        }
        
        public void setExpiringCount(long expiringCount) {
            this.expiringCount = expiringCount;
        }
        
        public long getTotalCount() {
            return totalCount;
        }
        
        public void setTotalCount(long totalCount) {
            this.totalCount = totalCount;
        }
    }
}
