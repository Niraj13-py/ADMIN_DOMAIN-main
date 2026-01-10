# Compliance Backend Integration Guide

This document describes the backend functionality added for the Compliance pages (CheckDocs and ValidatePrescription).

## Overview

Complete backend implementation has been added for:
1. **Regulatory Documents** (CheckDocs - MedBiz) - `/api/compliance/documents`
2. **Prescriptions** (ValidatePrescription - MedBuddy) - `/api/compliance/prescriptions`

## Backend Components Created

### 1. Entities
- `RegulatoryDocument.java` - Stores regulatory document information
- `Prescription.java` - Stores prescription validation data

### 2. Enums
- `DocumentStatus.java` - PENDING_REVIEW, VERIFIED, AUTO_VERIFIED, EXPIRING_SOON, REJECTED
- `PrescriptionStatus.java` - PENDING, APPROVED, AUTO_APPROVED, REJECTED

### 3. Repositories
- `RegulatoryDocumentRepository.java` - Data access layer for documents
- `PrescriptionRepository.java` - Data access layer for prescriptions

### 4. DTOs (Data Transfer Objects)
- Request DTOs: `RegulatoryDocumentRequest.java`, `PrescriptionRequest.java`, `RejectionRequest.java`
- Response DTOs: `RegulatoryDocumentResponse.java`, `PrescriptionResponse.java`, `AutoValidationResponse.java`

### 5. Services
- `ComplianceService.java` - Business logic for regulatory documents
- `PrescriptionService.java` - Business logic for prescriptions

### 6. Controllers (REST APIs)
- `ComplianceController.java` - REST endpoints for regulatory documents
- `PrescriptionController.java` - REST endpoints for prescriptions

### 7. Frontend Services
- `complianceService.ts` - Frontend service for regulatory documents
- `prescriptionService.ts` - Frontend service for prescriptions

## API Endpoints

### Regulatory Documents (`/api/compliance/documents`)

#### GET `/api/compliance/documents`
Get all regulatory documents

**Response:**
```json
[
  {
    "id": 1,
    "company": "MedSupply Inc.",
    "docType": "Business License",
    "uploadDate": "2024-11-15",
    "expiryDate": "2025-11-15",
    "status": "VERIFIED",
    "fileType": "PDF",
    "autoValidation": {
      "score": 96,
      "issues": []
    }
  }
]
```

#### GET `/api/compliance/documents/{id}`
Get document by ID

#### POST `/api/compliance/documents`
Create a new document

**Request:**
```json
{
  "company": "MedSupply Inc.",
  "docType": "Business License",
  "uploadDate": "2024-11-15",
  "expiryDate": "2025-11-15",
  "fileType": "PDF",
  "fileName": "license.pdf",
  "filePath": "/uploads/license.pdf",
  "aiScore": 96,
  "aiIssues": ""
}
```

#### POST `/api/compliance/documents/{id}/verify?verifiedBy=admin`
Verify a document manually

#### POST `/api/compliance/documents/{id}/reject?rejectedBy=admin`
Reject a document

**Request:**
```json
{
  "reason": "Document expired"
}
```

#### POST `/api/compliance/documents/auto-verify?threshold=85`
Auto-verify documents based on AI score threshold

**Response:**
```json
{
  "count": 3,
  "message": "Auto-verified 3 document(s)"
}
```

#### POST `/api/compliance/documents/check-expiry?alertDays=30`
Check for expiring documents

**Response:**
```json
{
  "count": 2,
  "alertDays": 30,
  "message": "Expiry check complete. 2 document(s) flagged as expiring within 30 days."
}
```

#### GET `/api/compliance/documents/summary`
Get document summary statistics

**Response:**
```json
{
  "pendingCount": 5,
  "verifiedCount": 10,
  "expiringCount": 2,
  "totalCount": 17
}
```

### Prescriptions (`/api/compliance/prescriptions`)

#### GET `/api/compliance/prescriptions`
Get all prescriptions

**Response:**
```json
[
  {
    "id": 1,
    "orderId": "ORD-2024-1234",
    "customer": "John Smith",
    "medication": "Amoxicillin 500mg",
    "quantity": 30,
    "doctor": "Dr. Sarah Johnson",
    "uploadDate": "2024-12-10",
    "status": "APPROVED",
    "autoValidation": {
      "score": 95,
      "issues": []
    }
  }
]
```

#### GET `/api/compliance/prescriptions/{id}`
Get prescription by ID

#### GET `/api/compliance/prescriptions/order/{orderId}`
Get prescription by Order ID

#### POST `/api/compliance/prescriptions`
Create a new prescription

**Request:**
```json
{
  "orderId": "ORD-2024-1234",
  "customer": "John Smith",
  "medication": "Amoxicillin 500mg",
  "quantity": 30,
  "doctor": "Dr. Sarah Johnson",
  "uploadDate": "2024-12-10",
  "fileName": "prescription.pdf",
  "filePath": "/uploads/prescription.pdf",
  "aiScore": 95,
  "aiIssues": ""
}
```

#### POST `/api/compliance/prescriptions/{id}/approve?approvedBy=admin`
Approve a prescription

#### POST `/api/compliance/prescriptions/{id}/reject?rejectedBy=admin`
Reject a prescription

**Request:**
```json
{
  "reason": "Prescription expired"
}
```

#### POST `/api/compliance/prescriptions/auto-approve?threshold=90`
Auto-approve prescriptions based on AI score threshold

**Response:**
```json
{
  "count": 2,
  "message": "Auto-approved 2 prescription(s) based on AI validation"
}
```

#### GET `/api/compliance/prescriptions/summary`
Get prescription summary statistics

**Response:**
```json
{
  "pendingCount": 3,
  "approvedCount": 15,
  "rejectedCount": 2,
  "totalCount": 20
}
```

## Database Tables

The backend will automatically create the following tables on first run:

### `regulatory_document`
- `id` (BIGINT, Primary Key, Auto-increment)
- `company` (VARCHAR(255))
- `doc_type` (VARCHAR(100))
- `upload_date` (DATE)
- `expiry_date` (DATE)
- `status` (VARCHAR(50)) - ENUM: PENDING_REVIEW, VERIFIED, AUTO_VERIFIED, EXPIRING_SOON, REJECTED
- `file_type` (VARCHAR(50))
- `file_path` (VARCHAR(500))
- `file_name` (VARCHAR(255))
- `ai_score` (INTEGER)
- `ai_issues` (VARCHAR(1000))
- `rejection_reason` (VARCHAR(1000))
- `verified_by` (VARCHAR(100))
- `verified_at` (TIMESTAMP)

### `prescription`
- `id` (BIGINT, Primary Key, Auto-increment)
- `order_id` (VARCHAR(50), Unique)
- `customer` (VARCHAR(255))
- `medication` (VARCHAR(255))
- `quantity` (INTEGER)
- `doctor` (VARCHAR(255))
- `upload_date` (DATE)
- `status` (VARCHAR(50)) - ENUM: PENDING, APPROVED, AUTO_APPROVED, REJECTED
- `file_path` (VARCHAR(500))
- `file_name` (VARCHAR(255))
- `ai_score` (INTEGER)
- `ai_issues` (VARCHAR(1000))
- `rejection_reason` (VARCHAR(1000))
- `approved_by` (VARCHAR(100))
- `approved_at` (TIMESTAMP)

## Frontend Integration

The frontend services are ready at:
- `frontend/src/sevices/complianceService.ts`
- `frontend/src/sevices/prescriptionService.ts`

### Usage Example

#### CheckDocs Component
```typescript
import { complianceService } from '../sevices/complianceService';

// Load all documents
const documents = await complianceService.getAllDocuments();

// Verify a document
await complianceService.verifyDocument(documentId, 'admin');

// Reject a document
await complianceService.rejectDocument(documentId, 'Document expired', 'admin');

// Auto-verify documents
const result = await complianceService.autoVerifyDocuments(85);

// Check expiring documents
const expiryResult = await complianceService.checkExpiringDocuments(30);

// Get summary
const summary = await complianceService.getSummary();
```

#### ValidatePrescription Component
```typescript
import { prescriptionService } from '../sevices/prescriptionService';

// Load all prescriptions
const prescriptions = await prescriptionService.getAllPrescriptions();

// Approve a prescription
await prescriptionService.approvePrescription(prescriptionId, 'admin');

// Reject a prescription
await prescriptionService.rejectPrescription(prescriptionId, 'Prescription expired', 'admin');

// Auto-approve prescriptions
const result = await prescriptionService.autoApprovePrescriptions(90);

// Get summary
const summary = await prescriptionService.getSummary();
```

## Status Mapping

### Backend Status → Frontend Display

**Regulatory Documents:**
- `PENDING_REVIEW` → "Pending Review"
- `VERIFIED` → "Verified"
- `AUTO_VERIFIED` → "Auto-Verified"
- `EXPIRING_SOON` → "Expiring Soon"
- `REJECTED` → "Rejected"

**Prescriptions:**
- `PENDING` → "Pending"
- `APPROVED` → "Approved"
- `AUTO_APPROVED` → "Auto-Approved"
- `REJECTED` → "Rejected"

The services include helper functions `mapStatusToDisplay()` and `mapDisplayToStatus()` for conversion.

## Next Steps

1. **Update Frontend Components**: Modify `CheckDocs.tsx` and `ValidatePrescription.tsx` to:
   - Replace local state with API calls
   - Use `complianceService` and `prescriptionService`
   - Handle loading states and errors
   - Update UI based on backend responses

2. **File Upload**: Implement file upload functionality (currently file paths are stored but upload not implemented)

3. **AI Integration**: The backend stores AI scores and issues. Integrate with actual AI/OCR services to populate these fields.

4. **Testing**: Test all endpoints using Postman or similar tools before integrating with frontend.

## Testing

### Using Postman/curl

**Create a document:**
```bash
curl -X POST http://localhost:8080/api/compliance/documents \
  -H "Content-Type: application/json" \
  -d '{
    "company": "MedSupply Inc.",
    "docType": "Business License",
    "uploadDate": "2024-11-15",
    "expiryDate": "2025-11-15",
    "fileType": "PDF",
    "aiScore": 96
  }'
```

**Get all documents:**
```bash
curl http://localhost:8080/api/compliance/documents
```

**Verify a document:**
```bash
curl -X POST "http://localhost:8080/api/compliance/documents/1/verify?verifiedBy=admin"
```

## Notes

- All endpoints require authentication (JWT token in Authorization header)
- Status enums are case-sensitive
- AI issues can be stored as comma-separated string or JSON array
- File paths are stored but actual file handling needs to be implemented
- Timestamps are automatically handled by the backend
