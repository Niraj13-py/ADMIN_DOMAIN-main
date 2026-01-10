import api from './api';

export interface AutoValidation {
  score: number;
  issues: string[];
}

export interface Prescription {
  id: number;
  orderId: string;
  customer: string;
  medication: string;
  quantity: number;
  doctor: string;
  uploadDate: string;
  status: 'PENDING' | 'APPROVED' | 'AUTO_APPROVED' | 'REJECTED';
  autoValidation: AutoValidation;
}

export interface PrescriptionRequest {
  orderId: string;
  customer: string;
  medication: string;
  quantity: number;
  doctor: string;
  uploadDate: string;
  filePath?: string;
  fileName?: string;
  aiScore?: number;
  aiIssues?: string;
}

export interface PrescriptionSummary {
  pendingCount: number;
  approvedCount: number;
  rejectedCount: number;
  totalCount: number;
}

export interface RejectionRequest {
  reason: string;
}

export interface AutoApproveResponse {
  count: number;
  message: string;
}

// Map backend status to frontend display status
const mapStatusToDisplay = (status: string): string => {
  const statusMap: Record<string, string> = {
    'PENDING': 'Pending',
    'APPROVED': 'Approved',
    'AUTO_APPROVED': 'Auto-Approved',
    'REJECTED': 'Rejected'
  };
  return statusMap[status] || status;
};

// Map frontend display status to backend status
const mapDisplayToStatus = (displayStatus: string): string => {
  const reverseMap: Record<string, string> = {
    'Pending': 'PENDING',
    'Approved': 'APPROVED',
    'Auto-Approved': 'AUTO_APPROVED',
    'Rejected': 'REJECTED'
  };
  return reverseMap[displayStatus] || displayStatus;
};

export const prescriptionService = {
  getAllPrescriptions: async (): Promise<Prescription[]> => {
    const response = await api.get<Prescription[]>('/compliance/prescriptions');
    return response.data;
  },

  getPrescriptionById: async (id: number): Promise<Prescription> => {
    const response = await api.get<Prescription>(`/compliance/prescriptions/${id}`);
    return response.data;
  },

  getPrescriptionByOrderId: async (orderId: string): Promise<Prescription> => {
    const response = await api.get<Prescription>(`/compliance/prescriptions/order/${orderId}`);
    return response.data;
  },

  createPrescription: async (prescription: PrescriptionRequest): Promise<Prescription> => {
    const response = await api.post<Prescription>('/compliance/prescriptions', prescription);
    return response.data;
  },

  approvePrescription: async (id: number, approvedBy?: string): Promise<Prescription> => {
    const response = await api.post<Prescription>(
      `/compliance/prescriptions/${id}/approve?approvedBy=${approvedBy || 'admin'}`
    );
    return response.data;
  },

  rejectPrescription: async (id: number, reason: string, rejectedBy?: string): Promise<Prescription> => {
    const response = await api.post<Prescription>(
      `/compliance/prescriptions/${id}/reject?rejectedBy=${rejectedBy || 'admin'}`,
      { reason: reason }
    );
    return response.data;
  },

  autoApprovePrescriptions: async (threshold: number = 90): Promise<AutoApproveResponse> => {
    const response = await api.post<AutoApproveResponse>(
      `/compliance/prescriptions/auto-approve?threshold=${threshold}`
    );
    return response.data;
  },

  getSummary: async (): Promise<PrescriptionSummary> => {
    const response = await api.get<PrescriptionSummary>('/compliance/prescriptions/summary');
    return response.data;
  },

  // Helper functions for status mapping
  mapStatusToDisplay,
  mapDisplayToStatus
};
