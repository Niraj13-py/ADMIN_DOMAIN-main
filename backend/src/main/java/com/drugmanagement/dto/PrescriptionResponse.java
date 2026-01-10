package com.drugmanagement.dto;

import com.drugmanagement.enums.PrescriptionStatus;
import java.time.LocalDate;

public class PrescriptionResponse {
    private Long id;
    private String orderId;
    private String customer;
    private String medication;
    private Integer quantity;
    private String doctor;
    private LocalDate uploadDate;
    private PrescriptionStatus status;
    private AutoValidationResponse autoValidation;
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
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
    
    public PrescriptionStatus getStatus() {
        return status;
    }
    
    public void setStatus(PrescriptionStatus status) {
        this.status = status;
    }
    
    public AutoValidationResponse getAutoValidation() {
        return autoValidation;
    }
    
    public void setAutoValidation(AutoValidationResponse autoValidation) {
        this.autoValidation = autoValidation;
    }
}
