## Frontend services documentation (`frontend/src/sevices/*`)

This frontend uses small “service” modules as a typed wrapper around the backend REST API. Each service is a plain object with async functions that call the shared Axios instance from `sevices/api.ts`.

> Note: The folder is named `sevices` (typo). All import paths in the codebase use that spelling.

### API client (`sevices/api.ts`)

- **Default base URL**: `http://localhost:8080/api`
- **Override via env**: `VITE_API_BASE_URL`
- **Authorization header**: If `localStorage["accessToken"]` exists, the client adds:
  - `Authorization: Bearer <token>`
- **401 behavior**:
  - Clears `accessToken` and `refreshToken` from `localStorage`
  - Redirects to `/login`

### Service-to-backend mapping

Services that match backend controllers in this repo:

- `productService` ↔ `/api/products` (implemented)
- `stockService` ↔ `/api/stock` (implemented)
- `dashboardService` ↔ `/api/dashboard` (implemented)
- `monitoringService` ↔ `/api/monitoring/*` (implemented)
- `reportService` ↔ `/api/reports/*` (implemented)
- `complianceService` ↔ `/api/compliance/documents/*` (implemented)
- `prescriptionService` ↔ `/api/compliance/prescriptions/*` (implemented)

Services that call endpoints **not implemented** in the backend code in this repository:

- `authService` calls `/api/auth/login` and `/api/auth/me` (**no matching backend controller found**)
- `userService` calls `/api/users/*` (**no matching backend controller found**)
- `purchaseOrderService` calls `/api/purchase-orders/*` (**no matching backend controller found**)

If those routes exist, they are expected to be provided by a different backend service or added later.

---

## `productService` (`sevices/productService.ts`)

Exports:

- **Types**: `Product`, `ProductRequest`, `PageResponse<T>`
- **Service**: `productService`

Methods:

- **productService.getAll(params?)**
  - Calls: `GET /products`
  - Params: `{ warehouseId?, search?, page?, size?, sortBy?, direction? }`
- **productService.getById(skuId, warehouseId = "001")**
  - Calls: `GET /products/{skuId}`
- **productService.create(product)**
  - Calls: `POST /products`
- **productService.update(skuId, warehouseId, product)**
  - Calls: `PUT /products/{skuId}?warehouseId=...`
- **productService.delete(skuId, warehouseId = "001")**
  - Calls: `DELETE /products/{skuId}?warehouseId=...`

Usage example:

```ts
import { productService } from "../sevices/productService";

const page = await productService.getAll({ warehouseId: "001", page: 0, size: 20 });
const created = await productService.create({
  skuId: "MED-001",
  warehouseId: "001",
  productName: "Amoxicillin 500mg",
  manufactureName: "Pfizer",
  category: "MEDICATIONS",
  storageType: "AMBIENT",
  price: 12.5,
  dosageForm: "TABLET",
  thresholdQuantity: 200,
});
```

---

## `stockService` (`sevices/stockService.ts`)

Exports:

- **Types**: `Stock`, `StockUpdateRequest`, `PageResponse<T>`
- **Service**: `stockService`

Methods:

- **stockService.getAll(params?)**
  - Calls: `GET /stock`
  - Params: `{ warehouseId?, page?, size? }`
- **stockService.getById(skuId, warehouseId = "001")**
  - Calls: `GET /stock/{skuId}`
- **stockService.getLowStock(warehouseId?, threshold?)**
  - Calls: `GET /stock/low-stock`
- **stockService.update(skuId, warehouseId, stockUpdateRequest)**
  - Calls: `PUT /stock/{skuId}?warehouseId=...`

Usage example:

```ts
import { stockService } from "../sevices/stockService";

const low = await stockService.getLowStock("001", 200);
const updated = await stockService.update("MED-001", "001", {
  warehouseId: "001",
  skuId: "MED-001",
  quantity: 500,
});
```

---

## `dashboardService` (`sevices/dashboardService.ts`)

Exports:

- **Types**: `DashboardData`, `SummaryCards`, `StockItem`, `LowStockAlert`, `ExpiryItem`
- **Service**: `dashboardService`

Method:

- **dashboardService.getDashboard(warehouseId = "001", category?, status?)**
  - Calls: `GET /dashboard`
  - Notes: filters are omitted when passed as `"all"`

Usage example:

```ts
import { dashboardService } from "../sevices/dashboardService";

const dashboard = await dashboardService.getDashboard("001", "MEDICATIONS");
```

---

## `monitoringService` (`sevices/monitoringService.ts`)

Exports:

- **Types**: `StockLevelResponse`, `LowStockAlertResponse`, `ExpiryTrackingResponse`
- **Service**: `monitoringService`

Methods:

- **monitoringService.getStockLevels(warehouseId = "001", category?, status?)**
  - Calls: `GET /monitoring/stock-levels`
  - Notes: filters are omitted when passed as `"all"`
- **monitoringService.getLowStockAlerts(warehouseId = "001", category?)**
  - Calls: `GET /monitoring/low-stock-alerts`
- **monitoringService.getExpiryTracking(warehouseId = "001", category?, daysFilter?)**
  - Calls: `GET /monitoring/expiry-tracking`

---

## `reportService` (`sevices/reportService.ts`)

Exports:

- **Types**: `ReportRequest`, `InventoryValuationReportResponse`, `LowStockReportResponse`, `RecentReportResponse`, plus sub-types
- **Service**: `reportService`

Methods:

- **reportService.generateReport(request)**
  - Calls: `POST /reports/generate`
  - Important: the backend may return a **binary file** for `pdf/xlsx/csv` (the current frontend type assumes JSON).
- **reportService.getRecentReports()**
  - Calls: `GET /reports/recent`

---

## `complianceService` (`sevices/complianceService.ts`)

Exports:

- **Types**: `RegulatoryDocument`, `RegulatoryDocumentRequest`, `DocumentSummary`, `RejectionRequest`, `AutoVerifyResponse`, `ExpiryCheckResponse`
- **Service**: `complianceService`
- **Helpers**: `mapStatusToDisplay(status)`, `mapDisplayToStatus(displayStatus)`

Methods (implemented by backend in this repo):

- `getAllDocuments()` → `GET /compliance/documents`
- `getDocumentById(id)` → `GET /compliance/documents/{id}`
- `createDocument(document)` → `POST /compliance/documents`
- `verifyDocument(id, verifiedBy?)` → `POST /compliance/documents/{id}/verify?verifiedBy=...`
- `rejectDocument(id, reason, rejectedBy?)` → `POST /compliance/documents/{id}/reject?rejectedBy=...` with body `{ reason }`
- `autoVerifyDocuments(threshold = 85)` → `POST /compliance/documents/auto-verify?threshold=...`
- `checkExpiringDocuments(alertDays = 30)` → `POST /compliance/documents/check-expiry?alertDays=...`
- `getSummary()` → `GET /compliance/documents/summary`

---

## `prescriptionService` (`sevices/prescriptionService.ts`)

Exports:

- **Types**: `Prescription`, `PrescriptionRequest`, `PrescriptionSummary`, `RejectionRequest`, `AutoApproveResponse`
- **Service**: `prescriptionService`
- **Helpers**: `mapStatusToDisplay(status)`, `mapDisplayToStatus(displayStatus)`

Methods (implemented by backend in this repo):

- `getAllPrescriptions()` → `GET /compliance/prescriptions`
- `getPrescriptionById(id)` → `GET /compliance/prescriptions/{id}`
- `getPrescriptionByOrderId(orderId)` → `GET /compliance/prescriptions/order/{orderId}`
- `createPrescription(prescription)` → `POST /compliance/prescriptions`
- `approvePrescription(id, approvedBy?)` → `POST /compliance/prescriptions/{id}/approve?approvedBy=...`
- `rejectPrescription(id, reason, rejectedBy?)` → `POST /compliance/prescriptions/{id}/reject?rejectedBy=...` with body `{ reason }`
- `autoApprovePrescriptions(threshold = 90)` → `POST /compliance/prescriptions/auto-approve?threshold=...`
- `getSummary()` → `GET /compliance/prescriptions/summary`

---

## `authService` (`sevices/authService.ts`) — expected API, not implemented here

Exports:

- **Types**: `LoginRequest`, `AuthResponse`, `UserInfo`
- **Service**: `authService`

Methods (frontend expectations):

- `login(credentials)` → `POST /auth/login`
  - Stores `accessToken` and `refreshToken` in `localStorage` on success.
- `logout()` → clears tokens from `localStorage`
- `getCurrentUser()` → `GET /auth/me`
- `isAuthenticated()` → checks `localStorage["accessToken"]`
- `getToken()` → returns `localStorage["accessToken"]`

---

## `userService` (`sevices/userService.ts`) — expected API, not implemented here

Methods (frontend expectations):

- `getAll(params?)` → `GET /users`
- `getPending(params?)` → `GET /users/pending`
- `getById(id)` → `GET /users/{id}`
- `create(user)` → `POST /users`
- `update(id, user)` → `PUT /users/{id}`
- `approve(id)` → `PUT /users/{id}/approve`

---

## `purchaseOrderService` (`sevices/purchaseOrderService.ts`) — expected API, not implemented here

Methods (frontend expectations):

- `getAll(params?)` → `GET /purchase-orders`
- `getPending(params?)` → `GET /purchase-orders/pending`
- `getById(id)` → `GET /purchase-orders/{id}`
- `create(po)` → `POST /purchase-orders`
- `approve(id)` → `PUT /purchase-orders/{id}/approve`
- `reject(id, reason?)` → `PUT /purchase-orders/{id}/reject` (body usage is ambiguous in the current code)

