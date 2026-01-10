package com.drugmanagement.repository;

import com.drugmanagement.entity.RegulatoryDocument;
import com.drugmanagement.enums.DocumentStatus;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.LocalDate;
import java.util.List;

@ApplicationScoped
public class RegulatoryDocumentRepository implements PanacheRepository<RegulatoryDocument> {
    
    public List<RegulatoryDocument> findByStatus(DocumentStatus status) {
        return find("status", status).list();
    }
    
    public List<RegulatoryDocument> findByCompany(String company) {
        return find("company", company).list();
    }
    
    public List<RegulatoryDocument> findByExpiringWithinDays(int days) {
        LocalDate threshold = LocalDate.now().plusDays(days);
        LocalDate today = LocalDate.now();
        return find("expiryDate BETWEEN ?1 AND ?2 AND status != ?3", 
                   today, threshold, DocumentStatus.REJECTED).list();
    }
    
    public long countByStatus(DocumentStatus status) {
        return count("status", status);
    }
}
