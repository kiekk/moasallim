import client from './client';
import type { MaintenanceFeeResponse, MaintenanceFeeCreateRequest, MaintenanceFeeUpdateRequest, AttachmentResponse } from '@/types/maintenanceFee';

export function getMaintenanceFees(bookId: number, year: number) {
  return client
    .get<MaintenanceFeeResponse[]>(`/budget-books/${bookId}/maintenance-fees`, { params: { year } })
    .then((r) => r.data);
}

export function getMaintenanceFee(bookId: number, feeId: number) {
  return client
    .get<MaintenanceFeeResponse>(`/budget-books/${bookId}/maintenance-fees/${feeId}`)
    .then((r) => r.data);
}

export function createMaintenanceFee(bookId: number, req: MaintenanceFeeCreateRequest) {
  return client
    .post<MaintenanceFeeResponse>(`/budget-books/${bookId}/maintenance-fees`, req)
    .then((r) => r.data);
}

export function updateMaintenanceFee(bookId: number, feeId: number, req: MaintenanceFeeUpdateRequest) {
  return client
    .patch<MaintenanceFeeResponse>(`/budget-books/${bookId}/maintenance-fees/${feeId}`, req)
    .then((r) => r.data);
}

export function deleteMaintenanceFee(bookId: number, feeId: number) {
  return client.delete(`/budget-books/${bookId}/maintenance-fees/${feeId}`);
}

export function uploadAttachment(bookId: number, feeId: number, file: File) {
  const formData = new FormData();
  formData.append('file', file);
  return client
    .post<AttachmentResponse>(`/budget-books/${bookId}/maintenance-fees/${feeId}/attachments`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    })
    .then((r) => r.data);
}

export function deleteAttachment(bookId: number, feeId: number, attachmentId: number) {
  return client.delete(`/budget-books/${bookId}/maintenance-fees/${feeId}/attachments/${attachmentId}`);
}
