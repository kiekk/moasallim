export function formatCurrency(amount: number): string {
  return `₩${amount.toLocaleString()}`;
}

export function formatDate(dateStr: string): string {
  return dateStr;
}
