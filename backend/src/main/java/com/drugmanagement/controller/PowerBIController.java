package com.drugmanagement.controller;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import com.drugmanagement.service.PowerBIService;
import jakarta.inject.Inject;

/**
 * Power BI Controller
 * Handles Power BI token generation and embedding configuration
 * 
 * Note: This is a skeleton implementation. For production use, you'll need to:
 * 1. Integrate with Azure AD for authentication
 * 2. Use Microsoft Power BI REST API to generate embed tokens
 * 3. Configure service principal or user authentication
 * 
 * See: https://docs.microsoft.com/en-us/power-bi/developer/embedded/embed-service-principal
 */
@Path("/api/powerbi")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PowerBIController {
    
    @Inject
    PowerBIService powerBIService;
    
    /**
     * Get Power BI embed token for a report
     * GET /api/powerbi/token?reportId={reportId}&workspaceId={workspaceId}
     */
    @GET
    @Path("/token")
    public Response getEmbedToken(
            @QueryParam("reportId") String reportId,
            @QueryParam("workspaceId") String workspaceId) {
        
        try {
            // Validate parameters
            if (reportId == null || reportId.isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("reportId parameter is required"))
                    .build();
            }
            
            if (workspaceId == null || workspaceId.isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new ErrorResponse("workspaceId parameter is required"))
                    .build();
            }
            
            // Get embed token from service
            String embedToken = powerBIService.getEmbedToken(reportId, workspaceId);
            
            if (embedToken == null || embedToken.isEmpty()) {
                return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(new ErrorResponse("Failed to generate embed token. Please check Power BI configuration."))
                    .build();
            }
            
            TokenResponse response = new TokenResponse();
            response.setAccessToken(embedToken);
            response.setTokenType("Bearer");
            response.setExpiresIn(3600); // 1 hour default
            
            return Response.ok(response).build();
            
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(new ErrorResponse("Error generating Power BI token: " + e.getMessage()))
                .build();
        }
    }
    
    /**
     * Get Power BI workspace and report configuration
     * GET /api/powerbi/config
     */
    @GET
    @Path("/config")
    public Response getConfig() {
        try {
            PowerBIService.PowerBIConfigResponse serviceConfig = powerBIService.getConfig();
            PowerBIConfigResponse config = new PowerBIConfigResponse();
            config.setWorkspaceId(serviceConfig.getWorkspaceId());
            config.setClientId(serviceConfig.getClientId());
            config.setTenantId(serviceConfig.getTenantId());
            return Response.ok(config).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(new ErrorResponse("Error retrieving Power BI configuration: " + e.getMessage()))
                .build();
        }
    }
    
    // Response classes
    private static class TokenResponse {
        private String accessToken;
        private String tokenType;
        private Integer expiresIn;
        
        public String getAccessToken() {
            return accessToken;
        }
        
        public void setAccessToken(String accessToken) {
            this.accessToken = accessToken;
        }
        
        public String getTokenType() {
            return tokenType;
        }
        
        public void setTokenType(String tokenType) {
            this.tokenType = tokenType;
        }
        
        public Integer getExpiresIn() {
            return expiresIn;
        }
        
        public void setExpiresIn(Integer expiresIn) {
            this.expiresIn = expiresIn;
        }
    }
    
    private static class PowerBIConfigResponse {
        private String workspaceId;
        private String clientId;
        private String tenantId;
        
        public String getWorkspaceId() {
            return workspaceId;
        }
        
        public void setWorkspaceId(String workspaceId) {
            this.workspaceId = workspaceId;
        }
        
        public String getClientId() {
            return clientId;
        }
        
        public void setClientId(String clientId) {
            this.clientId = clientId;
        }
        
        public String getTenantId() {
            return tenantId;
        }
        
        public void setTenantId(String tenantId) {
            this.tenantId = tenantId;
        }
    }
    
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
}
