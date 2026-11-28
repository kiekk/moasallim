import { useState, useCallback } from 'react';
import { Link, Navigate } from 'react-router-dom';
import { useBudgetBookContext } from '@/contexts/BudgetBookContext';
import { useAuthContext } from '@/contexts/AuthContext';
import { useDashboard } from '@/hooks/useDashboard';
import { useTopExpenses, useDailyTrend, useMonthlyTrend, useAnnualTrend, useCategoryBreakdown } from '@/hooks/useStats';
import { useTransactions, useCreateTransaction, useUpdateTransaction, useDeleteTransaction } from '@/hooks/useTransactions';
import { useSetMonthlyBudget } from '@/hooks/useBudget';
import { useAssetSummary } from '@/hooks/useAssets';
import { formatCurrency } from '@/utils/format';
import Header from '@/components/common/Header';
import Dashboard from '@/components/dashboard/Dashboard';
import QuickInput from '@/components/dashboard/QuickInput';
import PeriodSelector, { type ViewMode } from '@/components/dashboard/PeriodSelector';
import TransactionList from '@/components/transaction/TransactionList';
import TransactionForm from '@/components/transaction/TransactionForm';
import BudgetProgress from '@/components/budget/BudgetProgress';
import BudgetModal from '@/components/budget/BudgetModal';
import AIAdvisor from '@/components/ai/AIAdvisor';
import type { TransactionResponse, TransactionType, PaymentType } from '@/types/transaction';

export default function DashboardPage() {
  const { currentBookId } = useBudgetBookContext();
  const { user } = useAuthContext();

  const now = new Date();
  const [year, setYear] = useState(now.getFullYear());
  const [month, setMonth] = useState(now.getMonth() + 1);
  const [viewMode, setViewMode] = useState<ViewMode>('current');
  const [isFormOpen, setIsFormOpen] = useState(false);
  const [isBudgetModalOpen, setIsBudgetModalOpen] = useState(false);
  const [editingTransaction, setEditingTransaction] = useState<TransactionResponse | null>(null);
  const [txPage, setTxPage] = useState(0);

  const bookId = currentBookId;

  const { data: dashboard } = useDashboard(bookId, year, month);
  const { data: topExpenses } = useTopExpenses(bookId, year, month);
  const { data: dailyTrend } = useDailyTrend(bookId, year, month);
  const { data: monthlyTrend } = useMonthlyTrend(bookId, year);
  const { data: annualTrend } = useAnnualTrend(bookId, year - 4, year);
  const { data: categoryBreakdown } = useCategoryBreakdown(bookId, year, month);
  const { data: transactionPage } = useTransactions(bookId, { year, month, page: txPage, size: 20 });

  const { data: assetSummary } = useAssetSummary(bookId, year, month);

  const createTx = useCreateTransaction(bookId);
  const updateTx = useUpdateTransaction(bookId);
  const deleteTx = useDeleteTransaction(bookId);
  const setBudget = useSetMonthlyBudget(bookId);

  const handlePrev = useCallback(() => {
    if (month === 1) { setYear((y) => y - 1); setMonth(12); }
    else setMonth((m) => m - 1);
    setTxPage(0);
  }, [month]);

  const handleNext = useCallback(() => {
    if (month === 12) { setYear((y) => y + 1); setMonth(1); }
    else setMonth((m) => m + 1);
    setTxPage(0);
  }, [month]);

  if (!bookId) return <Navigate to="/books" replace />;

  const handleSaveTransaction = (data: {
    id?: number;
    categoryId: number;
    memberId: number;
    type: TransactionType;
    amount: number;
    description: string;
    transactionDate: string;
    paymentType?: PaymentType;
    paymentDetail?: string;
    accountNumber?: string;
  }) => {
    const req = {
      categoryId: data.categoryId,
      memberId: data.memberId,
      type: data.type,
      amount: data.amount,
      description: data.description,
      transactionDate: data.transactionDate,
      paymentType: data.paymentType,
      paymentDetail: data.paymentDetail,
      accountNumber: data.accountNumber,
    };
    if (data.id) {
      updateTx.mutate({ txId: data.id, req }, { onSuccess: () => { setIsFormOpen(false); setEditingTransaction(null); } });
    } else {
      createTx.mutate(req, { onSuccess: () => { setIsFormOpen(false); setEditingTransaction(null); } });
    }
  };

  const handleDeleteTransaction = (id: number) => {
    if (window.confirm('정말 삭제하시겠습니까?')) {
      deleteTx.mutate(id);
    }
  };

  const handleEditClick = (tx: TransactionResponse) => {
    setEditingTransaction(tx);
    setIsFormOpen(true);
  };

  const handleSaveBudget = (amount: number) => {
    setBudget.mutate({ year, month, req: { amount } }, { onSuccess: () => setIsBudgetModalOpen(false) });
  };

  const summary = dashboard?.summary ?? { totalIncome: 0, totalExpense: 0, balance: 0 };

  return (
    <div className="min-h-screen bg-slate-50 text-slate-900 pb-20">
      <Header />

      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="mb-8 flex flex-col md:flex-row md:items-center justify-between gap-6">
          <PeriodSelector
            viewMode={viewMode}
            setViewMode={setViewMode}
            year={year}
            month={month}
            onPrev={handlePrev}
            onNext={handleNext}
          />

          <div className="flex items-center gap-3 w-full md:w-auto">
            <button
              onClick={() => {
                setEditingTransaction(null);
                setIsFormOpen(true);
              }}
              className="flex-[2] md:flex-none bg-blue-600 hover:bg-blue-700 text-white font-bold py-3 px-8 rounded-2xl shadow-xl shadow-blue-200 transition-all transform hover:-translate-y-1 flex items-center justify-center space-x-2"
            >
              <svg xmlns="http://www.w3.org/2000/svg" className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 6v6m0 0v6m0-6h6m-6 0H6" />
              </svg>
              <span>내역 추가</span>
            </button>
          </div>
        </div>

        {assetSummary && (
          <Link
            to="/assets"
            className="mb-6 flex items-center justify-between gap-3 bg-white px-5 py-4 rounded-2xl shadow-sm border border-slate-100 hover:bg-slate-50 transition-colors"
          >
            <span className="text-sm font-medium text-slate-500">{month}월 순자산</span>
            {assetSummary.accounts.length === 0 ? (
              <span className="text-sm font-bold text-blue-600">자산 계좌를 추가해 보세요</span>
            ) : (
              <span className="flex items-baseline gap-2">
                <span className="text-lg font-bold text-slate-900">{formatCurrency(assetSummary.netWorth)}</span>
                {assetSummary.change != null && assetSummary.change !== 0 && (
                  <span className={`text-sm font-bold ${assetSummary.change > 0 ? 'text-emerald-600' : 'text-red-500'}`}>
                    {assetSummary.change > 0 ? '▲' : '▼'} {formatCurrency(Math.abs(assetSummary.change))}
                  </span>
                )}
              </span>
            )}
          </Link>
        )}

        {bookId && user && (
          <QuickInput bookId={bookId} memberId={user.id} />
        )}

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          <div className="lg:col-span-2 space-y-8">
            <Dashboard
              dashboard={dashboard}
              categoryBreakdown={categoryBreakdown}
              dailyTrend={dailyTrend}
              monthlyTrend={monthlyTrend}
              annualTrend={annualTrend}
              viewMode={viewMode}
            />
            {viewMode === 'current' && (
              <TransactionList
                pageData={transactionPage}
                onDelete={handleDeleteTransaction}
                onEdit={handleEditClick}
                page={txPage}
                onPageChange={setTxPage}
              />
            )}
          </div>

          <div className="space-y-8">
            <AIAdvisor dashboard={dashboard} />

            <div className="space-y-6">
              <BudgetProgress
                dashboard={dashboard}
                categoryBreakdown={categoryBreakdown}
                onManageClick={() => setIsBudgetModalOpen(true)}
              />

              <div className="bg-white p-6 rounded-3xl shadow-sm border border-slate-100">
                <h4 className="text-sm font-bold text-slate-400 uppercase tracking-widest mb-4">금융 요약</h4>
                <div className="space-y-4">
                  <div className="flex justify-between items-center">
                    <span className="text-sm text-slate-600 font-medium">저축률</span>
                    <span className="font-bold text-emerald-600">
                      {summary.totalIncome > 0 ? Math.max(0, ((summary.balance / summary.totalIncome) * 100)).toFixed(1) : 0}%
                    </span>
                  </div>
                </div>
              </div>

              <div className="bg-white p-6 rounded-3xl shadow-sm border border-slate-100">
                <div className="flex items-center justify-between mb-4">
                  <h4 className="text-sm font-bold text-slate-400 uppercase tracking-widest">최대 지출 TOP 5</h4>
                  <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4 text-red-400" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M13 7h8m0 0v8m0-8l-8 8-4-4-6 6" />
                  </svg>
                </div>

                <div className="space-y-3">
                  {topExpenses && topExpenses.length > 0 ? (
                    topExpenses.map((expense, index) => (
                      <div key={expense.id} className="flex items-center justify-between p-2 rounded-xl hover:bg-slate-50 transition-colors group">
                        <div className="flex items-center space-x-3 overflow-hidden">
                          <span className={`flex-shrink-0 w-5 h-5 flex items-center justify-center rounded-full text-[10px] font-bold ${index === 0 ? 'bg-red-100 text-red-600' : 'bg-slate-100 text-slate-400'}`}>
                            {index + 1}
                          </span>
                          <div className="overflow-hidden">
                            <p className="text-sm font-bold text-slate-700 truncate">{expense.description}</p>
                            <div className="flex items-center gap-1">
                              <span className="text-[10px] text-blue-500 font-bold">{expense.memberNickname ?? '나'}</span>
                              <span className="text-[10px] text-slate-300">|</span>
                              <span className="text-[10px] text-slate-400">{expense.categoryName}</span>
                            </div>
                          </div>
                        </div>
                        <div className="text-right flex-shrink-0">
                          <p className="text-sm font-black text-red-500">₩{expense.amount.toLocaleString()}</p>
                        </div>
                      </div>
                    ))
                  ) : (
                    <div className="py-8 text-center text-xs text-slate-400 font-medium italic">데이터 없음</div>
                  )}
                </div>
              </div>
            </div>
          </div>
        </div>
      </main>

      {isFormOpen && (
        <TransactionForm
          initialData={editingTransaction || undefined}
          onClose={() => {
            setIsFormOpen(false);
            setEditingTransaction(null);
          }}
          onSubmit={handleSaveTransaction}
        />
      )}

      {isBudgetModalOpen && (
        <BudgetModal
          currentAmount={dashboard?.budget.amount ?? 0}
          year={year}
          month={month}
          onClose={() => setIsBudgetModalOpen(false)}
          onSave={handleSaveBudget}
        />
      )}
    </div>
  );
}
