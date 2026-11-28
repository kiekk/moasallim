export interface AttachmentResponse {
  id: number;
  fileName: string;
  fileUrl: string;
  fileSize: number;
  contentType: string;
  createdAt: string;
}

export interface MaintenanceFeeResponse {
  id: number;
  budgetBookId: number;
  year: number;
  month: number;
  amount: number;
  paidDate: string | null;
  notes: string | null;
  attachments: AttachmentResponse[];
  createdAt: string;
  updatedAt: string;
}

export interface MaintenanceFeeCreateRequest {
  year: number;
  month: number;
  amount: number;
  paidDate?: string;
  notes?: string;
}

export interface MaintenanceFeeUpdateRequest {
  amount: number;
  paidDate?: string;
  notes?: string;
}
