import { useState } from 'react';
import { Link, Navigate } from 'react-router-dom';
import { useBudgetBookContext } from '@/contexts/BudgetBookContext';
import { useDashboard } from '@/hooks/useDashboard';
import { useTopExpenses, useDailyTrend, useMonthlyTrend, useAnnualTrend, useCategoryBreakdown } from '@/hooks/useStats';
import Header from '@/components/common/Header';
import Dashboard from '@/components/dashboard/Dashboard';
import PeriodSelector, { type ViewMode } from '@/components/dashboard/PeriodSelector';
import AIAdvisor from '@/components/ai/AIAdvisor';

export default function AnalysisPage() {
  const { currentBookId: bookId } = useBudgetBookContext();

  const now = new Date();
  const [year, setYear] = useState(now.getFullYear());
  const [month, setMonth] = useState(now.getMonth() + 1);
  const [viewMode, setViewMode] = useState<ViewMode>('current');

  const { data: dashboard } = useDashboard(bookId, year, month);
  const { data: topExpenses } = useTopExpenses(bookId, year, month);
  const { data: dailyTrend } = useDailyTrend(bookId, year, month);
  const { data: monthlyTrend } = useMonthlyTrend(bookId, year);
  const { data: annualTrend } = useAnnualTrend(bookId, year - 4, year);
  const { data: categoryBreakdown } = useCategoryBreakdown(bookId, year, month);

  if (!bookId) return <Navigate to="/books" replace />;

  const handlePrev = () => {
    if (month === 1) { setYear(year - 1); setMonth(12); }
    else setMonth(month - 1);
  };

  const handleNext = () => {
    if (month === 12) { setYear(year + 1); setMonth(1); }
    else setMonth(month + 1);
  };

  const summary = dashboard?.summary ?? { totalIncome: 0, totalExpense: 0, balance: 0 };

  return (
    <div className="min-h-screen bg-slate-50 text-slate-900 pb-20 md:pb-0">
      <Header />

      <main className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
        <div className="mb-8 flex flex-col md:flex-row md:items-center justify-between gap-4">
          <PeriodSelector
            viewMode={viewMode}
            setViewMode={setViewMode}
            year={year}
            month={month}
            onPrev={handlePrev}
            onNext={handleNext}
          />
          <Link to="/annual" className="text-sm font-bold text-blue-600 hover:text-blue-800">
            연간분석 보기 →
          </Link>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          <div className="lg:col-span-2">
            <Dashboard
              dashboard={dashboard}
              categoryBreakdown={categoryBreakdown}
              dailyTrend={dailyTrend}
              monthlyTrend={monthlyTrend}
              annualTrend={annualTrend}
              viewMode={viewMode}
            />
          </div>

          <div className="space-y-6">
            <AIAdvisor dashboard={dashboard} />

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
      </main>
    </div>
  );
}
