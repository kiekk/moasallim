import { useState } from 'react';
import { Navigate } from 'react-router-dom';
import { LineChart, Line, XAxis, YAxis, Tooltip, ResponsiveContainer } from 'recharts';
import Header from '@/components/common/Header';
import { useBudgetBookContext } from '@/contexts/BudgetBookContext';
import { useFoodWasteRecords, useFoodWasteStats, useFoodWasteYearlyStats, useCreateFoodWaste, useUpdateFoodWaste, useDeleteFoodWaste } from '@/hooks/useFoodWaste';
import type { FoodWasteResponse } from '@/types/foodWaste';
import { todayLocal } from '@/utils/format';

const MONTH_LABELS = ['1월', '2월', '3월', '4월', '5월', '6월', '7월', '8월', '9월', '10월', '11월', '12월'];

export default function FoodWastePage() {
  const { currentBookId } = useBudgetBookContext();
  const now = new Date();
  const [year, setYear] = useState(now.getFullYear());
  const [month, setMonth] = useState(now.getMonth() + 1);
  const [isFormOpen, setIsFormOpen] = useState(false);
  const [editingRecord, setEditingRecord] = useState<FoodWasteResponse | null>(null);

  const bookId = currentBookId;
  const { data: records } = useFoodWasteRecords(bookId, year, month);
  const { data: stats } = useFoodWasteStats(bookId, year, month);
  const { data: yearlyStats } = useFoodWasteYearlyStats(bookId, year);
  const createRecord = useCreateFoodWaste(bookId);
  const updateRecord = useUpdateFoodWaste(bookId);
  const deleteRecord = useDeleteFoodWaste(bookId);

  const [formData, setFormData] = useState({ recordDate: todayLocal(), weight: '', notes: '' });

  if (!bookId) return <Navigate to="/books" replace />;

  // Monthly trend chart data
  const monthlyChartData = MONTH_LABELS.map((label, idx) => {
    const m = idx + 1;
    const monthStat = yearlyStats?.find(s => s.month === m);
    return { month: label, weight: monthStat?.totalWeight ?? null };
  });

  // Monthly average = yearTotal / months with data
  const monthsWithData = yearlyStats?.filter(s => s.totalWeight > 0).length ?? 0;
  const yearTotal = yearlyStats?.reduce((sum, s) => sum + s.totalWeight, 0) ?? 0;
  const monthlyAverage = monthsWithData > 0 ? (yearTotal / monthsWithData).toFixed(2) : '0';

  const handlePrev = () => { if (month === 1) { setYear(y => y - 1); setMonth(12); } else setMonth(m => m - 1); };
  const handleNext = () => { if (month === 12) { setYear(y => y + 1); setMonth(1); } else setMonth(m => m + 1); };

  const openCreate = () => {
    setEditingRecord(null);
    setFormData({ recordDate: todayLocal(), weight: '', notes: '' });
    setIsFormOpen(true);
  };

  const openEdit = (record: FoodWasteResponse) => {
    setEditingRecord(record);
    setFormData({ recordDate: record.recordDate, weight: record.weight.toString(), notes: record.notes || '' });
    setIsFormOpen(true);
  };

  const handleSubmit = () => {
    const weight = Number(formData.weight);
    if (!weight || !formData.recordDate) return;

    if (editingRecord) {
      updateRecord.mutate({ recordId: editingRecord.id, req: { recordDate: formData.recordDate, weight, notes: formData.notes || undefined } }, { onSuccess: () => setIsFormOpen(false) });
    } else {
      createRecord.mutate({ recordDate: formData.recordDate, weight, notes: formData.notes || undefined }, { onSuccess: () => setIsFormOpen(false) });
    }
  };

  const handleDelete = (id: number) => {
    if (window.confirm('삭제하시겠습니까?')) deleteRecord.mutate(id);
  };

  return (
    <div className="min-h-screen bg-slate-50 text-slate-900 pb-20 md:pb-0">
      <Header />
      <main className="max-w-3xl mx-auto px-4 py-8">
        <div className="flex items-center justify-between mb-8">
          <h2 className="text-2xl font-bold">음식물 쓰레기 배출 기록</h2>
          <div className="flex items-center gap-2">
            <button onClick={handlePrev} className="p-2 hover:bg-slate-200 rounded-xl"><svg xmlns="http://www.w3.org/2000/svg" className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 19l-7-7 7-7" /></svg></button>
            <span className="text-lg font-bold min-w-[120px] text-center">{year}년 {month}월</span>
            <button onClick={handleNext} className="p-2 hover:bg-slate-200 rounded-xl"><svg xmlns="http://www.w3.org/2000/svg" className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 5l7 7-7 7" /></svg></button>
          </div>
        </div>

        {/* Monthly trend chart — top */}
        <div className="bg-white rounded-2xl border border-slate-100 shadow-sm p-5 mb-6">
          <h3 className="text-sm font-bold text-slate-700 mb-4">월별 배출량 추이 ({year}년)</h3>
          <ResponsiveContainer width="100%" height={200}>
            <LineChart data={monthlyChartData} margin={{ top: 4, right: 16, left: 0, bottom: 0 }}>
              <XAxis dataKey="month" tick={{ fontSize: 11 }} />
              <YAxis tick={{ fontSize: 11 }} unit="kg" />
              <Tooltip formatter={(value: number) => [`${value} kg`, '배출량']} />
              <Line type="monotone" dataKey="weight" stroke="#10b981" strokeWidth={2} dot={{ r: 3 }} connectNulls />
            </LineChart>
          </ResponsiveContainer>
        </div>

        {stats && (
          <div className="grid grid-cols-3 gap-4 mb-8">
            <div className="bg-white rounded-2xl border border-slate-100 shadow-sm p-5 text-center">
              <p className="text-xs text-slate-400 font-medium mb-1">이번 달 총 배출량</p>
              <p className="text-2xl font-black text-emerald-600">{stats.totalWeight}<span className="text-sm font-medium ml-1">kg</span></p>
            </div>
            <div className="bg-white rounded-2xl border border-slate-100 shadow-sm p-5 text-center">
              <p className="text-xs text-slate-400 font-medium mb-1">배출 횟수</p>
              <p className="text-2xl font-black text-blue-600">{stats.recordCount}<span className="text-sm font-medium ml-1">회</span></p>
            </div>
            <div className="bg-white rounded-2xl border border-slate-100 shadow-sm p-5 text-center">
              <p className="text-xs text-slate-400 font-medium mb-1">월 평균</p>
              <p className="text-2xl font-black text-amber-600">{monthlyAverage}<span className="text-sm font-medium ml-1">kg</span></p>
            </div>
          </div>
        )}

        <div className="flex justify-end mb-4">
          <button onClick={openCreate} className="bg-blue-600 hover:bg-blue-700 text-white font-bold py-2.5 px-6 rounded-xl shadow-lg shadow-blue-200 transition-all flex items-center gap-2 text-sm">
            <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 6v6m0 0v6m0-6h6m-6 0H6" /></svg>
            기록 추가
          </button>
        </div>

        <div className="space-y-3">
          {records && records.length > 0 ? records.map(record => (
            <div key={record.id} className="bg-white rounded-2xl border border-slate-100 shadow-sm p-5 flex items-center justify-between">
              <div className="flex items-center gap-4">
                <div className="w-12 h-12 bg-emerald-50 rounded-xl flex items-center justify-center">
                  <span className="text-lg">♻️</span>
                </div>
                <div>
                  <p className="font-bold text-slate-800">{record.weight} kg</p>
                  <p className="text-xs text-slate-400">{record.recordDate}</p>
                  {record.notes && <p className="text-xs text-slate-500 mt-0.5">{record.notes}</p>}
                </div>
              </div>
              <div className="flex gap-1.5">
                <button onClick={() => openEdit(record)} className="p-1.5 text-blue-500 hover:bg-blue-50 rounded-lg transition-colors" title="수정">
                  <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15.232 5.232l3.536 3.536m-2.036-5.036a2.5 2.5 0 113.536 3.536L6.5 21.036H3v-3.572L16.732 3.732z" /></svg>
                </button>
                <button onClick={() => handleDelete(record.id)} className="p-1.5 text-red-400 hover:bg-red-50 rounded-lg transition-colors" title="삭제">
                  <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" /></svg>
                </button>
              </div>
            </div>
          )) : (
            <div className="text-center py-12 text-slate-400 text-sm">이번 달 배출 기록이 없습니다</div>
          )}
        </div>
      </main>

      {isFormOpen && (
        <div className="fixed inset-0 bg-black/40 z-50 flex items-center justify-center p-4" onClick={() => setIsFormOpen(false)}>
          <div className="bg-white rounded-3xl shadow-2xl w-full max-w-md p-6" onClick={e => e.stopPropagation()}>
            <h3 className="text-lg font-bold mb-4">{editingRecord ? '배출 기록 수정' : '배출 기록 추가'}</h3>
            <div className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">배출일</label>
                <input type="date" value={formData.recordDate} onChange={e => setFormData(p => ({...p, recordDate: e.target.value}))} className="w-full px-4 py-3 border border-slate-200 rounded-xl text-sm focus:outline-none focus:ring-2 focus:ring-blue-500" />
              </div>
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">무게 (kg)</label>
                <input type="number" step="0.01" value={formData.weight} onChange={e => setFormData(p => ({...p, weight: e.target.value}))} className="w-full px-4 py-3 border border-slate-200 rounded-xl text-sm focus:outline-none focus:ring-2 focus:ring-blue-500" placeholder="0.00" />
              </div>
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">메모</label>
                <input type="text" value={formData.notes} onChange={e => setFormData(p => ({...p, notes: e.target.value}))} className="w-full px-4 py-3 border border-slate-200 rounded-xl text-sm focus:outline-none focus:ring-2 focus:ring-blue-500" placeholder="메모를 입력하세요" />
              </div>
            </div>
            <div className="flex gap-2 mt-6">
              <button onClick={handleSubmit} disabled={createRecord.isPending || updateRecord.isPending} className="flex-1 bg-blue-600 text-white py-3 rounded-xl font-medium hover:bg-blue-700 disabled:opacity-50">
                {createRecord.isPending || updateRecord.isPending ? '저장 중...' : '저장'}
              </button>
              <button onClick={() => setIsFormOpen(false)} className="flex-1 bg-slate-100 text-slate-700 py-3 rounded-xl font-medium hover:bg-slate-200">취소</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
