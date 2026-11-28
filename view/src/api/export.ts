import client from './client';

export function exportTransactionsCsv(bookId: number, year: number, month?: number) {
  return client.get(`/budget-books/${bookId}/export/transactions`, {
    params: { year, month },
    responseType: 'blob',
  }).then((r) => {
    const url = URL.createObjectURL(r.data);
    const a = document.createElement('a');
    a.href = url;
    a.download = month ? `transactions_${year}_${month}.csv` : `transactions_${year}.csv`;
    a.click();
    URL.revokeObjectURL(url);
  });
}

export function exportMaintenanceFeesCsv(bookId: number, year: number) {
  return client.get(`/budget-books/${bookId}/export/maintenance-fees`, {
    params: { year },
    responseType: 'blob',
  }).then((r) => {
    const url = URL.createObjectURL(r.data);
    const a = document.createElement('a');
    a.href = url;
    a.download = `maintenance_fees_${year}.csv`;
    a.click();
    URL.revokeObjectURL(url);
  });
}
