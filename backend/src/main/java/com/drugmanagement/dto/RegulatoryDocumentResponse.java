package com.drugmanagement.dto;

import com.drugmanagement.enums.DocumentStatus;
import java.time.LocalDate;

public class RegulatoryDocumentResponse {
    private Long id;
    private String company;
    private String docType;
    private LocalDate uploadDate;
    private LocalDate expiryDate;
    private DocumentStatus status;
    private String fileType;
    private AutoValidationResponse autoValidation;
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getCompany() {
        return company;
    }
    
    public void setCompany(String company) {
        this.company = company;
    }
    
    public String getDocType() {
        return docType;
    }
    
    public void setDocType(String docType) {
        this.docType = docType;
    }
    
    public LocalDate getUploadDate() {
        return uploadDate;
    }
    
    public void setUploadDate(LocalDate uploadDate) {
        this.uploadDate = uploadDate;
    }
    
    public LocalDate getExpiryDate() {
        return expiryDate;
    }
    
    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }
    
    public DocumentStatus getStatus() {
        return status;
    }
    
    public void setStatus(DocumentStatus status) {
        this.status = status;
    }
    
    public String getFileType() {
        return fileType;
    }
    
    public void setFileType(String fileType) {
        this.fileType = fileType;
    }
    
    public AutoValidationResponse getAutoValidation() {
        return autoValidation;
    }
    
    public void setAutoValidation(AutoValidationResponse autoValidation) {
        this.autoValidation = autoValidation;
    }
}
