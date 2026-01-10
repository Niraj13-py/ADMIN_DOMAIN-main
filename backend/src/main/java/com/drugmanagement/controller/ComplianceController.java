package com.drugmanagement.controller;

import com.drugmanagement.dto.RegulatoryDocumentRequest;
import com.drugmanagement.dto.RegulatoryDocumentResponse;
import com.drugmanagement.dto.RejectionRequest;
import com.drugmanagement.service.ComplianceService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/api/compliance/documents")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ComplianceController {
    
    @Inject
    ComplianceService complianceService;
    
    /**
     * Get all regulatory documents
     * GET /api/compliance/documents
     */
    @GET
    public Response getAllDocuments() {
        try {
            List<RegulatoryDocumentResponse> documents = complianceService.getAllDocuments();
            return Response.ok(documents).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(new ErrorResponse("Error fetching documents: " + e.getMessage()))
                .build();
        }
    }
    
    /**
     * Get document by ID
     * GET /api/compliance/documents/{id}
     */
    @GET
    @Path("/{id}")
    public Response getDocumentById(@PathParam("id") Long id) {
        try {
            RegulatoryDocumentResponse document = complianceService.getDocumentById(id);
            return Response.ok(document).build();
        } catch (jakarta.ws.rs.NotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                .entity(new ErrorResponse(e.getMessage()))
                .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(new ErrorResponse("Error fetching document: " + e.getMessage()))
                .build();
        }
    }
    
    /**
     * Create a new regulatory document
     * POST /api/compliance/documents
     */
    @POST
    public Response createDocument(@Valid RegulatoryDocumentRequest request) {
        try {
            RegulatoryDocumentResponse document = complianceService.createDocument(request);
            return Response.status(Response.Status.CREATED).entity(document).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(new ErrorResponse("Error creating document: " + e.getMessage()))
                .build();
        }
    }
    
    /**
     * Verify a document
     * POST /api/compliance/documents/{id}/verify
     */
    @POST
    @Path("/{id}/verify")
    public Response verifyDocument(@PathParam("id") Long id, @QueryParam("verifiedBy") @DefaultValue("admin") String verifiedBy) {
        try {
            RegulatoryDocumentResponse document = complianceService.verifyDocument(id, verifiedBy);
            return Response.ok(document).build();
        } catch (jakarta.ws.rs.NotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                .entity(new ErrorResponse(e.getMessage()))
                .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(new ErrorResponse("Error verifying document: " + e.getMessage()))
                .build();
        }
    }
    
    /**
     * Reject a document
     * POST /api/compliance/documents/{id}/reject
     */
    @POST
    @Path("/{id}/reject")
    public Response rejectDocument(@PathParam("id") Long id, @Valid RejectionRequest request, @QueryParam("rejectedBy") @DefaultValue("admin") String rejectedBy) {
        try {
            RegulatoryDocumentResponse document = complianceService.rejectDocument(id, request.getReason(), rejectedBy);
            return Response.ok(document).build();
        } catch (jakarta.ws.rs.NotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                .entity(new ErrorResponse(e.getMessage()))
                .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(new ErrorResponse("Error rejecting document: " + e.getMessage()))
                .build();
        }
    }
    
    /**
     * Auto-verify documents based on AI score threshold
     * POST /api/compliance/documents/auto-verify?threshold=85
     */
    @POST
    @Path("/auto-verify")
    public Response autoVerifyDocuments(@QueryParam("threshold") @DefaultValue("85") int threshold) {
        try {
            int count = complianceService.autoVerifyDocuments(threshold);
            return Response.ok(new AutoVerifyResponse(count, "Auto-verified " + count + " document(s)")).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(new ErrorResponse("Error auto-verifying documents: " + e.getMessage()))
                .build();
        }
    }
    
    /**
     * Check for expiring documents
     * POST /api/compliance/documents/check-expiry?alertDays=30
     */
    @POST
    @Path("/check-expiry")
    public Response checkExpiringDocuments(@QueryParam("alertDays") @DefaultValue("30") int alertDays) {
        try {
            int count = complianceService.checkExpiringDocuments(alertDays);
            return Response.ok(new ExpiryCheckResponse(count, alertDays, "Expiry check complete. " + count + " document(s) flagged as expiring within " + alertDays + " days.")).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(new ErrorResponse("Error checking expiring documents: " + e.getMessage()))
                .build();
        }
    }
    
    /**
     * Get document summary statistics
     * GET /api/compliance/documents/summary
     */
    @GET
    @Path("/summary")
    public Response getSummary() {
        try {
            ComplianceService.DocumentSummaryResponse summary = complianceService.getSummary();
            return Response.ok(summary).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(new ErrorResponse("Error fetching summary: " + e.getMessage()))
                .build();
        }
    }
    
    // Response classes
    private static class ErrorResponse {
        private String message;
        
        public ErrorResponse(String message) {
            this.message = message;
        }
        
        public String getMessage() {
            return message;
        }
        
        public void setMessage(String message) {
            this.message = message;
        }
    }
    
    private static class AutoVerifyResponse {
        private int count;
        private String message;
        
        public AutoVerifyResponse(int count, String message) {
            this.count = count;
            this.message = message;
        }
        
        public int getCount() {
            return count;
        }
        
        public void setCount(int count) {
            this.count = count;
        }
        
        public String getMessage() {
            return message;
        }
        
        public void setMessage(String message) {
            this.message = message;
        }
    }
    
    private static class ExpiryCheckResponse {
        private int count;
        private int alertDays;
        private String message;
        
        public ExpiryCheckResponse(int count, int alertDays, String message) {
            this.count = count;
            this.alertDays = alertDays;
            this.message = message;
        }
        
        public int getCount() {
            return count;
        }
        
        public void setCount(int count) {
            this.count = count;
        }
        
        public int getAlertDays() {
            return alertDays;
        }
        
        public void setAlertDays(int alertDays) {
            this.alertDays = alertDays;
        }
        
        public String getMessage() {
            return message;
        }
        
        public void setMessage(String message) {
            this.message = message;
        }
    }
}
