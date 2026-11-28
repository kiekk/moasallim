import type { DashboardResponse } from '@/types/stats';

interface SummaryCardsProps {
  dashboard: DashboardResponse | undefined;
  isTrendMode?: boolean;
  showComparison?: boolean;
}

export default function SummaryCards({ dashboard, isTrendMode = false, showComparison = true }: SummaryCardsProps) {
  const summary = dashboard?.summary ?? { totalIncome: 0, totalExpense: 0, balance: 0 };
  const comparison = dashboard?.comparison;

  return (
    <div className="grid grid-cols-2 md:grid-cols-3 gap-3 md:gap-4">
      <div className="col-span-2 md:col-span-1 bg-white p-4 md:p-6 rounded-3xl shadow-sm border border-slate-100">
        <div className="relative z-10">
          <p className="text-xs md:text-sm font-semibold text-slate-400">
            {isTrendMode ? '누적 자산' : '이번 달 잔액'}
          </p>
          <p className={`text-2xl font-bold mt-1 tabular-nums ${summary.balance >= 0 ? 'text-blue-600' : 'text-red-600'}`}>
            ₩{summary.balance.toLocaleString()}
          </p>
          {showComparison && comparison && (
            <p className="mt-2 text-[11px] font-bold flex items-center gap-1">
              {comparison.direction === 'UP' ? (
                <span className="text-blue-500">
                  지난달보다 ₩{Math.abs(comparison.currentBalance - comparison.previousBalance).toLocaleString()} 증가
                </span>
              ) : comparison.direction === 'DOWN' ? (
                <span className="text-red-500">
                  지난달보다 ₩{Math.abs(comparison.currentBalance - comparison.previousBalance).toLocaleString()} 감소
                </span>
              ) : (
                <span className="text-slate-400">지난달과 동일</span>
              )}
            </p>
          )}
        </div>
      </div>
      <div className="bg-white p-4 md:p-6 rounded-3xl shadow-sm border border-slate-100">
        <p className="text-xs md:text-sm font-semibold text-slate-400">총 수입</p>
        <p className="text-lg md:text-2xl font-bold mt-1 text-emerald-600 tabular-nums">
          +₩{summary.totalIncome.toLocaleString()}
        </p>
      </div>
      <div className="bg-white p-4 md:p-6 rounded-3xl shadow-sm border border-slate-100">
        <p className="text-xs md:text-sm font-semibold text-slate-400">총 지출</p>
        <p className="text-lg md:text-2xl font-bold mt-1 text-red-500 tabular-nums">
          -₩{summary.totalExpense.toLocaleString()}
        </p>
      </div>
    </div>
  );
}
