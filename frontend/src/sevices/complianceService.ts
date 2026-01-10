import api from './api';

export interface AutoValidation {
  score: number;
  issues: string[];
}

export interface RegulatoryDocument {
  id: number;
  company: string;
  docType: string;
  uploadDate: string;
  expiryDate: string;
  status: 'PENDING_REVIEW' | 'VERIFIED' | 'AUTO_VERIFIED' | 'EXPIRING_SOON' | 'REJECTED';
  fileType: string;
  autoValidation: AutoValidation;
}

export interface RegulatoryDocumentRequest {
  company: string;
  docType: string;
  uploadDate: string;
  expiryDate?: string;
  fileType?: string;
  filePath?: string;
  fileName?: string;
  aiScore?: number;
  aiIssues?: string;
}

export interface DocumentSummary {
  pendingCount: number;
  verifiedCount: number;
  expiringCount: number;
  totalCount: number;
}

export interface RejectionRequest {
  reason: string;
}

export interface AutoVerifyResponse {
  count: number;
  message: string;
}

export interface ExpiryCheckResponse {
  count: number;
  alertDays: number;
  message: string;
}

// Map backend status to frontend display status
const mapStatusToDisplay = (status: string): string => {
  const statusMap: Record<string, string> = {
    'PENDING_REVIEW': 'Pending Review',
    'VERIFIED': 'Verified',
    'AUTO_VERIFIED': 'Auto-Verified',
    'EXPIRING_SOON': 'Expiring Soon',
    'REJECTED': 'Rejected'
  };
  return statusMap[status] || status;
};

// Map frontend display status to backend status
const mapDisplayToStatus = (displayStatus: string): string => {
  const reverseMap: Record<string, string> = {
    'Pending Review': 'PENDING_REVIEW',
    'Verified': 'VERIFIED',
    'Auto-Verified': 'AUTO_VERIFIED',
    'Expiring Soon': 'EXPIRING_SOON',
    'Rejected': 'REJECTED'
  };
  return reverseMap[displayStatus] || displayStatus;
};

export const complianceService = {
  getAllDocuments: async (): Promise<RegulatoryDocument[]> => {
    const response = await api.get<RegulatoryDocument[]>('/compliance/documents');
    return response.data;
  },

  getDocumentById: async (id: number): Promise<RegulatoryDocument> => {
    const response = await api.get<RegulatoryDocument>(`/compliance/documents/${id}`);
    return response.data;
  },

  createDocument: async (document: RegulatoryDocumentRequest): Promise<RegulatoryDocument> => {
    const response = await api.post<RegulatoryDocument>('/compliance/documents', document);
    return response.data;
  },

  verifyDocument: async (id: number, verifiedBy?: string): Promise<RegulatoryDocument> => {
    const response = await api.post<RegulatoryDocument>(
      `/compliance/documents/${id}/verify?verifiedBy=${verifiedBy || 'admin'}`
    );
    return response.data;
  },

  rejectDocument: async (id: number, reason: string, rejectedBy?: string): Promise<RegulatoryDocument> => {
    const response = await api.post<RegulatoryDocument>(
      `/compliance/documents/${id}/reject?rejectedBy=${rejectedBy || 'admin'}`,
      { reason: reason }
    );
    return response.data;
  },

  autoVerifyDocuments: async (threshold: number = 85): Promise<AutoVerifyResponse> => {
    const response = await api.post<AutoVerifyResponse>(
      `/compliance/documents/auto-verify?threshold=${threshold}`
    );
    return response.data;
  },

  checkExpiringDocuments: async (alertDays: number = 30): Promise<ExpiryCheckResponse> => {
    const response = await api.post<ExpiryCheckResponse>(
      `/compliance/documents/check-expiry?alertDays=${alertDays}`
    );
    return response.data;
  },

  getSummary: async (): Promise<DocumentSummary> => {
    const response = await api.get<DocumentSummary>('/compliance/documents/summary');
    return response.data;
  },

  // Helper functions for status mapping
  mapStatusToDisplay,
  mapDisplayToStatus
};
