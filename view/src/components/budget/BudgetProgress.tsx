import type { DashboardResponse, CategoryBreakdownResponse } from '@/types/stats';
import { COLORS } from '@/utils/constants';

interface BudgetProgressProps {
  dashboard: DashboardResponse | undefined;
  categoryBreakdown: CategoryBreakdownResponse | undefined;
  onManageClick: () => void;
}

export default function BudgetProgress({ dashboard, categoryBreakdown, onManageClick }: BudgetProgressProps) {
  const budget = dashboard?.budget;
  const hasBudget = budget && budget.amount > 0;

  const expenseItems = (categoryBreakdown?.items ?? []).filter((i) => i.type === 'EXPENSE');

  return (
    <div className="bg-white p-6 rounded-3xl shadow-sm border border-slate-100">
      <div className="flex items-center justify-between mb-6">
        <h4 className="text-sm font-bold text-slate-400 uppercase tracking-widest">월간 예산 현황</h4>
        <button
          onClick={onManageClick}
          className="text-[10px] font-black text-blue-600 hover:text-blue-800 transition-colors uppercase tracking-tight"
        >
          예산 관리
        </button>
      </div>

      <div className="space-y-5">
        {hasBudget ? (
          <>
            <div className="space-y-2">
              <div className="flex justify-between items-end">
                <div>
                  <span className="text-xs font-bold text-slate-700">총 예산</span>
                  <span className="ml-2 text-[10px] text-slate-400 font-medium">
                    ₩{budget.usedAmount.toLocaleString()} / ₩{budget.amount.toLocaleString()}
                  </span>
                </div>
                <span className={`text-[10px] font-black ${budget.usagePercent > 100 ? 'text-red-500' : budget.usagePercent >= 80 ? 'text-amber-500' : 'text-blue-500'}`}>
                  {Math.round(budget.usagePercent)}%
                </span>
              </div>
              <div className="h-2 w-full bg-slate-100 rounded-full overflow-hidden">
                <div
                  className={`h-full rounded-full transition-all duration-1000 ${budget.usagePercent > 100 ? 'bg-red-500' : budget.usagePercent >= 80 ? 'bg-amber-500' : 'bg-blue-500'}`}
                  style={{ width: `${Math.min(100, budget.usagePercent)}%` }}
                />
              </div>
            </div>

            {expenseItems.length > 0 && (
              <div className="pt-4 border-t border-slate-50 space-y-3">
                <p className="text-[10px] font-bold text-slate-400 uppercase tracking-widest">카테고리별 지출</p>
                {expenseItems.map((item, index) => (
                  <div key={item.categoryId} className="flex items-center justify-between">
                    <div className="flex items-center gap-2">
                      <div className="w-2 h-2 rounded-full" style={{ backgroundColor: COLORS[index % COLORS.length] }} />
                      <span className="text-xs font-medium text-slate-600">{item.categoryName}</span>
                    </div>
                    <div className="flex items-center gap-2">
                      <span className="text-xs font-bold text-slate-700">₩{item.totalAmount.toLocaleString()}</span>
                      <span className="text-[10px] text-slate-400">{item.percentage.toFixed(1)}%</span>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </>
        ) : (
          <div className="py-6 text-center">
            <p className="text-xs text-slate-400 font-medium italic mb-3">설정된 예산이 없습니다.</p>
            <button
              onClick={onManageClick}
              className="text-xs font-bold text-blue-600 border border-blue-100 px-4 py-2 rounded-xl hover:bg-blue-50"
            >
              예산 설정하기
            </button>
          </div>
        )}
      </div>
    </div>
  );
}
