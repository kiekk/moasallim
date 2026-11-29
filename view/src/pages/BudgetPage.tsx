import { useState } from 'react';
import { Navigate } from 'react-router-dom';
import Header from '@/components/common/Header';
import { useBudgetBookContext } from '@/contexts/BudgetBookContext';
import { useAnnualBudgets, useSetMonthlyBudget } from '@/hooks/useBudget';
import type { MonthlyBudgetResponse } from '@/types/budget';

const MONTHS = ['1월', '2월', '3월', '4월', '5월', '6월', '7월', '8월', '9월', '10월', '11월', '12월'];

interface ModalState {
  open: boolean;
  month: number;
  existing: MonthlyBudgetResponse | null;
}

export default function BudgetPage() {
  const { currentBookId } = useBudgetBookContext();
  const bookId = currentBookId;
  const now = new Date();
  const [year, setYear] = useState(now.getFullYear());
  const [modal, setModal] = useState<ModalState>({ open: false, month: 1, existing: null });
  const [amountInput, setAmountInput] = useState('');

  const { data: budgets } = useAnnualBudgets(bookId, year);
  const setMonthlyBudget = useSetMonthlyBudget(bookId);

  if (!bookId) return <Navigate to="/books" replace />;

  const budgetByMonth = new Map<number, MonthlyBudgetResponse>();
  budgets?.forEach((b) => budgetByMonth.set(b.month, b));

  const totalAnnual = budgets?.reduce((sum, b) => sum + b.amount, 0) ?? 0;
  const setMonths = budgets?.length ?? 0;

  const openModal = (month: number) => {
    const existing = budgetByMonth.get(month) ?? null;
    setAmountInput(existing ? existing.amount.toString() : '');
    setModal({ open: true, month, existing });
  };

  const closeModal = () => setModal((m) => ({ ...m, open: false }));

  const handleSubmit = () => {
    const amount = Number(amountInput);
    if (!amount || amount <= 0) return;
    setMonthlyBudget.mutate(
      { year, month: modal.month, req: { amount } },
      { onSuccess: closeModal },
    );
  };

  return (
    <div className="min-h-screen bg-slate-50 text-slate-900 pb-20 md:pb-0">
      <Header />
      <main className="max-w-3xl mx-auto px-4 py-8">
        <div className="flex items-center justify-between mb-8">
          <h2 className="text-2xl font-bold">예산 관리</h2>
          <div className="flex items-center gap-3">
            <button
              onClick={() => setYear((y) => y - 1)}
              className="p-2 hover:bg-slate-200 rounded-xl transition-colors"
            >
              <svg xmlns="http://www.w3.org/2000/svg" className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 19l-7-7 7-7" />
              </svg>
            </button>
            <span className="text-lg font-bold min-w-[80px] text-center">{year}년</span>
            <button
              onClick={() => setYear((y) => y + 1)}
              className="p-2 hover:bg-slate-200 rounded-xl transition-colors"
            >
              <svg xmlns="http://www.w3.org/2000/svg" className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 5l7 7-7 7" />
              </svg>
            </button>
          </div>
        </div>

        {/* Annual summary */}
        <div className="bg-white rounded-2xl border border-slate-100 shadow-sm p-6 mb-6">
          <p className="text-sm font-medium text-slate-500 mb-1">연간 총 예산</p>
          <p className="text-3xl font-black text-slate-900">
            {totalAnnual > 0 ? `₩${totalAnnual.toLocaleString()}` : '미설정'}
          </p>
          {setMonths > 0 && (
            <p className="text-xs text-slate-400 mt-1">{setMonths}개월 설정됨 · 월 평균 ₩{Math.round(totalAnnual / setMonths).toLocaleString()}</p>
          )}
        </div>

        {/* 12-month grid */}
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
          {MONTHS.map((label, idx) => {
            const m = idx + 1;
            const budget = budgetByMonth.get(m);
            return (
              <div
                key={m}
                className="bg-white rounded-2xl border border-slate-100 shadow-sm p-5 cursor-pointer hover:border-blue-200 transition-colors"
                onClick={() => openModal(m)}
              >
                <div className="flex items-center justify-between mb-3">
                  <h3 className="font-bold text-slate-700">{label}</h3>
                  {budget ? (
                    <span className="text-xs font-medium px-2 py-1 bg-blue-50 text-blue-600 rounded-lg">설정됨</span>
                  ) : (
                    <span className="text-xs font-medium px-2 py-1 bg-slate-50 text-slate-400 rounded-lg">미설정</span>
                  )}
                </div>
                {budget ? (
                  <p className="text-xl font-black text-slate-900">₩{budget.amount.toLocaleString()}</p>
                ) : (
                  <p className="text-sm text-slate-400 mt-2">클릭하여 설정</p>
                )}
              </div>
            );
          })}
        </div>
      </main>

      {modal.open && (
        <div
          className="fixed inset-0 bg-black/40 z-50 flex items-center justify-center p-4"
          onClick={closeModal}
        >
          <div
            className="bg-white rounded-3xl shadow-2xl w-full max-w-md p-6"
            onClick={(e) => e.stopPropagation()}
          >
            <h3 className="text-lg font-bold mb-5">
              {year}년 {modal.month}월 예산 {modal.existing ? '수정' : '설정'}
            </h3>
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">금액 (원)</label>
              <input
                type="number"
                value={amountInput}
                onChange={(e) => setAmountInput(e.target.value)}
                className="w-full px-4 py-3 border border-slate-200 rounded-xl text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                placeholder="0"
                autoFocus
                min={0}
                onKeyDown={(e) => e.key === 'Enter' && handleSubmit()}
              />
            </div>
            <div className="flex gap-2 mt-6">
              <button
                onClick={handleSubmit}
                disabled={setMonthlyBudget.isPending || !amountInput || Number(amountInput) <= 0}
                className="flex-1 bg-blue-600 text-white py-3 rounded-xl font-medium hover:bg-blue-700 disabled:opacity-50 transition-colors"
              >
                {setMonthlyBudget.isPending ? '저장 중...' : '저장'}
              </button>
              <button
                onClick={closeModal}
                className="flex-1 bg-slate-100 text-slate-700 py-3 rounded-xl font-medium hover:bg-slate-200 transition-colors"
              >
                취소
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
