## Backend REST API documentation

### Base URL & conventions

- **Base URL (dev)**: `http://localhost:8080`
- **API prefix**: `/api`
- **Content types**:
  - Requests: `Content-Type: application/json`
  - Responses: `application/json` unless otherwise noted
- **Dates**:
  - Backend uses `java.time.LocalDate` for many request/response fields.
  - JSON serialization is typically `YYYY-MM-DD` (example: `"2026-01-11"`).
- **Decimals**:
  - Many monetary fields are `BigDecimal`. Depending on JSON serialization, you may receive them as **numbers or strings**. The frontend models allow both.

### Authentication

This backend codebase **does not expose** `/api/auth/*` endpoints (the frontend contains an `authService`, but there is no matching controller here). Any auth behavior should be considered **out of scope / not implemented** in this repository unless added elsewhere.

### Error responses

Most controllers return an error payload shaped like:

```json
{ "message": "Human-readable error message" }
```

Status codes vary by endpoint (commonly `400`, `404`, `500`).

### Common query parameters

Many endpoints accept:

- **warehouseId**: string (default: `"001"`)
- **page**: number (default: `0`)
- **size**: number (default: `20`)

### Enums (valid values)

These values are defined in `backend/src/main/java/com/drugmanagement/enums/*`:

- **Category**: `MEDICATIONS | SUPPLEMENTS | EQUIPMENTS | SUPPLIES`
- **Concern**: `FEVER | PAIN | INFECTION`
- **StorageType**: `AMBIENT | FROZEN | REFRIGERATED`
- **DosageForm**: `TABLET | OINTMENT | SYRUP | CAPSULE`
- **DocumentStatus**: `PENDING_REVIEW | VERIFIED | AUTO_VERIFIED | EXPIRING_SOON | REJECTED`
- **PrescriptionStatus**: `PENDING | APPROVED | AUTO_APPROVED | REJECTED`

---

## Products (`/api/products`)

### GET `/api/products`

Get a paginated list of products.

- **Query params**
  - **warehouseId**: string (default `"001"`)
  - **search**: string (optional)
  - **page**: number (default `0`)
  - **size**: number (default `20`)
  - **sortBy**: string (optional)
  - **direction**: `ASC | DESC` (default `ASC`)
- **200 response**: `PageResponse<ProductResponse>`

Example:

```bash
curl -s "http://localhost:8080/api/products?warehouseId=001&page=0&size=20"
```

Response shape:

```json
{
  "content": [
    {
      "skuId": "MED-001",
      "warehouseId": "001",
      "productName": "Amoxicillin 500mg",
      "manufactureName": "Pfizer",
      "category": "MEDICATIONS",
      "description": "Broad spectrum antibiotic",
      "storageType": "AMBIENT",
      "quantity": 500,
      "price": "12.50",
      "profitMargin": "5.00",
      "requiredPrescription": true,
      "url": "https://example.invalid/product/MED-001",
      "dosageForm": "TABLET",
      "thresholdQuantity": 200,
      "strength": "500mg",
      "concern": "INFECTION"
    }
  ],
  "totalElements": 1,
  "totalPages": 1,
  "size": 20,
  "number": 0
}
```

### GET `/api/products/{skuId}`

Get a product by SKU.

- **Path params**
  - **skuId**: string
- **Query params**
  - **warehouseId**: string (default `"001"`)
- **200 response**: `ProductResponse`
- **404 response**: `{ "message": "..." }`

Example:

```bash
curl -s "http://localhost:8080/api/products/MED-001?warehouseId=001"
```

### POST `/api/products`

Create a product.

- **Body**: `ProductRequest`
- **201 response**: `ProductResponse`
- **400 response**: validation / illegal argument
- **404 response**: referenced entity not found (depends on service logic)

`ProductRequest` fields:

- **skuId**: string (required, max 50)
- **warehouseId**: string (required, max 10)
- **productName**: string (required, max 255)
- **manufactureName**: string (required, max 100)
- **category**: `Category` (required)
- **description**: string (optional, max 1000)
- **storageType**: `StorageType` (required)
- **price**: decimal (required, > 0)
- **profitMargin**: decimal (optional, default `5.00`, range 0..100)
- **requiredPrescription**: boolean (optional, default `false`)
- **url**: string (optional, max 500)
- **dosageForm**: `DosageForm` (required)
- **thresholdQuantity**: number (required, min 0)
- **strength**: string (optional, max 50)
- **concern**: `Concern` (optional)

Example:

```bash
curl -s -X POST "http://localhost:8080/api/products" \
  -H "Content-Type: application/json" \
  -d '{
    "skuId": "MED-001",
    "warehouseId": "001",
    "productName": "Amoxicillin 500mg",
    "manufactureName": "Pfizer",
    "category": "MEDICATIONS",
    "description": "Broad spectrum antibiotic",
    "storageType": "AMBIENT",
    "price": 12.5,
    "profitMargin": 5,
    "requiredPrescription": true,
    "dosageForm": "TABLET",
    "thresholdQuantity": 200,
    "strength": "500mg",
    "concern": "INFECTION"
  }'
```

### PUT `/api/products/{skuId}`

Update an existing product by SKU.

- **Path params**: `skuId`
- **Query params**: `warehouseId` (default `"001"`)
- **Body**: `ProductRequest`
- **200 response**: `ProductResponse`
- **404 response**: `{ "message": "..." }`

### DELETE `/api/products/{skuId}`

Delete a product by SKU.

- **Path params**: `skuId`
- **Query params**: `warehouseId` (default `"001"`)
- **204 response**: no content
- **400 response**: illegal state (e.g., cannot delete due to existing batches)
- **404 response**: `{ "message": "..." }`

---

## Stock (`/api/stock`)

### GET `/api/stock`

Get paginated stock items.

- **Query params**
  - **warehouseId**: string (default `"001"`)
  - **page**: number (default `0`)
  - **size**: number (default `20`)
- **200 response**: `PageResponse<StockResponse>`

### GET `/api/stock/{skuId}`

Get stock by SKU.

- **Path params**: `skuId`
- **Query params**: `warehouseId` (default `"001"`)
- **200 response**: `StockResponse`
- **404 response**: `{ "message": "..." }`

`StockResponse` fields:

- **skuId**: string
- **warehouseId**: string
- **warehouseName**: string
- **productName**: string
- **productSku**: string
- **onHand**: number
- **reserved**: number
- **blocked**: number
- **available**: number
- **batches**: array of `{ batchId: string, quantity: number, expiry: string }` (optional)

### GET `/api/stock/low-stock`

Get low-stock items.

- **Query params**
  - **warehouseId**: string (default `"001"`)
  - **threshold**: number (optional; if omitted, backend service decides default behavior)
- **200 response**: `StockResponse[]`

Example:

```bash
curl -s "http://localhost:8080/api/stock/low-stock?warehouseId=001&threshold=200"
```

### PUT `/api/stock/{skuId}`

Update stock quantity.

- **Path params**: `skuId`
- **Query params**: `warehouseId` (default `"001"`)
- **Body**: `StockUpdateRequest`
- **200 response**: `StockResponse`
- **400 response**: `{ "message": "Warehouse ID mismatch" }` if body `warehouseId` differs from query param
- **404 response**: `{ "message": "..." }`

`StockUpdateRequest` fields:

- **warehouseId**: string (required)
- **skuId**: string (required)
- **quantity**: number (required, min 0)

Example:

```bash
curl -s -X PUT "http://localhost:8080/api/stock/MED-001?warehouseId=001" \
  -H "Content-Type: application/json" \
  -d '{
    "warehouseId": "001",
    "skuId": "MED-001",
    "quantity": 500
  }'
```

---

## Dashboard (`/api/dashboard`)

### GET `/api/dashboard`

Get dashboard aggregates.

- **Query params**
  - **warehouseId**: string (default `"001"`)
  - **category**: string (optional)
  - **status**: string (optional)
- **200 response**: `DashboardResponse`
- **404 response**: `{ "message": "..." }` (depends on service logic)

`DashboardResponse` structure:

- **summaryCards**: `{ totalStockValue, lowStockItems, expiringSoon, totalProducts }`
- **stockData**: array of `{ skuId, productName, stock, warehouse, status }`
- **lowStockAlerts**: array of `{ product, sku, current, threshold, warehouse }`
- **expiryData**: array of `{ batch, product, expiry, quantity, status }`

Example:

```bash
curl -s "http://localhost:8080/api/dashboard?warehouseId=001"
```

---

## Monitoring (`/api/monitoring`)

### GET `/api/monitoring/stock-levels`

- **Query params**
  - **warehouseId**: string (default `"001"`)
  - **category**: string (optional)
  - **status**: string (optional)
- **200 response**: `StockLevelResponse[]`

`StockLevelResponse` fields:

- **skuId**: string
- **productName**: string
- **category**: string
- **stock**: number
- **minStock**: number
- **maxStock**: number
- **warehouse**: string
- **status**: string (comment indicates: `Optimal | Below Min | Critical`)

### GET `/api/monitoring/low-stock-alerts`

- **Query params**
  - **warehouseId**: string (default `"001"`)
  - **category**: string (optional)
- **200 response**: `LowStockAlertResponse[]`

`LowStockAlertResponse` fields:

- **skuId**: string
- **productName**: string
- **currentStock**: number
- **threshold**: number
- **warehouse**: string
- **daysUntilOut**: number
- **priority**: string (comment indicates: `Critical | High | Medium`)

### GET `/api/monitoring/expiry-tracking`

- **Query params**
  - **warehouseId**: string (default `"001"`)
  - **category**: string (optional)
  - **daysFilter**: number (optional)
- **200 response**: `ExpiryTrackingResponse[]`

`ExpiryTrackingResponse` fields:

- **batchId**: string
- **productName**: string
- **skuId**: string
- **expiry**: date string (`YYYY-MM-DD`)
- **quantity**: number
- **warehouse**: string
- **daysLeft**: number
- **status**: string (comment indicates: `Critical | Expiring Soon | Monitor | Good`)

---

## Compliance — Regulatory Documents (`/api/compliance/documents`)

### GET `/api/compliance/documents`

- **200 response**: `RegulatoryDocumentResponse[]`

### GET `/api/compliance/documents/{id}`

- **Path params**: `id` (number)
- **200 response**: `RegulatoryDocumentResponse`
- **404 response**: `{ "message": "..." }`

### POST `/api/compliance/documents`

Create a regulatory document record (metadata + optional AI fields; actual file upload is not implemented here).

- **Body**: `RegulatoryDocumentRequest`
- **201 response**: `RegulatoryDocumentResponse`

`RegulatoryDocumentRequest` fields:

- **company**: string (required)
- **docType**: string (required)
- **uploadDate**: date string (required)
- **expiryDate**: date string (optional)
- **fileType**: string (optional, default `"PDF"`)
- **filePath**: string (optional)
- **fileName**: string (optional)
- **aiScore**: number (optional)
- **aiIssues**: string (optional)

### POST `/api/compliance/documents/{id}/verify`

- **Query params**: `verifiedBy` (default `"admin"`)
- **200 response**: `RegulatoryDocumentResponse`
- **404 response**: `{ "message": "..." }`

Example:

```bash
curl -s -X POST "http://localhost:8080/api/compliance/documents/123/verify?verifiedBy=admin"
```

### POST `/api/compliance/documents/{id}/reject`

- **Query params**: `rejectedBy` (default `"admin"`)
- **Body**: `RejectionRequest` (`{ "reason": "..." }`)
- **200 response**: `RegulatoryDocumentResponse`

### POST `/api/compliance/documents/auto-verify`

- **Query params**: `threshold` (default `85`)
- **200 response**: `{ count: number, message: string }`

### POST `/api/compliance/documents/check-expiry`

- **Query params**: `alertDays` (default `30`)
- **200 response**: `{ count: number, alertDays: number, message: string }`

### GET `/api/compliance/documents/summary`

- **200 response**: `ComplianceService.DocumentSummaryResponse`

Response shape:

```json
{
  "pendingCount": 0,
  "verifiedCount": 0,
  "expiringCount": 0,
  "totalCount": 0
}
```

`RegulatoryDocumentResponse` fields:

- **id**: number
- **company**: string
- **docType**: string
- **uploadDate**: date string
- **expiryDate**: date string | null
- **status**: `DocumentStatus`
- **fileType**: string
- **autoValidation**: `{ score: number, issues: string[] }`

---

## Compliance — Prescriptions (`/api/compliance/prescriptions`)

### GET `/api/compliance/prescriptions`

- **200 response**: `PrescriptionResponse[]`

### GET `/api/compliance/prescriptions/{id}`

- **Path params**: `id` (number)
- **200 response**: `PrescriptionResponse`
- **404 response**: `{ "message": "..." }`

### GET `/api/compliance/prescriptions/order/{orderId}`

- **Path params**: `orderId` (string)
- **200 response**: `PrescriptionResponse`
- **404 response**: `{ "message": "..." }`

### POST `/api/compliance/prescriptions`

- **Body**: `PrescriptionRequest`
- **201 response**: `PrescriptionResponse`
- **400 response**: bad request (validation)

`PrescriptionRequest` fields:

- **orderId**: string (required)
- **customer**: string (required)
- **medication**: string (required)
- **quantity**: number (required)
- **doctor**: string (required)
- **uploadDate**: date string (required)
- **filePath**: string (optional)
- **fileName**: string (optional)
- **aiScore**: number (optional)
- **aiIssues**: string (optional)

### POST `/api/compliance/prescriptions/{id}/approve`

- **Query params**: `approvedBy` (default `"admin"`)
- **200 response**: `PrescriptionResponse`

### POST `/api/compliance/prescriptions/{id}/reject`

- **Query params**: `rejectedBy` (default `"admin"`)
- **Body**: `RejectionRequest` (`{ "reason": "..." }`)
- **200 response**: `PrescriptionResponse`

### POST `/api/compliance/prescriptions/auto-approve`

- **Query params**: `threshold` (default `90`)
- **200 response**: `{ count: number, message: string }`

### GET `/api/compliance/prescriptions/summary`

- **200 response**: `PrescriptionService.PrescriptionSummaryResponse`

Response shape:

```json
{
  "pendingCount": 0,
  "approvedCount": 0,
  "rejectedCount": 0,
  "totalCount": 0
}
```

`PrescriptionResponse` fields:

- **id**: number
- **orderId**: string
- **customer**: string
- **medication**: string
- **quantity**: number
- **doctor**: string
- **uploadDate**: date string
- **status**: `PrescriptionStatus`
- **autoValidation**: `{ score: number, issues: string[] }`

---

## Reports (`/api/reports`)

### POST `/api/reports/generate`

Generate either an inventory valuation report or a low stock report. Depending on `format`, this endpoint returns either:

- **A file download** (when format is `pdf`, `xlsx`, or `csv`)
- **Or JSON** (if file generation is not triggered/added; current code generates files for those 3 formats)

- **Body**: `ReportRequest`
- **Validations performed by controller**
  - **reportType** must be `inventory-valuation` or `low-stock`
  - **startDate** must be `<= endDate`
  - **format** must be `pdf | xlsx | csv`

`ReportRequest` fields:

- **reportType**: `"inventory-valuation" | "low-stock"`
- **startDate**: date string
- **endDate**: date string
- **format**: `"pdf" | "xlsx" | "csv"`

Example (CSV download):

```bash
curl -s -X POST "http://localhost:8080/api/reports/generate" \
  -H "Content-Type: application/json" \
  -d '{
    "reportType": "inventory-valuation",
    "startDate": "2026-01-01",
    "endDate": "2026-01-11",
    "format": "csv"
  }' \
  -o report.csv
```

### GET `/api/reports/recent`

Get a list of recent reports (metadata).

- **200 response**: `RecentReportResponse[]`

`RecentReportResponse` fields:

- **id**: number
- **reportName**: string
- **reportType**: string
- **generatedDate**: date string
- **format**: string
- **size**: string
- **downloadUrl**: string

### GET `/api/reports/download/{reportId}`

Not implemented.

- **501 response**: `{ "message": "Report download not yet implemented. Reports are generated on-demand." }`

---

## Power BI (`/api/powerbi`)

> Note: This controller is explicitly documented in-code as a **skeleton** implementation.

### GET `/api/powerbi/token`

Get an embed token for a Power BI report.

- **Query params**
  - **reportId**: string (required)
  - **workspaceId**: string (required)
- **200 response**:
  - `{ accessToken: string, tokenType: "Bearer", expiresIn: number }`
- **400 response**: missing required query param

Example:

```bash
curl -s "http://localhost:8080/api/powerbi/token?reportId=YOUR_REPORT_ID&workspaceId=YOUR_WORKSPACE_ID"
```

### GET `/api/powerbi/config`

Get basic Power BI config used by the service.

- **200 response**: `{ workspaceId: string, clientId: string, tenantId: string }`

