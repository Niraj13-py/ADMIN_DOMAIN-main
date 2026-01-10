package com.drugmanagement.controller;

import com.drugmanagement.dto.PrescriptionRequest;
import com.drugmanagement.dto.PrescriptionResponse;
import com.drugmanagement.dto.RejectionRequest;
import com.drugmanagement.service.PrescriptionService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/api/compliance/prescriptions")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PrescriptionController {
    
    @Inject
    PrescriptionService prescriptionService;
    
    /**
     * Get all prescriptions
     * GET /api/compliance/prescriptions
     */
    @GET
    public Response getAllPrescriptions() {
        try {
            List<PrescriptionResponse> prescriptions = prescriptionService.getAllPrescriptions();
            return Response.ok(prescriptions).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(new ErrorResponse("Error fetching prescriptions: " + e.getMessage()))
                .build();
        }
    }
    
    /**
     * Get prescription by ID
     * GET /api/compliance/prescriptions/{id}
     */
    @GET
    @Path("/{id}")
    public Response getPrescriptionById(@PathParam("id") Long id) {
        try {
            PrescriptionResponse prescription = prescriptionService.getPrescriptionById(id);
            return Response.ok(prescription).build();
        } catch (jakarta.ws.rs.NotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                .entity(new ErrorResponse(e.getMessage()))
                .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(new ErrorResponse("Error fetching prescription: " + e.getMessage()))
                .build();
        }
    }
    
    /**
     * Get prescription by Order ID
     * GET /api/compliance/prescriptions/order/{orderId}
     */
    @GET
    @Path("/order/{orderId}")
    public Response getPrescriptionByOrderId(@PathParam("orderId") String orderId) {
        try {
            PrescriptionResponse prescription = prescriptionService.getPrescriptionByOrderId(orderId);
            return Response.ok(prescription).build();
        } catch (jakarta.ws.rs.NotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                .entity(new ErrorResponse(e.getMessage()))
                .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(new ErrorResponse("Error fetching prescription: " + e.getMessage()))
                .build();
        }
    }
    
    /**
     * Create a new prescription
     * POST /api/compliance/prescriptions
     */
    @POST
    public Response createPrescription(@Valid PrescriptionRequest request) {
        try {
            PrescriptionResponse prescription = prescriptionService.createPrescription(request);
            return Response.status(Response.Status.CREATED).entity(prescription).build();
        } catch (jakarta.ws.rs.BadRequestException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity(new ErrorResponse(e.getMessage()))
                .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(new ErrorResponse("Error creating prescription: " + e.getMessage()))
                .build();
        }
    }
    
    /**
     * Approve a prescription
     * POST /api/compliance/prescriptions/{id}/approve
     */
    @POST
    @Path("/{id}/approve")
    public Response approvePrescription(@PathParam("id") Long id, @QueryParam("approvedBy") @DefaultValue("admin") String approvedBy) {
        try {
            PrescriptionResponse prescription = prescriptionService.approvePrescription(id, approvedBy);
            return Response.ok(prescription).build();
        } catch (jakarta.ws.rs.NotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                .entity(new ErrorResponse(e.getMessage()))
                .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(new ErrorResponse("Error approving prescription: " + e.getMessage()))
                .build();
        }
    }
    
    /**
     * Reject a prescription
     * POST /api/compliance/prescriptions/{id}/reject
     */
    @POST
    @Path("/{id}/reject")
    public Response rejectPrescription(@PathParam("id") Long id, @Valid RejectionRequest request, @QueryParam("rejectedBy") @DefaultValue("admin") String rejectedBy) {
        try {
            PrescriptionResponse prescription = prescriptionService.rejectPrescription(id, request.getReason(), rejectedBy);
            return Response.ok(prescription).build();
        } catch (jakarta.ws.rs.NotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                .entity(new ErrorResponse(e.getMessage()))
                .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(new ErrorResponse("Error rejecting prescription: " + e.getMessage()))
                .build();
        }
    }
    
    /**
     * Auto-approve prescriptions based on AI score threshold
     * POST /api/compliance/prescriptions/auto-approve?threshold=90
     */
    @POST
    @Path("/auto-approve")
    public Response autoApprovePrescriptions(@QueryParam("threshold") @DefaultValue("90") int threshold) {
        try {
            int count = prescriptionService.autoApprovePrescriptions(threshold);
            return Response.ok(new AutoApproveResponse(count, "Auto-approved " + count + " prescription(s) based on AI validation")).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(new ErrorResponse("Error auto-approving prescriptions: " + e.getMessage()))
                .build();
        }
    }
    
    /**
     * Get prescription summary statistics
     * GET /api/compliance/prescriptions/summary
     */
    @GET
    @Path("/summary")
    public Response getSummary() {
        try {
            PrescriptionService.PrescriptionSummaryResponse summary = prescriptionService.getSummary();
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
    
    private static class AutoApproveResponse {
        private int count;
        private String message;
        
        public AutoApproveResponse(int count, String message) {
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
}
