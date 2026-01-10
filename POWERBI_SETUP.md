# Power BI Integration Setup Guide

This guide explains how to integrate Power BI reports and dashboards into the Drug Management System.

## Overview

The Power BI integration allows you to embed interactive Power BI reports directly into your application. This provides powerful data visualization and analytics capabilities.

## Prerequisites

1. **Power BI Pro or Premium License** - Required to embed reports
2. **Azure AD Tenant** - For authentication
3. **Power BI Workspace** - Contains the reports you want to embed
4. **Azure AD App Registration** - For authentication

## Frontend Configuration

### Option 1: Manual Configuration (Current Implementation)

1. Navigate to **Reports & Analytics → Power BI Analytics** in the application
2. Click **Configure** button
3. Enter the following information:
   - **Workspace ID**: Found in Power BI Service → Workspace → Settings
   - **Report ID**: Found in Power BI Service → Report → File → Embed report
   - **Embed URL**: Found in Power BI Service → Report → File → Embed report
4. Click **Save Configuration**

### Option 2: Environment Variables (Recommended for Production)

Create a `.env` file in the frontend directory:

```env
VITE_POWERBI_WORKSPACE_ID=your-workspace-id
VITE_POWERBI_REPORT_ID=your-report-id
VITE_POWERBI_EMBED_URL=https://app.powerbi.com/reportEmbed?config=...
```

## How to Get Power BI Credentials

### Step 1: Get Workspace ID

1. Log in to [Power BI Service](https://app.powerbi.com)
2. Navigate to your workspace
3. Click on **...** (More options) → **Workspace access**
4. Scroll down to find **Workspace ID** (GUID format)

### Step 2: Get Report ID and Embed URL

1. Open the report you want to embed in Power BI Service
2. Click **File → Embed report → Website or portal**
3. Copy the following:
   - **Report ID**: The GUID in the embed code
   - **Embed URL**: The URL that starts with `https://app.powerbi.com/reportEmbed`

Example Embed URL format:
```
https://app.powerbi.com/reportEmbed?reportId={reportId}&groupId={workspaceId}&config=...
```

## Backend Configuration (Optional - For Token Generation)

If you want to generate embed tokens server-side (recommended for production), you need to configure Azure AD authentication.

### Step 1: Create Azure AD App Registration

1. Go to [Azure Portal](https://portal.azure.com)
2. Navigate to **Azure Active Directory → App registrations**
3. Click **New registration**
4. Enter a name (e.g., "Drug Management Power BI")
5. Select **Accounts in this organizational directory only**
6. Click **Register**
7. Note down the **Application (client) ID** and **Directory (tenant) ID**

### Step 2: Create Client Secret

1. In your app registration, go to **Certificates & secrets**
2. Click **New client secret**
3. Add a description and set expiration
4. Click **Add**
5. **Copy the secret value immediately** (it won't be shown again)

### Step 3: Grant Power BI Permissions

1. In your app registration, go to **API permissions**
2. Click **Add a permission**
3. Select **Power BI Service**
4. Choose **Delegated permissions** or **Application permissions**:
   - For user authentication: Use **Delegated permissions** (Dataset.Read.All, Report.Read.All)
   - For service principal: Use **Application permissions** (Dataset.Read.All, Report.Read.All)
5. Click **Add permissions**
6. Click **Grant admin consent** (requires admin rights)

### Step 4: Add Service Principal to Power BI Workspace (For Service Principal Auth)

1. In Power BI Service, navigate to your workspace
2. Click **...** (More options) → **Workspace access**
3. Click **Add people or groups**
4. Enter your **Application (client) ID**
5. Select role: **Admin** or **Member**
6. Click **Add**

### Step 5: Configure Backend

Add the following to `backend/src/main/resources/application.properties`:

```properties
# Power BI Configuration
powerbi.tenant.id=${POWERBI_TENANT_ID:}
powerbi.client.id=${POWERBI_CLIENT_ID:}
powerbi.client.secret=${POWERBI_CLIENT_SECRET:}
powerbi.workspace.id=${POWERBI_WORKSPACE_ID:}
```

Or set as environment variables:
```bash
export POWERBI_TENANT_ID=your-tenant-id
export POWERBI_CLIENT_ID=your-client-id
export POWERBI_CLIENT_SECRET=your-client-secret
export POWERBI_WORKSPACE_ID=your-workspace-id
```

### Step 6: Add Dependencies (For Full Backend Integration)

Add to `backend/pom.xml`:

```xml
<!-- Microsoft Authentication Library -->
<dependency>
    <groupId>com.microsoft.azure</groupId>
    <artifactId>msal4j</artifactId>
    <version>1.13.3</version>
</dependency>

<!-- Power BI REST API Client (optional) -->
<dependency>
    <groupId>com.microsoft.powerbi</groupId>
    <artifactId>powerbi-client</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Step 7: Implement Token Generation

Update `PowerBIService.java` to implement actual token generation using MSAL. See the TODO comments in the service file for implementation details.

## Authentication Methods

### Method 1: User-Owned Data (Current - Manual Token)

- Users authenticate directly with Power BI
- Token is obtained from Power BI Service
- Users must have access to the report
- **Limitation**: Token expires and must be refreshed manually

### Method 2: App-Owned Data (Recommended for Production)

- Uses Service Principal authentication
- Token generated server-side via Azure AD
- No user interaction required
- **Requires**: Backend implementation with MSAL

## Testing the Integration

1. Start the backend: `cd backend && mvnw.cmd quarkus:dev`
2. Start the frontend: `cd frontend && npm run dev`
3. Navigate to `http://localhost:5173/reports/powerbi`
4. Configure your Power BI credentials
5. The report should load in the embedded container

## Troubleshooting

### Report Not Loading

- **Check credentials**: Verify Workspace ID, Report ID, and Embed URL are correct
- **Check permissions**: Ensure your user/service principal has access to the report
- **Check browser console**: Look for authentication or network errors
- **Check token expiration**: Tokens expire after 1 hour; refresh if needed

### Authentication Errors

- **401 Unauthorized**: Invalid or expired token
- **403 Forbidden**: User/service principal doesn't have access to the report
- **404 Not Found**: Invalid Report ID or Workspace ID

### CORS Errors

- Ensure Power BI embed URL includes your domain in allowed origins
- Check `application.properties` CORS configuration

## Security Considerations

1. **Never expose client secrets** in frontend code
2. **Use HTTPS** in production
3. **Implement token refresh** mechanism
4. **Use Row-Level Security (RLS)** in Power BI for data filtering
5. **Implement proper authentication** on your backend API

## Resources

- [Power BI Embedded Documentation](https://docs.microsoft.com/en-us/power-bi/developer/embedded/)
- [Power BI REST API Reference](https://docs.microsoft.com/en-us/rest/api/power-bi/)
- [Azure AD Authentication](https://docs.microsoft.com/en-us/azure/active-directory/develop/)
- [Power BI JavaScript SDK](https://github.com/microsoft/PowerBI-JavaScript)

## Next Steps

1. ✅ Frontend integration complete
2. ⏳ Configure Azure AD app registration
3. ⏳ Implement backend token generation
4. ⏳ Add Row-Level Security (RLS) to Power BI reports
5. ⏳ Implement token refresh mechanism
6. ⏳ Add multiple report selection
7. ⏳ Add dashboard embedding support
