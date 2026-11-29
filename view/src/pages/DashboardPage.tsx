import { useState, useCallback } from 'react';
import { Link, Navigate } from 'react-router-dom';
import { useBudgetBookContext } from '@/contexts/BudgetBookContext';
import { useAuthContext } from '@/contexts/AuthContext';
import { useDashboard } from '@/hooks/useDashboard';
import { useCategoryBreakdown } from '@/hooks/useStats';
import { useTransactions, useCreateTransaction, useUpdateTransaction, useDeleteTransaction } from '@/hooks/useTransactions';
import { useSetMonthlyBudget } from '@/hooks/useBudget';
import { useAssetSummary } from '@/hooks/useAssets';
import { useMembers } from '@/hooks/useMembers';
import { formatCurrency } from '@/utils/format';
import Header from '@/components/common/Header';
import SummaryCards from '@/components/dashboard/SummaryCards';
import QuickInput from '@/components/dashboard/QuickInput';
import MonthNav from '@/components/dashboard/MonthNav';
import TransactionList from '@/components/transaction/TransactionList';
import TransactionForm from '@/components/transaction/TransactionForm';
import BudgetProgress from '@/components/budget/BudgetProgress';
import BudgetModal from '@/components/budget/BudgetModal';
import type { TransactionResponse, TransactionType, PaymentType } from '@/types/transaction';

export default function DashboardPage() {
  const { currentBookId } = useBudgetBookContext();
  const { user } = useAuthContext();

  const now = new Date();
  const [year, setYear] = useState(now.getFullYear());
  const [month, setMonth] = useState(now.getMonth() + 1);
  const [isFormOpen, setIsFormOpen] = useState(false);
  const [isBudgetModalOpen, setIsBudgetModalOpen] = useState(false);
  const [editingTransaction, setEditingTransaction] = useState<TransactionResponse | null>(null);
  const [txPage, setTxPage] = useState(0);

  const bookId = currentBookId;

  const { data: dashboard } = useDashboard(bookId, year, month);
  const { data: categoryBreakdown } = useCategoryBreakdown(bookId, year, month);
  const { data: transactionPage } = useTransactions(bookId, { year, month, page: txPage, size: 20 });

  const { data: assetSummary } = useAssetSummary(bookId, year, month);
  const { data: members } = useMembers(bookId);
  // 거래의 작성자는 회원 ID가 아니라 가계부 멤버 ID로 저장한다.
  const myBookMemberId = members?.find((m) => m.memberId === user?.id)?.id;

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

  return (
    <div className="min-h-screen bg-slate-50 text-slate-900 pb-20 md:pb-0">
      <Header />

      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6 space-y-4">
        <div className="flex items-center justify-between gap-3">
          <MonthNav year={year} month={month} onPrev={handlePrev} onNext={handleNext} />

          <div className="flex items-center">
            <button
              onClick={() => {
                setEditingTransaction(null);
                setIsFormOpen(true);
              }}
              className="bg-blue-600 hover:bg-blue-700 text-white font-bold py-2.5 px-4 md:px-6 rounded-2xl shadow-sm transition-colors flex items-center justify-center space-x-1.5"
            >
              <svg xmlns="http://www.w3.org/2000/svg" className="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 6v6m0 0v6m0-6h6m-6 0H6" />
              </svg>
              <span>내역 추가</span>
            </button>
          </div>
        </div>

        <SummaryCards dashboard={dashboard} />

        {assetSummary && (
          <Link
            to="/assets"
            className="flex items-center justify-between gap-3 bg-white px-5 py-4 rounded-2xl shadow-sm border border-slate-100 hover:bg-slate-50 transition-colors"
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

        {myBookMemberId != null && <QuickInput bookId={bookId} memberId={myBookMemberId} />}

        <div className="grid grid-cols-1 xl:grid-cols-3 gap-4 xl:gap-6 items-start">
          <div className="min-w-0 xl:col-span-2 xl:order-1 order-2">
            <TransactionList
              pageData={transactionPage}
              onDelete={handleDeleteTransaction}
              onEdit={handleEditClick}
              page={txPage}
              onPageChange={setTxPage}
            />
          </div>
          <div className="xl:order-2 order-1">
            <BudgetProgress
              dashboard={dashboard}
              categoryBreakdown={categoryBreakdown}
              onManageClick={() => setIsBudgetModalOpen(true)}
            />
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
