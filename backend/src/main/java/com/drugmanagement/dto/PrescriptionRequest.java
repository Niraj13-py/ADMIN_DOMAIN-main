package com.drugmanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public class PrescriptionRequest {
    
    @NotBlank(message = "Order ID is required")
    @Size(max = 50, message = "Order ID must not exceed 50 characters")
    private String orderId;
    
    @NotBlank(message = "Customer name is required")
    @Size(max = 255, message = "Customer name must not exceed 255 characters")
    private String customer;
    
    @NotBlank(message = "Medication is required")
    @Size(max = 255, message = "Medication must not exceed 255 characters")
    private String medication;
    
    @NotNull(message = "Quantity is required")
    private Integer quantity;
    
    @NotBlank(message = "Doctor name is required")
    @Size(max = 255, message = "Doctor name must not exceed 255 characters")
    private String doctor;
    
    @NotNull(message = "Upload date is required")
    private LocalDate uploadDate;
    
    @Size(max = 500, message = "File path must not exceed 500 characters")
    private String filePath;
    
    @Size(max = 255, message = "File name must not exceed 255 characters")
    private String fileName;
    
    private Integer aiScore;
    
    @Size(max = 1000, message = "AI issues must not exceed 1000 characters")
    private String aiIssues;
    
    // Getters and Setters
    public String getOrderId() {
        return orderId;
    }
    
    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }
    
    public String getCustomer() {
        return customer;
    }
    
    public void setCustomer(String customer) {
        this.customer = customer;
    }
    
    public String getMedication() {
        return medication;
    }
    
    public void setMedication(String medication) {
        this.medication = medication;
    }
    
    public Integer getQuantity() {
        return quantity;
    }
    
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
    
    public String getDoctor() {
        return doctor;
    }
    
    public void setDoctor(String doctor) {
        this.doctor = doctor;
    }
    
    public LocalDate getUploadDate() {
        return uploadDate;
    }
    
    public void setUploadDate(LocalDate uploadDate) {
        this.uploadDate = uploadDate;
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
