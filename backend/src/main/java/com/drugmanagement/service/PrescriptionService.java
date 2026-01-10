package com.drugmanagement.service;

import com.drugmanagement.dto.AutoValidationResponse;
import com.drugmanagement.dto.PrescriptionRequest;
import com.drugmanagement.dto.PrescriptionResponse;
import com.drugmanagement.entity.Prescription;
import com.drugmanagement.enums.PrescriptionStatus;
import com.drugmanagement.repository.PrescriptionRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class PrescriptionService {
    
    @Inject
    PrescriptionRepository prescriptionRepository;
    
    /**
     * Get all prescriptions
     */
    public List<PrescriptionResponse> getAllPrescriptions() {
        return prescriptionRepository.listAll().stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }
    
    /**
     * Get prescription by ID
     */
    public PrescriptionResponse getPrescriptionById(Long id) {
        Prescription prescription = prescriptionRepository.findById(id);
        if (prescription == null) {
            throw new NotFoundException("Prescription not found with id: " + id);
        }
        return mapToResponse(prescription);
    }
    
    /**
     * Get prescription by Order ID
     */
    public PrescriptionResponse getPrescriptionByOrderId(String orderId) {
        Prescription prescription = prescriptionRepository.findByOrderId(orderId)
            .orElseThrow(() -> new NotFoundException("Prescription not found with orderId: " + orderId));
        return mapToResponse(prescription);
    }
    
    /**
     * Create a new prescription
     */
    @Transactional
    public PrescriptionResponse createPrescription(PrescriptionRequest request) {
        // Check if order ID already exists
        if (prescriptionRepository.findByOrderId(request.getOrderId()).isPresent()) {
            throw new jakarta.ws.rs.BadRequestException("Prescription with orderId " + request.getOrderId() + " already exists");
        }
        
        Prescription prescription = new Prescription();
        prescription.setOrderId(request.getOrderId());
        prescription.setCustomer(request.getCustomer());
        prescription.setMedication(request.getMedication());
        prescription.setQuantity(request.getQuantity());
        prescription.setDoctor(request.getDoctor());
        prescription.setUploadDate(request.getUploadDate());
        prescription.setFilePath(request.getFilePath());
        prescription.setFileName(request.getFileName());
        prescription.setStatus(PrescriptionStatus.PENDING);
        prescription.setAiScore(request.getAiScore());
        prescription.setAiIssues(request.getAiIssues());
        
        prescriptionRepository.persist(prescription);
        return mapToResponse(prescription);
    }
    
    /**
     * Approve a prescription
     */
    @Transactional
    public PrescriptionResponse approvePrescription(Long id, String approvedBy) {
        Prescription prescription = prescriptionRepository.findById(id);
        if (prescription == null) {
            throw new NotFoundException("Prescription not found with id: " + id);
        }
        
        prescription.setStatus(PrescriptionStatus.APPROVED);
        prescription.setApprovedBy(approvedBy);
        prescription.setApprovedAt(LocalDateTime.now());
        
        prescriptionRepository.persist(prescription);
        return mapToResponse(prescription);
    }
    
    /**
     * Reject a prescription
     */
    @Transactional
    public PrescriptionResponse rejectPrescription(Long id, String reason, String rejectedBy) {
        Prescription prescription = prescriptionRepository.findById(id);
        if (prescription == null) {
            throw new NotFoundException("Prescription not found with id: " + id);
        }
        
        prescription.setStatus(PrescriptionStatus.REJECTED);
        prescription.setRejectionReason(reason);
        prescription.setApprovedBy(rejectedBy);
        prescription.setApprovedAt(LocalDateTime.now());
        
        prescriptionRepository.persist(prescription);
        return mapToResponse(prescription);
    }
    
    /**
     * Auto-approve prescriptions based on AI score threshold
     */
    @Transactional
    public int autoApprovePrescriptions(int threshold) {
        List<Prescription> pendingPrescriptions = prescriptionRepository.findByStatus(PrescriptionStatus.PENDING);
        int count = 0;
        
        for (Prescription prescription : pendingPrescriptions) {
            if (prescription.getAiScore() != null && prescription.getAiScore() >= threshold) {
                prescription.setStatus(PrescriptionStatus.AUTO_APPROVED);
                prescription.setApprovedAt(LocalDateTime.now());
                prescription.setApprovedBy("AI-Automation");
                prescriptionRepository.persist(prescription);
                count++;
            }
        }
        
        return count;
    }
    
    /**
     * Get prescription summary statistics
     */
    public PrescriptionSummaryResponse getSummary() {
        PrescriptionSummaryResponse summary = new PrescriptionSummaryResponse();
        summary.setPendingCount(prescriptionRepository.countByStatus(PrescriptionStatus.PENDING));
        summary.setApprovedCount(
            prescriptionRepository.countByStatus(PrescriptionStatus.APPROVED) +
            prescriptionRepository.countByStatus(PrescriptionStatus.AUTO_APPROVED)
        );
        summary.setRejectedCount(prescriptionRepository.countByStatus(PrescriptionStatus.REJECTED));
        summary.setTotalCount(prescriptionRepository.count());
        return summary;
    }
    
    /**
     * Map entity to response DTO
     */
    private PrescriptionResponse mapToResponse(Prescription prescription) {
        PrescriptionResponse response = new PrescriptionResponse();
        response.setId(prescription.getId());
        response.setOrderId(prescription.getOrderId());
        response.setCustomer(prescription.getCustomer());
        response.setMedication(prescription.getMedication());
        response.setQuantity(prescription.getQuantity());
        response.setDoctor(prescription.getDoctor());
        response.setUploadDate(prescription.getUploadDate());
        response.setStatus(prescription.getStatus());
        
        // Map AI validation
        AutoValidationResponse autoValidation = new AutoValidationResponse();
        autoValidation.setScore(prescription.getAiScore());
        
        // Parse AI issues from string
        List<String> issues = new ArrayList<>();
        if (prescription.getAiIssues() != null && !prescription.getAiIssues().trim().isEmpty()) {
            if (prescription.getAiIssues().contains(",")) {
                issues = Arrays.asList(prescription.getAiIssues().split(","));
            } else {
                issues.add(prescription.getAiIssues());
            }
        }
        autoValidation.setIssues(issues);
        response.setAutoValidation(autoValidation);
        
        return response;
    }
    
    // Inner class for summary response
    public static class PrescriptionSummaryResponse {
        private long pendingCount;
        private long approvedCount;
        private long rejectedCount;
        private long totalCount;
        
        public long getPendingCount() {
            return pendingCount;
        }
        
        public void setPendingCount(long pendingCount) {
            this.pendingCount = pendingCount;
        }
        
        public long getApprovedCount() {
            return approvedCount;
        }
        
        public void setApprovedCount(long approvedCount) {
            this.approvedCount = approvedCount;
        }
        
        public long getRejectedCount() {
            return rejectedCount;
        }
        
        public void setRejectedCount(long rejectedCount) {
            this.rejectedCount = rejectedCount;
        }
        
        public long getTotalCount() {
            return totalCount;
        }
        
        public void setTotalCount(long totalCount) {
            this.totalCount = totalCount;
        }
    }
}
