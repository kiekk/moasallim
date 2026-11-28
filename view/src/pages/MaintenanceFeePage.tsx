import React, { useState } from 'react';
import { Navigate } from 'react-router-dom';
import { LineChart, Line, XAxis, YAxis, Tooltip, Legend, ResponsiveContainer } from 'recharts';
import Header from '@/components/common/Header';
import { useBudgetBookContext } from '@/contexts/BudgetBookContext';
import { useMaintenanceFees, useCreateMaintenanceFee, useUpdateMaintenanceFee, useDeleteMaintenanceFee, useUploadAttachment, useDeleteAttachment } from '@/hooks/useMaintenanceFees';
import { useUtilityBills, useCreateUtilityBill, useUpdateUtilityBill, useDeleteUtilityBill } from '@/hooks/useUtilityBills';
import type { MaintenanceFeeResponse, MaintenanceFeeCreateRequest, MaintenanceFeeUpdateRequest } from '@/types/maintenanceFee';
import type { UtilityBillResponse, UtilityBillType } from '@/types/utilityBill';

const MONTHS = ['1월', '2월', '3월', '4월', '5월', '6월', '7월', '8월', '9월', '10월', '11월', '12월'];

const UTILITY_TYPE_LABEL: Record<string, string> = {
  ELECTRICITY: '전기',
  GAS: '가스',
  WATER: '수도',
};

const UTILITY_TYPES: UtilityBillType[] = ['ELECTRICITY', 'GAS', 'WATER'];

const formatWon = (v: number) => {
  if (v >= 10000) return `${(v / 10000).toFixed(0)}만`;
  if (v >= 1000) return `${(v / 1000).toFixed(0)}천`;
  return String(v);
};

export default function MaintenanceFeePage() {
  const { currentBookId } = useBudgetBookContext();
  const now = new Date();
  const [year, setYear] = useState(now.getFullYear());

  // Maintenance fee state
  const [selectedFee, setSelectedFee] = useState<MaintenanceFeeResponse | null>(null);
  const [isFeeFormOpen, setIsFeeFormOpen] = useState(false);
  const [editFeeMonth, setEditFeeMonth] = useState<number | null>(null);
  const [feeFormData, setFeeFormData] = useState({ amount: '', paidDate: '', notes: '' });

  // Utility bill state (한번에 3개 등록)
  const [isBillFormOpen, setIsBillFormOpen] = useState(false);
  const [editBillMonth, setEditBillMonth] = useState<number | null>(null);
  const [editingBills, setEditingBills] = useState<Map<string, UtilityBillResponse>>(new Map());
  const [billFormData, setBillFormData] = useState({ electricity: '', gas: '', water: '', notes: '' });

  const bookId = currentBookId;
  const { data: fees } = useMaintenanceFees(bookId, year);
  const createFee = useCreateMaintenanceFee(bookId);
  const updateFee = useUpdateMaintenanceFee(bookId);
  const deleteFee = useDeleteMaintenanceFee(bookId);
  const uploadAtt = useUploadAttachment(bookId);
  const deleteAtt = useDeleteAttachment(bookId);

  const { data: bills } = useUtilityBills(bookId, year);
  const createBill = useCreateUtilityBill(bookId);
  const updateBill = useUpdateUtilityBill(bookId);
  const deleteBill = useDeleteUtilityBill(bookId);

  if (!bookId) return <Navigate to="/books" replace />;

  const feeByMonth = new Map<number, MaintenanceFeeResponse>();
  fees?.forEach((f) => feeByMonth.set(f.month, f));

  const billsByMonth = new Map<number, Map<string, UtilityBillResponse>>();
  bills?.forEach((b) => {
    if (!billsByMonth.has(b.month)) billsByMonth.set(b.month, new Map());
    billsByMonth.get(b.month)!.set(b.type, b);
  });

  // Chart data
  const chartData = MONTHS.map((label, idx) => {
    const m = idx + 1;
    const fee = feeByMonth.get(m);
    const monthBills = billsByMonth.get(m);
    const elec = monthBills?.get('ELECTRICITY')?.amount ?? null;
    const gas = monthBills?.get('GAS')?.amount ?? null;
    const water = monthBills?.get('WATER')?.amount ?? null;
    const utilityTotal = (elec ?? 0) + (gas ?? 0) + (water ?? 0);
    return {
      month: label,
      관리비: fee?.amount ?? null,
      총공과금: elec || gas || water ? utilityTotal : null,
      전기: elec,
      가스: gas,
      수도: water,
    };
  });

  // Maintenance fee handlers
  const openFeeCreate = (month: number) => {
    setEditFeeMonth(month);
    setSelectedFee(null);
    setFeeFormData({ amount: '', paidDate: '', notes: '' });
    setIsFeeFormOpen(true);
  };

  const openFeeEdit = (fee: MaintenanceFeeResponse) => {
    setEditFeeMonth(fee.month);
    setSelectedFee(fee);
    setFeeFormData({ amount: fee.amount.toString(), paidDate: fee.paidDate || '', notes: fee.notes || '' });
    setIsFeeFormOpen(true);
  };

  const handleFeeSubmit = () => {
    const amount = Number(feeFormData.amount);
    if (!amount || !editFeeMonth) return;
    if (selectedFee) {
      const req: MaintenanceFeeUpdateRequest = { amount, paidDate: feeFormData.paidDate || undefined, notes: feeFormData.notes || undefined };
      updateFee.mutate({ feeId: selectedFee.id, req }, { onSuccess: () => setIsFeeFormOpen(false) });
    } else {
      const req: MaintenanceFeeCreateRequest = { year, month: editFeeMonth, amount, paidDate: feeFormData.paidDate || undefined, notes: feeFormData.notes || undefined };
      createFee.mutate(req, { onSuccess: () => setIsFeeFormOpen(false) });
    }
  };

  const handleFeeDelete = (feeId: number) => {
    if (window.confirm('삭제하시겠습니까?')) deleteFee.mutate(feeId);
  };

  const handleFileUpload = (feeId: number, e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (file) uploadAtt.mutate({ feeId, file });
  };

  const handleDeleteAttachment = (feeId: number, attachmentId: number) => {
    if (window.confirm('첨부파일을 삭제하시겠습니까?')) deleteAtt.mutate({ feeId, attachmentId });
  };

  // Utility bill handlers — 전기/가스/수도 한번에 등록
  const openBillForm = (month: number) => {
    setEditBillMonth(month);
    const existing = billsByMonth.get(month) ?? new Map();
    setEditingBills(existing);
    setBillFormData({
      electricity: existing.get('ELECTRICITY')?.amount.toString() || '',
      gas: existing.get('GAS')?.amount.toString() || '',
      water: existing.get('WATER')?.amount.toString() || '',
      notes: existing.get('ELECTRICITY')?.notes || existing.get('GAS')?.notes || existing.get('WATER')?.notes || '',
    });
    setIsBillFormOpen(true);
  };

  const handleBillSubmit = async () => {
    if (!editBillMonth) return;
    const entries: { type: UtilityBillType; amount: number; key: string }[] = [
      { type: 'ELECTRICITY', amount: Number(billFormData.electricity), key: 'ELECTRICITY' },
      { type: 'GAS', amount: Number(billFormData.gas), key: 'GAS' },
      { type: 'WATER', amount: Number(billFormData.water), key: 'WATER' },
    ];

    for (const entry of entries) {
      const existing = editingBills.get(entry.key);
      if (entry.amount > 0) {
        if (existing) {
          updateBill.mutate({ billId: existing.id, req: { amount: entry.amount, notes: billFormData.notes || undefined } });
        } else {
          createBill.mutate({ year, month: editBillMonth, type: entry.type, amount: entry.amount, notes: billFormData.notes || undefined });
        }
      } else if (existing) {
        deleteBill.mutate(existing.id);
      }
    }
    setIsBillFormOpen(false);
  };

  const handleBillDelete = (billId: number) => {
    if (window.confirm('삭제하시겠습니까?')) deleteBill.mutate(billId);
  };

  return (
    <div className="min-h-screen bg-slate-50 text-slate-900 pb-20 md:pb-0">
      <Header />
      <main className="max-w-4xl mx-auto px-4 py-8">
        <div className="flex items-center justify-between mb-8">
          <h2 className="text-2xl font-bold">관리비 납입 내역</h2>
          <div className="flex items-center gap-3">
            <button onClick={() => setYear(y => y - 1)} className="p-2 hover:bg-slate-200 rounded-xl">
              <svg xmlns="http://www.w3.org/2000/svg" className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 19l-7-7 7-7" /></svg>
            </button>
            <span className="text-lg font-bold min-w-[80px] text-center">{year}년</span>
            <button onClick={() => setYear(y => y + 1)} className="p-2 hover:bg-slate-200 rounded-xl">
              <svg xmlns="http://www.w3.org/2000/svg" className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 5l7 7-7 7" /></svg>
            </button>
          </div>
        </div>

        {/* Monthly trend chart */}
        <div className="bg-white rounded-2xl border border-slate-100 shadow-sm p-5 mb-8">
          <h3 className="text-sm font-bold text-slate-700 mb-4">월별 관리비/공과금 추이</h3>
          <ResponsiveContainer width="100%" height={240}>
            <LineChart data={chartData} margin={{ top: 4, right: 16, left: 8, bottom: 0 }}>
              <XAxis dataKey="month" tick={{ fontSize: 11 }} />
              <YAxis tick={{ fontSize: 11 }} tickFormatter={formatWon} unit="원" />
              <Tooltip formatter={(value: number) => `₩${value.toLocaleString()}`} />
              <Legend wrapperStyle={{ fontSize: 12 }} />
              <Line type="monotone" dataKey="관리비" stroke="#3b82f6" strokeWidth={2} dot={false} connectNulls />
              <Line type="monotone" dataKey="총공과금" stroke="#8b5cf6" strokeWidth={2} strokeDasharray="5 3" dot={false} connectNulls />
              <Line type="monotone" dataKey="전기" stroke="#f59e0b" strokeWidth={1.5} dot={false} connectNulls />
              <Line type="monotone" dataKey="가스" stroke="#f97316" strokeWidth={1.5} dot={false} connectNulls />
              <Line type="monotone" dataKey="수도" stroke="#06b6d4" strokeWidth={1.5} dot={false} connectNulls />
            </LineChart>
          </ResponsiveContainer>
        </div>

        {/* Maintenance fee 12-month grid */}
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4 mb-10">
          {MONTHS.map((label, idx) => {
            const m = idx + 1;
            const fee = feeByMonth.get(m);
            return (
              <div key={m} className="bg-white rounded-2xl border border-slate-100 shadow-sm p-5">
                <div className="flex items-center justify-between mb-3">
                  <h3 className="font-bold text-slate-700">{label}</h3>
                  {fee ? (
                    <span className="text-xs font-medium px-2 py-1 bg-emerald-50 text-emerald-600 rounded-lg">납부완료</span>
                  ) : (
                    <span className="text-xs font-medium px-2 py-1 bg-slate-50 text-slate-400 rounded-lg">미납</span>
                  )}
                </div>
                {fee ? (
                  <div>
                    <p className="text-xl font-black text-slate-900 mb-1">₩{fee.amount.toLocaleString()}</p>
                    {fee.paidDate && <p className="text-xs text-slate-400">납부일: {fee.paidDate}</p>}
                    {fee.notes && <p className="text-xs text-slate-500 mt-1">{fee.notes}</p>}

                    {fee.attachments.length > 0 && (
                      <div className="mt-3 space-y-1">
                        {fee.attachments.map(att => (
                          <div key={att.id} className="flex items-center justify-between text-xs bg-slate-50 rounded-lg px-3 py-2">
                            <a href={att.fileUrl} target="_blank" rel="noopener noreferrer" className="text-blue-600 hover:underline truncate max-w-[150px]">{att.fileName}</a>
                            <button onClick={() => handleDeleteAttachment(fee.id, att.id)} className="text-red-400 hover:text-red-600 ml-2" title="삭제"><svg xmlns="http://www.w3.org/2000/svg" className="h-3.5 w-3.5" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" /></svg></button>
                          </div>
                        ))}
                      </div>
                    )}

                    <div className="mt-3 flex gap-1.5">
                      <button onClick={() => openFeeEdit(fee)} className="p-1.5 text-blue-500 hover:bg-blue-50 rounded-lg transition-colors" title="수정">
                        <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15.232 5.232l3.536 3.536m-2.036-5.036a2.5 2.5 0 113.536 3.536L6.5 21.036H3v-3.572L16.732 3.732z" /></svg>
                      </button>
                      <button onClick={() => handleFeeDelete(fee.id)} className="p-1.5 text-red-400 hover:bg-red-50 rounded-lg transition-colors" title="삭제">
                        <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" /></svg>
                      </button>
                      <label className="p-1.5 text-slate-400 hover:bg-slate-100 rounded-lg transition-colors cursor-pointer" title="파일첨부">
                        <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15.172 7l-6.586 6.586a2 2 0 102.828 2.828l6.414-6.586a4 4 0 00-5.656-5.656l-6.415 6.585a6 6 0 108.486 8.486L20.5 13" /></svg>
                        <input type="file" className="hidden" accept="image/*,.pdf" onChange={(e) => handleFileUpload(fee.id, e)} />
                      </label>
                    </div>
                  </div>
                ) : (
                  <button onClick={() => openFeeCreate(m)} className="w-full mt-2 py-2 border-2 border-dashed border-slate-200 rounded-xl text-sm text-slate-400 hover:border-blue-400 hover:text-blue-500 transition-colors">
                    + 등록
                  </button>
                )}
              </div>
            );
          })}
        </div>

        {/* Utility bills section */}
        <h2 className="text-xl font-bold mb-4">공과금 내역</h2>
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
          {MONTHS.map((label, idx) => {
            const m = idx + 1;
            const monthBills = billsByMonth.get(m);
            const total = UTILITY_TYPES.reduce((sum, t) => sum + (monthBills?.get(t)?.amount ?? 0), 0);
            return (
              <div key={m} className="bg-white rounded-2xl border border-slate-100 shadow-sm p-5">
                <div className="flex items-center justify-between mb-3">
                  <h3 className="font-bold text-slate-700">{label}</h3>
                  <button onClick={() => openBillForm(m)} className="text-xs text-blue-600 hover:text-blue-700 font-medium px-2 py-1 bg-blue-50 rounded-lg">
                    {monthBills?.size ? '수정' : '+ 등록'}
                  </button>
                </div>

                {total > 0 && (
                  <p className="text-lg font-black text-slate-900 mb-2">₩{total.toLocaleString()}</p>
                )}

                {UTILITY_TYPES.map((type) => {
                  const bill = monthBills?.get(type);
                  return (
                    <div key={type} className="flex items-center justify-between py-1.5 border-b border-slate-50 last:border-0">
                      <span className="text-xs text-slate-500 w-8">{UTILITY_TYPE_LABEL[type]}</span>
                      {bill ? (
                        <span className="text-sm font-bold text-slate-800">₩{bill.amount.toLocaleString()}</span>
                      ) : (
                        <span className="text-xs text-slate-300">-</span>
                      )}
                    </div>
                  );
                })}
              </div>
            );
          })}
        </div>
      </main>

      {/* Maintenance fee modal */}
      {isFeeFormOpen && (
        <div className="fixed inset-0 bg-black/40 z-50 flex items-center justify-center p-4" onClick={() => setIsFeeFormOpen(false)}>
          <div className="bg-white rounded-3xl shadow-2xl w-full max-w-md p-6" onClick={e => e.stopPropagation()}>
            <h3 className="text-lg font-bold mb-4">{selectedFee ? '관리비 수정' : `${year}년 ${editFeeMonth}월 관리비 등록`}</h3>
            <div className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">금액 (원)</label>
                <input type="number" value={feeFormData.amount} onChange={e => setFeeFormData(p => ({...p, amount: e.target.value}))} className="w-full px-4 py-3 border border-slate-200 rounded-xl text-sm focus:outline-none focus:ring-2 focus:ring-blue-500" placeholder="0" />
              </div>
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">납부일</label>
                <input type="date" value={feeFormData.paidDate} onChange={e => setFeeFormData(p => ({...p, paidDate: e.target.value}))} className="w-full px-4 py-3 border border-slate-200 rounded-xl text-sm focus:outline-none focus:ring-2 focus:ring-blue-500" />
              </div>
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">메모</label>
                <input type="text" value={feeFormData.notes} onChange={e => setFeeFormData(p => ({...p, notes: e.target.value}))} className="w-full px-4 py-3 border border-slate-200 rounded-xl text-sm focus:outline-none focus:ring-2 focus:ring-blue-500" placeholder="메모를 입력하세요" />
              </div>
            </div>
            <div className="flex gap-2 mt-6">
              <button onClick={handleFeeSubmit} disabled={createFee.isPending || updateFee.isPending} className="flex-1 bg-blue-600 text-white py-3 rounded-xl font-medium hover:bg-blue-700 disabled:opacity-50">
                {createFee.isPending || updateFee.isPending ? '저장 중...' : '저장'}
              </button>
              <button onClick={() => setIsFeeFormOpen(false)} className="flex-1 bg-slate-100 text-slate-700 py-3 rounded-xl font-medium hover:bg-slate-200">취소</button>
            </div>
          </div>
        </div>
      )}

      {/* Utility bill modal — 전기/가스/수도 한번에 */}
      {isBillFormOpen && (
        <div className="fixed inset-0 bg-black/40 z-50 flex items-center justify-center p-4" onClick={() => setIsBillFormOpen(false)}>
          <div className="bg-white rounded-3xl shadow-2xl w-full max-w-md p-6" onClick={e => e.stopPropagation()}>
            <h3 className="text-lg font-bold mb-4">{`${year}년 ${editBillMonth}월 공과금`}</h3>
            <div className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">전기 (원)</label>
                <input type="number" value={billFormData.electricity} onChange={e => setBillFormData(p => ({...p, electricity: e.target.value}))} className="w-full px-4 py-3 border border-slate-200 rounded-xl text-sm focus:outline-none focus:ring-2 focus:ring-blue-500" placeholder="0" />
              </div>
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">가스 (원)</label>
                <input type="number" value={billFormData.gas} onChange={e => setBillFormData(p => ({...p, gas: e.target.value}))} className="w-full px-4 py-3 border border-slate-200 rounded-xl text-sm focus:outline-none focus:ring-2 focus:ring-blue-500" placeholder="0" />
              </div>
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">수도 (원)</label>
                <input type="number" value={billFormData.water} onChange={e => setBillFormData(p => ({...p, water: e.target.value}))} className="w-full px-4 py-3 border border-slate-200 rounded-xl text-sm focus:outline-none focus:ring-2 focus:ring-blue-500" placeholder="0" />
              </div>
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">메모</label>
                <input type="text" value={billFormData.notes} onChange={e => setBillFormData(p => ({...p, notes: e.target.value}))} className="w-full px-4 py-3 border border-slate-200 rounded-xl text-sm focus:outline-none focus:ring-2 focus:ring-blue-500" placeholder="메모를 입력하세요" />
              </div>
            </div>
            <div className="flex gap-2 mt-6">
              <button onClick={handleBillSubmit} className="flex-1 bg-blue-600 text-white py-3 rounded-xl font-medium hover:bg-blue-700 disabled:opacity-50">
                저장
              </button>
              <button onClick={() => setIsBillFormOpen(false)} className="flex-1 bg-slate-100 text-slate-700 py-3 rounded-xl font-medium hover:bg-slate-200">취소</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
