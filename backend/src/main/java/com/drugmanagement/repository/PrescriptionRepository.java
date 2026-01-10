package com.drugmanagement.repository;

import com.drugmanagement.entity.Prescription;
import com.drugmanagement.enums.PrescriptionStatus;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class PrescriptionRepository implements PanacheRepository<Prescription> {
    
    public List<Prescription> findByStatus(PrescriptionStatus status) {
        return find("status", status).list();
    }
    
    public Optional<Prescription> findByOrderId(String orderId) {
        return find("orderId", orderId).firstResultOptional();
    }
    
    public List<Prescription> findByCustomer(String customer) {
        return find("customer", customer).list();
    }
    
    public List<Prescription> findByDoctor(String doctor) {
        return find("doctor", doctor).list();
    }
    
    public long countByStatus(PrescriptionStatus status) {
        return count("status", status);
    }
}
