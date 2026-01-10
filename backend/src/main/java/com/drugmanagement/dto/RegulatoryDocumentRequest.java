package com.drugmanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public class RegulatoryDocumentRequest {
    
    @NotBlank(message = "Company name is required")
    @Size(max = 255, message = "Company name must not exceed 255 characters")
    private String company;
    
    @NotBlank(message = "Document type is required")
    @Size(max = 100, message = "Document type must not exceed 100 characters")
    private String docType;
    
    @NotNull(message = "Upload date is required")
    private LocalDate uploadDate;
    
    private LocalDate expiryDate;
    
    @Size(max = 50, message = "File type must not exceed 50 characters")
    private String fileType = "PDF";
    
    @Size(max = 500, message = "File path must not exceed 500 characters")
    private String filePath;
    
    @Size(max = 255, message = "File name must not exceed 255 characters")
    private String fileName;
    
    private Integer aiScore;
    
    @Size(max = 1000, message = "AI issues must not exceed 1000 characters")
    private String aiIssues;
    
    // Getters and Setters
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
    
    public String getFileType() {
        return fileType;
    }
    
    public void setFileType(String fileType) {
        this.fileType = fileType;
    }
    
    public String getFilePath() {
        return filePath;
    }
    
    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }
    
    public String getFileName() {
        return fileName;
    }
    
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
    
    public Integer getAiScore() {
        return aiScore;
    }
    
    public void setAiScore(Integer aiScore) {
        this.aiScore = aiScore;
    }
    
    public String getAiIssues() {
        return aiIssues;
    }
    
    public void setAiIssues(String aiIssues) {
        this.aiIssues = aiIssues;
    }
}
