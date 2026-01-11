# Drug Management System - Comprehensive API & Component Documentation

This document provides comprehensive documentation for all public APIs, functions, and components in the Drug Management System.

---

## Table of Contents

1. [Backend REST APIs](#backend-rest-apis)
   - [Products API](#products-api)
   - [Stock API](#stock-api)
   - [Dashboard API](#dashboard-api)
   - [Monitoring API](#monitoring-api)
   - [Prescription API](#prescription-api)
   - [Compliance API](#compliance-api)
   - [Reports API](#reports-api)
   - [Power BI API](#power-bi-api)
2. [Data Models](#data-models)
   - [Request DTOs](#request-dtos)
   - [Response DTOs](#response-dtos)
   - [Enums](#enums)
3. [Frontend Services](#frontend-services)
4. [Frontend Components](#frontend-components)

---

## Backend REST APIs

Base URL: `http://localhost:8080/api`

All endpoints consume and produce `application/json` unless otherwise specified.

---

### Products API

**Base Path:** `/api/products`

Manages product catalog including CRUD operations with warehouse filtering.

#### Get All Products

Retrieves a paginated list of products.

```http
GET /api/products
```

**Query Parameters:**

| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| `warehouseId` | string | `"001"` | Filter by warehouse ID |
| `search` | string | - | Search term for product name/SKU |
| `page` | integer | `0` | Page number (0-indexed) |
| `size` | integer | `20` | Page size |
| `sortBy` | string | - | Field to sort by |
| `direction` | string | `"ASC"` | Sort direction (`ASC` or `DESC`) |

**Response:** `PageResponse<ProductResponse>`

**Example Request:**

```bash
curl -X GET "http://localhost:8080/api/products?warehouseId=001&search=aspirin&page=0&size=10"
```

**Example Response:**

```json
{
  "content": [
    {
      "skuId": "SKU-001",
      "warehouseId": "001",
      "productName": "Aspirin 100mg",
      "manufactureName": "Pharma Inc",
      "category": "MEDICATIONS",
      "description": "Pain relief medication",
      "storageType": "AMBIENT",
      "quantity": 500,
      "price": 9.99,
      "profitMargin": 15.00,
      "requiredPrescription": false,
      "dosageForm": "TABLET",
      "thresholdQuantity": 100,
      "strength": "100mg"
    }
  ],
  "totalElements": 1,
  "totalPages": 1,
  "size": 10,
  "number": 0
}
```

---

#### Get Product by ID

Retrieves a single product by SKU ID.

```http
GET /api/products/{skuId}
```

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| `skuId` | string | Product SKU identifier |

**Query Parameters:**

| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| `warehouseId` | string | `"001"` | Warehouse ID |

**Response:** `ProductResponse`

**Example Request:**

```bash
curl -X GET "http://localhost:8080/api/products/SKU-001?warehouseId=001"
```

---

#### Create Product

Creates a new product in the catalog.

```http
POST /api/products
```

**Request Body:** `ProductRequest`

```json
{
  "skuId": "SKU-002",
  "warehouseId": "001",
  "productName": "Ibuprofen 200mg",
  "manufactureName": "MedCorp",
  "category": "MEDICATIONS",
  "description": "Anti-inflammatory medication",
  "storageType": "AMBIENT",
  "price": 12.99,
  "profitMargin": 10.00,
  "requiredPrescription": false,
  "dosageForm": "TABLET",
  "thresholdQuantity": 50,
  "strength": "200mg",
  "concern": "PAIN"
}
```

**Response:** `201 Created` with `ProductResponse`

---

#### Update Product

Updates an existing product.

```http
PUT /api/products/{skuId}
```

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| `skuId` | string | Product SKU identifier |

**Query Parameters:**

| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| `warehouseId` | string | `"001"` | Warehouse ID |

**Request Body:** `ProductRequest`

**Response:** `ProductResponse`

---

#### Delete Product

Deletes a product from the catalog.

```http
DELETE /api/products/{skuId}
```

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| `skuId` | string | Product SKU identifier |

**Query Parameters:**

| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| `warehouseId` | string | `"001"` | Warehouse ID |

**Response:** `204 No Content`

---

### Stock API

**Base Path:** `/api/stock`

Manages stock levels and inventory quantities.

#### Get All Stock

Retrieves paginated stock information.

```http
GET /api/stock
```

**Query Parameters:**

| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| `warehouseId` | string | `"001"` | Warehouse ID |
| `page` | integer | `0` | Page number |
| `size` | integer | `20` | Page size |

**Response:** `PageResponse<StockResponse>`

**Example Response:**

```json
{
  "content": [
    {
      "skuId": "SKU-001",
      "warehouseId": "001",
      "warehouseName": "Main Warehouse",
      "productName": "Aspirin 100mg",
      "productSku": "SKU-001",
      "onHand": 500,
      "reserved": 50,
      "blocked": 0,
      "available": 450,
      "batches": [
        {
          "batchId": "BATCH-001",
          "quantity": 500,
          "expiry": "2025-12-31"
        }
      ]
    }
  ],
  "totalElements": 1,
  "totalPages": 1,
  "size": 20,
  "number": 0
}
```

---

#### Get Stock by SKU

Retrieves stock information for a specific product.

```http
GET /api/stock/{skuId}
```

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| `skuId` | string | Product SKU identifier |

**Query Parameters:**

| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| `warehouseId` | string | `"001"` | Warehouse ID |

**Response:** `StockResponse`

---

#### Get Low Stock Items

Retrieves items below stock threshold.

```http
GET /api/stock/low-stock
```

**Query Parameters:**

| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| `warehouseId` | string | `"001"` | Warehouse ID |
| `threshold` | long | - | Custom threshold (optional) |

**Response:** `List<StockResponse>`

---

#### Update Stock

Updates stock quantity for a product.

```http
PUT /api/stock/{skuId}
```

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| `skuId` | string | Product SKU identifier |

**Query Parameters:**

| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| `warehouseId` | string | `"001"` | Warehouse ID |

**Request Body:** `StockUpdateRequest`

```json
{
  "warehouseId": "001",
  "skuId": "SKU-001",
  "quantity": 600
}
```

**Response:** `StockResponse`

---

### Dashboard API

**Base Path:** `/api/dashboard`

Provides dashboard summary data including stock overview, alerts, and expiry tracking.

#### Get Dashboard Data

Retrieves comprehensive dashboard data.

```http
GET /api/dashboard
```

**Query Parameters:**

| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| `warehouseId` | string | `"001"` | Warehouse ID |
| `category` | string | - | Filter by category |
| `status` | string | - | Filter by status |

**Response:** `DashboardResponse`

**Example Response:**

```json
{
  "summaryCards": {
    "totalStockValue": 125000.00,
    "lowStockItems": 5,
    "expiringSoon": 3,
    "totalProducts": 150
  },
  "stockData": [
    {
      "skuId": "SKU-001",
      "productName": "Aspirin 100mg",
      "stock": 500,
      "warehouse": "Warehouse 001",
      "status": "In Stock"
    }
  ],
  "lowStockAlerts": [
    {
      "product": "Ibuprofen 200mg",
      "sku": "SKU-002",
      "current": 25,
      "threshold": 50,
      "warehouse": "Warehouse 001"
    }
  ],
  "expiryData": [
    {
      "batch": "BATCH-003",
      "product": "Amoxicillin",
      "expiry": "2024-03-15",
      "quantity": 100,
      "status": "Expiring Soon"
    }
  ]
}
```

---

### Monitoring API

**Base Path:** `/api/monitoring`

Provides stock monitoring, alerts, and expiry tracking.

#### Get Stock Levels

Retrieves stock levels with status indicators.

```http
GET /api/monitoring/stock-levels
```

**Query Parameters:**

| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| `warehouseId` | string | `"001"` | Warehouse ID |
| `category` | string | - | Filter by category |
| `status` | string | - | Filter by status (`Optimal`, `Below Min`, `Critical`) |

**Response:** `List<StockLevelResponse>`

**Example Response:**

```json
[
  {
    "skuId": "SKU-001",
    "productName": "Aspirin 100mg",
    "category": "MEDICATIONS",
    "stock": 500,
    "minStock": 100,
    "maxStock": 1000,
    "warehouse": "Warehouse 001",
    "status": "Optimal"
  }
]
```

---

#### Get Low Stock Alerts

Retrieves products with low stock alerts.

```http
GET /api/monitoring/low-stock-alerts
```

**Query Parameters:**

| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| `warehouseId` | string | `"001"` | Warehouse ID |
| `category` | string | - | Filter by category |

**Response:** `List<LowStockAlertResponse>`

**Example Response:**

```json
[
  {
    "skuId": "SKU-002",
    "productName": "Ibuprofen 200mg",
    "currentStock": 25,
    "threshold": 50,
    "warehouse": "Warehouse 001",
    "daysUntilOut": 5,
    "priority": "High"
  }
]
```

---

#### Get Expiry Tracking

Retrieves products with expiry dates.

```http
GET /api/monitoring/expiry-tracking
```

**Query Parameters:**

| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| `warehouseId` | string | `"001"` | Warehouse ID |
| `category` | string | - | Filter by category |
| `daysFilter` | integer | - | Filter by days until expiry (30, 60, 90) |

**Response:** `List<ExpiryTrackingResponse>`

**Example Response:**

```json
[
  {
    "batchId": "BATCH-003",
    "productName": "Amoxicillin",
    "skuId": "SKU-003",
    "expiry": "2024-03-15",
    "quantity": 100,
    "warehouse": "Warehouse 001",
    "daysLeft": 45,
    "status": "Expiring Soon"
  }
]
```

---

### Prescription API

**Base Path:** `/api/compliance/prescriptions`

Manages prescription validation and approval workflow.

#### Get All Prescriptions

Retrieves all prescriptions.

```http
GET /api/compliance/prescriptions
```

**Response:** `List<PrescriptionResponse>`

---

#### Get Prescription by ID

Retrieves a prescription by ID.

```http
GET /api/compliance/prescriptions/{id}
```

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| `id` | long | Prescription ID |

**Response:** `PrescriptionResponse`

---

#### Get Prescription by Order ID

Retrieves a prescription by order ID.

```http
GET /api/compliance/prescriptions/order/{orderId}
```

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| `orderId` | string | Order ID |

**Response:** `PrescriptionResponse`

---

#### Create Prescription

Creates a new prescription record.

```http
POST /api/compliance/prescriptions
```

**Request Body:** `PrescriptionRequest`

```json
{
  "orderId": "ORD-2024-1001",
  "customer": "John Smith",
  "medication": "Amoxicillin 500mg",
  "quantity": 30,
  "doctor": "Dr. Sarah Johnson",
  "uploadDate": "2024-12-10",
  "filePath": "/uploads/prescriptions/rx001.pdf",
  "fileName": "rx001.pdf",
  "aiScore": 95,
  "aiIssues": ""
}
```

**Response:** `201 Created` with `PrescriptionResponse`

---

#### Approve Prescription

Approves a pending prescription.

```http
POST /api/compliance/prescriptions/{id}/approve
```

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| `id` | long | Prescription ID |

**Query Parameters:**

| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| `approvedBy` | string | `"admin"` | Approver's username |

**Response:** `PrescriptionResponse`

---

#### Reject Prescription

Rejects a prescription with a reason.

```http
POST /api/compliance/prescriptions/{id}/reject
```

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| `id` | long | Prescription ID |

**Query Parameters:**

| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| `rejectedBy` | string | `"admin"` | Rejector's username |

**Request Body:** `RejectionRequest`

```json
{
  "reason": "Prescription expired"
}
```

**Response:** `PrescriptionResponse`

---

#### Auto-Approve Prescriptions

Automatically approves prescriptions based on AI score threshold.

```http
POST /api/compliance/prescriptions/auto-approve
```

**Query Parameters:**

| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| `threshold` | integer | `90` | Minimum AI score for auto-approval |

**Response:**

```json
{
  "count": 5,
  "message": "Auto-approved 5 prescription(s) based on AI validation"
}
```

---

#### Get Prescription Summary

Retrieves prescription statistics.

```http
GET /api/compliance/prescriptions/summary
```

**Response:**

```json
{
  "pendingCount": 10,
  "approvedCount": 45,
  "rejectedCount": 5,
  "totalCount": 60
}
```

---

### Compliance API

**Base Path:** `/api/compliance/documents`

Manages regulatory document verification and compliance.

#### Get All Documents

Retrieves all regulatory documents.

```http
GET /api/compliance/documents
```

**Response:** `List<RegulatoryDocumentResponse>`

---

#### Get Document by ID

Retrieves a document by ID.

```http
GET /api/compliance/documents/{id}
```

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| `id` | long | Document ID |

**Response:** `RegulatoryDocumentResponse`

---

#### Create Document

Creates a new regulatory document.

```http
POST /api/compliance/documents
```

**Request Body:** `RegulatoryDocumentRequest`

```json
{
  "company": "Pharma Inc",
  "docType": "FDA License",
  "uploadDate": "2024-01-15",
  "expiryDate": "2025-01-15",
  "fileType": "PDF",
  "filePath": "/uploads/docs/fda_license.pdf",
  "fileName": "fda_license.pdf",
  "aiScore": 92,
  "aiIssues": ""
}
```

**Response:** `201 Created` with `RegulatoryDocumentResponse`

---

#### Verify Document

Verifies a regulatory document.

```http
POST /api/compliance/documents/{id}/verify
```

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| `id` | long | Document ID |

**Query Parameters:**

| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| `verifiedBy` | string | `"admin"` | Verifier's username |

**Response:** `RegulatoryDocumentResponse`

---

#### Reject Document

Rejects a document with a reason.

```http
POST /api/compliance/documents/{id}/reject
```

**Path Parameters:**

| Parameter | Type | Description |
|-----------|------|-------------|
| `id` | long | Document ID |

**Query Parameters:**

| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| `rejectedBy` | string | `"admin"` | Rejector's username |

**Request Body:** `RejectionRequest`

```json
{
  "reason": "Document is incomplete"
}
```

**Response:** `RegulatoryDocumentResponse`

---

#### Auto-Verify Documents

Automatically verifies documents based on AI score threshold.

```http
POST /api/compliance/documents/auto-verify
```

**Query Parameters:**

| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| `threshold` | integer | `85` | Minimum AI score for auto-verification |

**Response:**

```json
{
  "count": 3,
  "message": "Auto-verified 3 document(s)"
}
```

---

#### Check Expiring Documents

Flags documents expiring within specified days.

```http
POST /api/compliance/documents/check-expiry
```

**Query Parameters:**

| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| `alertDays` | integer | `30` | Days until expiry to flag |

**Response:**

```json
{
  "count": 2,
  "alertDays": 30,
  "message": "Expiry check complete. 2 document(s) flagged as expiring within 30 days."
}
```

---

#### Get Document Summary

Retrieves document statistics.

```http
GET /api/compliance/documents/summary
```

**Response:**

```json
{
  "pendingCount": 8,
  "verifiedCount": 25,
  "expiringCount": 3,
  "totalCount": 36
}
```

---

### Reports API

**Base Path:** `/api/reports`

Generates and manages inventory reports.

#### Generate Report

Generates a report based on configuration.

```http
POST /api/reports/generate
```

**Request Body:** `ReportRequest`

```json
{
  "reportType": "inventory-valuation",
  "startDate": "2024-01-01",
  "endDate": "2024-12-31",
  "format": "pdf"
}
```

**Report Types:**
- `inventory-valuation` - Stock value by warehouse
- `low-stock` - Items below threshold

**Formats:**
- `pdf` - Returns PDF file
- `xlsx` - Returns Excel file
- `csv` - Returns CSV file

**Response (PDF/XLSX/CSV):** Binary file download

**Response (JSON when format not specified):**

For `inventory-valuation`:

```json
{
  "reportName": "Inventory Valuation Report",
  "generatedDate": "2024-12-15",
  "startDate": "2024-01-01",
  "endDate": "2024-12-31",
  "format": "PDF",
  "totalValuation": 125000.00,
  "warehouseValuations": [
    {
      "warehouseId": "001",
      "warehouseName": "Main Warehouse",
      "totalProducts": 150,
      "totalQuantity": 5000,
      "totalValue": 75000.00
    }
  ],
  "productValuations": [
    {
      "skuId": "SKU-001",
      "productName": "Aspirin 100mg",
      "category": "MEDICATIONS",
      "warehouseId": "001",
      "quantity": 500,
      "unitPrice": 9.99,
      "totalValue": 4995.00
    }
  ]
}
```

For `low-stock`:

```json
{
  "reportName": "Low Stock Report",
  "generatedDate": "2024-12-15",
  "startDate": "2024-01-01",
  "endDate": "2024-12-31",
  "format": "PDF",
  "totalLowStockItems": 5,
  "lowStockItems": [
    {
      "skuId": "SKU-002",
      "productName": "Ibuprofen 200mg",
      "category": "MEDICATIONS",
      "warehouseId": "001",
      "warehouseName": "Main Warehouse",
      "currentStock": 25,
      "threshold": 50,
      "shortage": 25,
      "daysUntilOut": 5,
      "priority": "High"
    }
  ]
}
```

---

#### Get Recent Reports

Retrieves list of recently generated reports.

```http
GET /api/reports/recent
```

**Response:** `List<RecentReportResponse>`

```json
[
  {
    "id": 1,
    "reportName": "Inventory Valuation Report - 2024-01-01 to 2024-12-31",
    "reportType": "Inventory Valuation",
    "generatedDate": "2024-12-15",
    "format": "PDF",
    "size": "2.5 MB",
    "downloadUrl": "/api/reports/download/1"
  }
]
```

---

### Power BI API

**Base Path:** `/api/powerbi`

Manages Power BI integration for analytics.

#### Get Embed Token

Retrieves Power BI embed token for report embedding.

```http
GET /api/powerbi/token
```

**Query Parameters:**

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `reportId` | string | Yes | Power BI report ID |
| `workspaceId` | string | Yes | Power BI workspace ID |

**Response:**

```json
{
  "accessToken": "eyJ0eXAiOiJKV1QiLCJhbGc...",
  "tokenType": "Bearer",
  "expiresIn": 3600
}
```

---

#### Get Configuration

Retrieves Power BI configuration.

```http
GET /api/powerbi/config
```

**Response:**

```json
{
  "workspaceId": "workspace-123",
  "clientId": "client-456",
  "tenantId": "tenant-789"
}
```

---

## Data Models

### Request DTOs

#### ProductRequest

| Field | Type | Required | Validation | Description |
|-------|------|----------|------------|-------------|
| `skuId` | string | Yes | max 50 chars | Product SKU identifier |
| `warehouseId` | string | Yes | max 10 chars | Warehouse ID |
| `productName` | string | Yes | max 255 chars | Product name |
| `manufactureName` | string | Yes | max 100 chars | Manufacturer name |
| `category` | Category | Yes | - | Product category |
| `description` | string | No | max 1000 chars | Product description |
| `storageType` | StorageType | Yes | - | Storage requirements |
| `price` | decimal | Yes | > 0 | Unit price |
| `profitMargin` | decimal | No | 0-100, default 5 | Profit margin percentage |
| `requiredPrescription` | boolean | No | default false | Requires prescription |
| `url` | string | No | max 500 chars | Product URL |
| `dosageForm` | DosageForm | Yes | - | Dosage form |
| `thresholdQuantity` | long | Yes | >= 0 | Low stock threshold |
| `strength` | string | No | max 50 chars | Medication strength |
| `concern` | Concern | No | - | Health concern |

#### StockUpdateRequest

| Field | Type | Required | Validation | Description |
|-------|------|----------|------------|-------------|
| `warehouseId` | string | Yes | max 10 chars | Warehouse ID |
| `skuId` | string | Yes | max 50 chars | Product SKU |
| `quantity` | long | Yes | >= 0 | New quantity |

#### PrescriptionRequest

| Field | Type | Required | Validation | Description |
|-------|------|----------|------------|-------------|
| `orderId` | string | Yes | max 50 chars | Order ID |
| `customer` | string | Yes | max 255 chars | Customer name |
| `medication` | string | Yes | max 255 chars | Medication name |
| `quantity` | integer | Yes | - | Quantity |
| `doctor` | string | Yes | max 255 chars | Doctor name |
| `uploadDate` | LocalDate | Yes | - | Upload date |
| `filePath` | string | No | max 500 chars | File path |
| `fileName` | string | No | max 255 chars | File name |
| `aiScore` | integer | No | - | AI validation score |
| `aiIssues` | string | No | max 1000 chars | AI detected issues |

#### RegulatoryDocumentRequest

| Field | Type | Required | Validation | Description |
|-------|------|----------|------------|-------------|
| `company` | string | Yes | max 255 chars | Company name |
| `docType` | string | Yes | max 100 chars | Document type |
| `uploadDate` | LocalDate | Yes | - | Upload date |
| `expiryDate` | LocalDate | No | - | Expiry date |
| `fileType` | string | No | max 50 chars, default "PDF" | File type |
| `filePath` | string | No | max 500 chars | File path |
| `fileName` | string | No | max 255 chars | File name |
| `aiScore` | integer | No | - | AI validation score |
| `aiIssues` | string | No | max 1000 chars | AI detected issues |

#### RejectionRequest

| Field | Type | Required | Validation | Description |
|-------|------|----------|------------|-------------|
| `reason` | string | Yes | max 1000 chars | Rejection reason |

#### ReportRequest

| Field | Type | Required | Validation | Description |
|-------|------|----------|------------|-------------|
| `reportType` | string | Yes | - | Report type (`inventory-valuation` or `low-stock`) |
| `startDate` | LocalDate | Yes | - | Start date |
| `endDate` | LocalDate | Yes | - | End date |
| `format` | string | Yes | - | Output format (`pdf`, `xlsx`, `csv`) |

---

### Response DTOs

#### ProductResponse

| Field | Type | Description |
|-------|------|-------------|
| `skuId` | string | Product SKU |
| `warehouseId` | string | Warehouse ID |
| `productName` | string | Product name |
| `manufactureName` | string | Manufacturer name |
| `category` | Category | Product category |
| `description` | string | Description |
| `storageType` | StorageType | Storage type |
| `quantity` | long | Current quantity |
| `price` | decimal | Unit price |
| `profitMargin` | decimal | Profit margin % |
| `requiredPrescription` | boolean | Requires prescription |
| `url` | string | Product URL |
| `dosageForm` | DosageForm | Dosage form |
| `thresholdQuantity` | long | Low stock threshold |
| `strength` | string | Medication strength |
| `concern` | Concern | Health concern |

#### StockResponse

| Field | Type | Description |
|-------|------|-------------|
| `skuId` | string | Product SKU |
| `warehouseId` | string | Warehouse ID |
| `warehouseName` | string | Warehouse name |
| `productName` | string | Product name |
| `productSku` | string | Product SKU |
| `onHand` | long | On-hand quantity |
| `reserved` | long | Reserved quantity |
| `blocked` | long | Blocked quantity |
| `available` | long | Available quantity |
| `batches` | BatchInfo[] | Batch information |

#### PageResponse<T>

| Field | Type | Description |
|-------|------|-------------|
| `content` | T[] | Page content |
| `totalElements` | long | Total elements |
| `totalPages` | int | Total pages |
| `size` | int | Page size |
| `number` | int | Current page number |

#### AutoValidationResponse

| Field | Type | Description |
|-------|------|-------------|
| `score` | integer | AI validation score (0-100) |
| `issues` | string[] | List of detected issues |

---

### Enums

#### Category

Product categories:

| Value | Description |
|-------|-------------|
| `MEDICATIONS` | Pharmaceutical medications |
| `SUPPLEMENTS` | Dietary supplements |
| `EQUIPMENTS` | Medical equipment |
| `SUPPLIES` | Medical supplies |

#### StorageType

Storage requirements:

| Value | Description |
|-------|-------------|
| `AMBIENT` | Room temperature storage |
| `FROZEN` | Frozen storage (-20°C) |
| `REFRIGERATED` | Cold storage (2-8°C) |

#### DosageForm

Medication dosage forms:

| Value | Description |
|-------|-------------|
| `TABLET` | Tablet form |
| `OINTMENT` | Topical ointment |
| `SYRUP` | Liquid syrup |
| `CAPSULE` | Capsule form |

#### Concern

Health concerns:

| Value | Description |
|-------|-------------|
| `FEVER` | Fever treatment |
| `PAIN` | Pain relief |
| `INFECTION` | Infection treatment |

#### PrescriptionStatus

Prescription statuses:

| Value | Description |
|-------|-------------|
| `PENDING` | Awaiting review |
| `APPROVED` | Manually approved |
| `AUTO_APPROVED` | Auto-approved by AI |
| `REJECTED` | Rejected |

#### DocumentStatus

Document statuses:

| Value | Description |
|-------|-------------|
| `PENDING_REVIEW` | Awaiting review |
| `VERIFIED` | Manually verified |
| `AUTO_VERIFIED` | Auto-verified by AI |
| `EXPIRING_SOON` | Expiring within alert period |
| `REJECTED` | Rejected |

---

## Frontend Services

### API Service (`services/api.ts`)

Base Axios configuration with interceptors.

```typescript
import api from './api';
```

**Features:**
- Base URL configuration via `VITE_API_BASE_URL` environment variable
- JWT token injection from localStorage
- Automatic redirect to login on 401 errors

---

### Product Service (`services/productService.ts`)

```typescript
import { productService } from './productService';
```

#### Methods

| Method | Parameters | Returns | Description |
|--------|------------|---------|-------------|
| `getAll(params?)` | `{ warehouseId?, search?, page?, size?, sortBy?, direction? }` | `Promise<PageResponse<Product>>` | Get paginated products |
| `getById(skuId, warehouseId?)` | `skuId: string, warehouseId?: string` | `Promise<Product>` | Get product by SKU |
| `create(product)` | `ProductRequest` | `Promise<Product>` | Create new product |
| `update(skuId, warehouseId, product)` | `skuId, warehouseId, ProductRequest` | `Promise<Product>` | Update product |
| `delete(skuId, warehouseId?)` | `skuId, warehouseId?` | `Promise<void>` | Delete product |

**Usage Example:**

```typescript
// Get all products
const products = await productService.getAll({
  warehouseId: '001',
  search: 'aspirin',
  page: 0,
  size: 10
});

// Create product
const newProduct = await productService.create({
  skuId: 'SKU-NEW',
  warehouseId: '001',
  productName: 'New Product',
  // ... other fields
});
```

---

### Stock Service (`services/stockService.ts`)

```typescript
import { stockService } from './stockService';
```

#### Methods

| Method | Parameters | Returns | Description |
|--------|------------|---------|-------------|
| `getAll(params?)` | `{ warehouseId?, page?, size? }` | `Promise<PageResponse<Stock>>` | Get paginated stock |
| `getById(skuId, warehouseId?)` | `skuId, warehouseId?` | `Promise<Stock>` | Get stock by SKU |
| `getLowStock(warehouseId?, threshold?)` | `warehouseId?, threshold?` | `Promise<Stock[]>` | Get low stock items |
| `update(skuId, warehouseId, stock)` | `skuId, warehouseId, StockUpdateRequest` | `Promise<Stock>` | Update stock |

---

### Dashboard Service (`services/dashboardService.ts`)

```typescript
import { dashboardService } from './dashboardService';
```

#### Methods

| Method | Parameters | Returns | Description |
|--------|------------|---------|-------------|
| `getDashboard(warehouseId?, category?, status?)` | All optional strings | `Promise<DashboardData>` | Get dashboard data |

---

### Monitoring Service (`services/monitoringService.ts`)

```typescript
import { monitoringService } from './monitoringService';
```

#### Methods

| Method | Parameters | Returns | Description |
|--------|------------|---------|-------------|
| `getStockLevels(warehouseId?, category?, status?)` | All optional | `Promise<StockLevelResponse[]>` | Get stock levels |
| `getLowStockAlerts(warehouseId?, category?)` | All optional | `Promise<LowStockAlertResponse[]>` | Get low stock alerts |
| `getExpiryTracking(warehouseId?, category?, daysFilter?)` | All optional | `Promise<ExpiryTrackingResponse[]>` | Get expiry tracking |

---

### Prescription Service (`services/prescriptionService.ts`)

```typescript
import { prescriptionService } from './prescriptionService';
```

#### Methods

| Method | Parameters | Returns | Description |
|--------|------------|---------|-------------|
| `getAllPrescriptions()` | - | `Promise<Prescription[]>` | Get all prescriptions |
| `getPrescriptionById(id)` | `id: number` | `Promise<Prescription>` | Get by ID |
| `getPrescriptionByOrderId(orderId)` | `orderId: string` | `Promise<Prescription>` | Get by order ID |
| `createPrescription(prescription)` | `PrescriptionRequest` | `Promise<Prescription>` | Create prescription |
| `approvePrescription(id, approvedBy?)` | `id, approvedBy?` | `Promise<Prescription>` | Approve prescription |
| `rejectPrescription(id, reason, rejectedBy?)` | `id, reason, rejectedBy?` | `Promise<Prescription>` | Reject prescription |
| `autoApprovePrescriptions(threshold?)` | `threshold?: number` | `Promise<AutoApproveResponse>` | Auto-approve |
| `getSummary()` | - | `Promise<PrescriptionSummary>` | Get summary |
| `mapStatusToDisplay(status)` | `status: string` | `string` | Map status to display text |
| `mapDisplayToStatus(displayStatus)` | `displayStatus: string` | `string` | Map display text to status |

---

### Compliance Service (`services/complianceService.ts`)

```typescript
import { complianceService } from './complianceService';
```

#### Methods

| Method | Parameters | Returns | Description |
|--------|------------|---------|-------------|
| `getAllDocuments()` | - | `Promise<RegulatoryDocument[]>` | Get all documents |
| `getDocumentById(id)` | `id: number` | `Promise<RegulatoryDocument>` | Get by ID |
| `createDocument(document)` | `RegulatoryDocumentRequest` | `Promise<RegulatoryDocument>` | Create document |
| `verifyDocument(id, verifiedBy?)` | `id, verifiedBy?` | `Promise<RegulatoryDocument>` | Verify document |
| `rejectDocument(id, reason, rejectedBy?)` | `id, reason, rejectedBy?` | `Promise<RegulatoryDocument>` | Reject document |
| `autoVerifyDocuments(threshold?)` | `threshold?: number` | `Promise<AutoVerifyResponse>` | Auto-verify |
| `checkExpiringDocuments(alertDays?)` | `alertDays?: number` | `Promise<ExpiryCheckResponse>` | Check expiring |
| `getSummary()` | - | `Promise<DocumentSummary>` | Get summary |

---

### Report Service (`services/reportService.ts`)

```typescript
import { reportService } from './reportService';
```

#### Methods

| Method | Parameters | Returns | Description |
|--------|------------|---------|-------------|
| `generateReport(request)` | `ReportRequest` | `Promise<InventoryValuationReportResponse \| LowStockReportResponse>` | Generate report |
| `getRecentReports()` | - | `Promise<RecentReportResponse[]>` | Get recent reports |

---

## Frontend Components

### Layout Components

#### Layout (`components/Layout.tsx`)

Main application layout wrapper.

```tsx
import Layout from './components/Layout';

<Layout>
  <YourPageContent />
</Layout>
```

**Props:**

| Prop | Type | Description |
|------|------|-------------|
| `children` | `React.ReactNode` | Page content |

**Features:**
- Fixed header
- Collapsible sidebar
- Main content area with proper margins
- Footer

---

#### Header (`components/Header.tsx`)

Application header with navigation and user menu.

**Features:**
- Logo and branding
- Navigation links (Dashboard, Inventory)
- Global search bar
- Notification bell with badge
- User dropdown menu with logout

---

#### Sidebar (`components/Sidebar.tsx`)

Collapsible navigation sidebar.

```tsx
import Sidebar from './components/Sidebar';

<Sidebar collapsed={false} onToggle={() => {}} />
```

**Props:**

| Prop | Type | Description |
|------|------|-------------|
| `collapsed` | `boolean` | Sidebar collapsed state |
| `onToggle` | `() => void` | Toggle callback |

**Menu Sections:**
- Main (Dashboard)
- Inventory Setup (Catalog, Products, Remove)
- Monitoring & Alerts (Stock Levels, Low Stock, Expiry)
- Compliance (Prescriptions, Documents)
- Order Processing (Approvals, Payment, Support)
- Reports & Analytics (Generate, Export, Power BI)
- System (Settings, User Approval)

---

### Page Components

#### Dashboard (`pages/Dashboard.tsx`)

Main dashboard with overview statistics.

**Features:**
- Summary cards (Total Value, Low Stock, Expiring, Products)
- Real-time stock visibility table
- Warehouse/category/status filters
- Low stock alerts section
- Batch & expiry tracking section

**State:**
- `warehouseFilter` - Selected warehouse
- `categoryFilter` - Selected category
- `statusFilter` - Selected status
- `dashboardData` - Dashboard data from API

---

#### ProductInventory (`pages/inventory/ProductInventory.tsx`)

Product inventory management page.

**Features:**
- Product summary statistics
- View/Update mode toggle
- Search and filter functionality
- Bulk stock update capability
- Inline stock editing
- Low stock alerts
- Expiry tracking

**Usage:**

```tsx
import ProductInventory from './pages/inventory/ProductInventory';

<ProductInventory />
```

---

#### StockLevels (`pages/monitoring/StockLevels.tsx`)

Stock level monitoring page.

**Features:**
- Stock status summary (Total, Optimal, Below Min, Critical)
- Filter by warehouse, category, status
- Visual stock level indicators
- Export functionality

---

#### ValidatePrescription (`pages/compliance/ValidatePrescription.tsx`)

Prescription validation workflow page.

**Features:**
- AI-powered automation panel
- Configurable auto-approval threshold (70-99%)
- Prescription queue table
- Manual approve/reject actions
- AI validation score display
- Rejection modal with reason input
- Validation guidelines

---

#### GenerateReports (`pages/reports/GenerateReports.tsx`)

Report generation page.

**Features:**
- Report type selection (Inventory Valuation, Low Stock)
- Date range picker
- Output format selection (PDF, XLSX, CSV)
- Recent reports table
- Direct file download

---

### UI Components (`components/ui/`)

The application uses a comprehensive UI component library based on Radix UI primitives with Tailwind CSS styling.

#### Available Components:

| Component | Description |
|-----------|-------------|
| `Button` | Primary button with variants |
| `Card` | Container component |
| `Table` | Data table |
| `Input` | Text input field |
| `Select` | Dropdown select |
| `Checkbox` | Checkbox input |
| `Dialog` | Modal dialog |
| `Tabs` | Tab navigation |
| `Badge` | Status badges |
| `Alert` | Alert messages |
| `Skeleton` | Loading skeletons |
| `Tooltip` | Hover tooltips |
| `Form` | Form components with validation |
| `Calendar` | Date picker calendar |
| `Pagination` | Page navigation |
| `Progress` | Progress bar |
| `Sheet` | Slide-out panel |

**Usage Example:**

```tsx
import { Button } from '@/components/ui/button';
import { Card, CardHeader, CardContent } from '@/components/ui/card';
import { Input } from '@/components/ui/input';

<Card>
  <CardHeader>
    <h2>Form Title</h2>
  </CardHeader>
  <CardContent>
    <Input placeholder="Enter text..." />
    <Button variant="primary">Submit</Button>
  </CardContent>
</Card>
```

---

## Error Handling

### Backend Errors

All API endpoints return consistent error responses:

```json
{
  "message": "Error description"
}
```

**HTTP Status Codes:**

| Code | Description |
|------|-------------|
| `200` | Success |
| `201` | Created |
| `204` | No Content (successful delete) |
| `400` | Bad Request (validation error) |
| `404` | Not Found |
| `500` | Internal Server Error |

### Frontend Error Handling

Services catch and handle errors gracefully:

```typescript
try {
  const data = await productService.getAll();
} catch (error) {
  console.error('Error loading products:', error);
  // Handle error state
}
```

---

## Environment Configuration

### Backend (`application.properties`)

```properties
quarkus.http.port=8080
quarkus.datasource.db-kind=postgresql
quarkus.datasource.username=postgres
quarkus.datasource.password=password
quarkus.datasource.jdbc.url=jdbc:postgresql://localhost:5432/drugmanagement
```

### Frontend (`.env`)

```env
VITE_API_BASE_URL=http://localhost:8080/api
```

---

## Authentication

The frontend uses JWT-based authentication:

1. Tokens stored in `localStorage`:
   - `accessToken` - JWT access token
   - `refreshToken` - Refresh token

2. Automatic token injection via Axios interceptor

3. Automatic redirect to `/login` on 401 responses

---

## Quick Start

### Backend

```bash
cd backend
./mvnw quarkus:dev
```

### Frontend

```bash
cd frontend
npm install
npm run dev
```

---

## API Testing with cURL

### Get Products

```bash
curl -X GET "http://localhost:8080/api/products?warehouseId=001&page=0&size=10"
```

### Create Product

```bash
curl -X POST "http://localhost:8080/api/products" \
  -H "Content-Type: application/json" \
  -d '{
    "skuId": "SKU-NEW",
    "warehouseId": "001",
    "productName": "Test Product",
    "manufactureName": "Test Corp",
    "category": "MEDICATIONS",
    "storageType": "AMBIENT",
    "price": 19.99,
    "dosageForm": "TABLET",
    "thresholdQuantity": 100
  }'
```

### Get Dashboard

```bash
curl -X GET "http://localhost:8080/api/dashboard?warehouseId=001"
```

### Generate Report

```bash
curl -X POST "http://localhost:8080/api/reports/generate" \
  -H "Content-Type: application/json" \
  -d '{
    "reportType": "inventory-valuation",
    "startDate": "2024-01-01",
    "endDate": "2024-12-31",
    "format": "pdf"
  }' \
  --output report.pdf
```

---

*Documentation generated for Drug Management System v1.0*
