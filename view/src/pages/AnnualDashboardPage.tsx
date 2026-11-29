import { useState } from 'react';
import { Navigate } from 'react-router-dom';
import { useBudgetBookContext } from '@/contexts/BudgetBookContext';
import Header from '@/components/common/Header';
import { useAnnualSummary, useMonthlyReport } from '@/hooks/useAnnualStats';

const MONTH_LABELS = ['1월', '2월', '3월', '4월', '5월', '6월', '7월', '8월', '9월', '10월', '11월', '12월'];

function StatCard({ label, value, color }: { label: string; value: string; color?: string }) {
  return (
    <div className="bg-white rounded-2xl border border-slate-100 p-5">
      <p className="text-xs text-slate-400 font-medium mb-1">{label}</p>
      <p className={`text-xl font-black ${color ?? 'text-slate-800'}`}>{value}</p>
    </div>
  );
}

function SimpleLineChart({
  data,
}: {
  data: { month: number; income: number; expense: number; savings: number }[];
}) {
  const allValues = data.flatMap((d) => [d.income, d.expense, Math.max(0, d.savings)]);
  const maxVal = Math.max(...allValues, 1);
  const width = 600;
  const height = 200;
  const padX = 40;
  const padY = 20;
  const chartW = width - padX * 2;
  const chartH = height - padY * 2;

  const xPos = (i: number) => padX + (i / 11) * chartW;
  const yPos = (v: number) => padY + chartH - (Math.max(0, v) / maxVal) * chartH;

  const polyline = (values: number[], color: string) => {
    const points = values.map((v, i) => `${xPos(i)},${yPos(v)}`).join(' ');
    return <polyline key={color} points={points} fill="none" stroke={color} strokeWidth={2} strokeLinejoin="round" />;
  };

  return (
    <div className="bg-white rounded-2xl border border-slate-100 p-5">
      <h3 className="text-sm font-bold text-slate-500 uppercase tracking-wider mb-4">월별 수입 / 지출 / 저축</h3>
      <div className="flex gap-4 text-xs mb-3">
        <span className="flex items-center gap-1"><span className="w-3 h-0.5 bg-emerald-500 inline-block" />수입</span>
        <span className="flex items-center gap-1"><span className="w-3 h-0.5 bg-red-400 inline-block" />지출</span>
        <span className="flex items-center gap-1"><span className="w-3 h-0.5 bg-blue-500 inline-block" />저축</span>
      </div>
      <div className="overflow-x-auto">
        <svg viewBox={`0 0 ${width} ${height}`} className="w-full min-w-[400px]">
          {polyline(data.map((d) => d.income), '#10b981')}
          {polyline(data.map((d) => d.expense), '#f87171')}
          {polyline(data.map((d) => d.savings), '#3b82f6')}
          {data.map((_, i) => (
            <text
              key={i}
              x={xPos(i)}
              y={height - 4}
              textAnchor="middle"
              fontSize={10}
              fill="#94a3b8"
            >
              {i + 1}월
            </text>
          ))}
        </svg>
      </div>
    </div>
  );
}

function MonthlyReportModal({
  bookId,
  year,
  month,
  onClose,
}: {
  bookId: number;
  year: number;
  month: number;
  onClose: () => void;
}) {
  const { data: report, isLoading } = useMonthlyReport(bookId, year, month);

  return (
    <div className="fixed inset-0 bg-black/50 z-50 flex items-center justify-center p-4">
      <div className="bg-white rounded-3xl shadow-2xl w-full max-w-lg p-6 max-h-[90vh] overflow-y-auto">
        <div className="flex items-center justify-between mb-5">
          <h3 className="text-lg font-bold">{year}년 {month}월 리포트</h3>
          <button onClick={onClose} className="text-slate-400 hover:text-slate-600 text-xl font-bold">×</button>
        </div>

        {isLoading ? (
          <div className="text-center text-slate-400 py-10">로딩 중...</div>
        ) : !report ? (
          <div className="text-center text-slate-400 py-10">데이터가 없습니다.</div>
        ) : (
          <div className="space-y-5">
            <div className="grid grid-cols-2 gap-3">
              <div className="bg-emerald-50 rounded-xl p-4">
                <p className="text-xs text-slate-400 mb-1">수입</p>
                <p className="font-black text-emerald-600">₩{report.totalIncome.toLocaleString()}</p>
              </div>
              <div className="bg-red-50 rounded-xl p-4">
                <p className="text-xs text-slate-400 mb-1">지출</p>
                <p className="font-black text-red-500">₩{report.totalExpense.toLocaleString()}</p>
              </div>
              <div className="bg-blue-50 rounded-xl p-4">
                <p className="text-xs text-slate-400 mb-1">저축</p>
                <p className="font-black text-blue-600">₩{report.savings.toLocaleString()}</p>
              </div>
              <div className="bg-slate-50 rounded-xl p-4">
                <p className="text-xs text-slate-400 mb-1">저축률</p>
                <p className="font-black text-slate-700">{report.savingsRate.toFixed(1)}%</p>
              </div>
            </div>

            {report.summary && (
              <div className="bg-slate-50 rounded-xl p-4">
                <p className="text-xs text-slate-400 font-medium mb-2">요약</p>
                <p className="text-sm text-slate-700">{report.summary}</p>
              </div>
            )}

            {report.topCategories.length > 0 && (
              <div>
                <p className="text-xs text-slate-400 font-medium mb-2">카테고리별 지출</p>
                <div className="space-y-2">
                  {report.topCategories.map((cat) => (
                    <div key={cat.name} className="flex items-center gap-3">
                      <span className="text-sm w-24 truncate text-slate-600">{cat.name}</span>
                      <div className="flex-1 bg-slate-100 rounded-full h-2 overflow-hidden">
                        <div
                          className="h-2 bg-blue-500 rounded-full"
                          style={{ width: `${Math.min(cat.percent, 100)}%` }}
                        />
                      </div>
                      <span className="text-xs text-slate-500 w-16 text-right">{cat.percent.toFixed(1)}%</span>
                    </div>
                  ))}
                </div>
              </div>
            )}

            {report.aiAnalysis && (
              <div className="bg-blue-50 rounded-xl p-4">
                <p className="text-xs text-blue-600 font-medium mb-2">AI 분석</p>
                <p className="text-sm text-slate-700 whitespace-pre-line">{report.aiAnalysis}</p>
              </div>
            )}
          </div>
        )}
      </div>
    </div>
  );
}

export default function AnnualDashboardPage() {
  const { currentBookId } = useBudgetBookContext();
  const bookId = currentBookId;

  const now = new Date();
  const [year, setYear] = useState(now.getFullYear());
  const [reportMonth, setReportMonth] = useState<number | null>(null);

  const { data: summary, isLoading } = useAnnualSummary(bookId, year);

  if (!bookId) return <Navigate to="/books" replace />;

  const months = summary?.months ?? [];
  const chartData =
    months.length > 0
      ? months
      : Array.from({ length: 12 }, (_, i) => ({ month: i + 1, income: 0, expense: 0, savings: 0 }));

  return (
    <div className="min-h-screen bg-slate-50 text-slate-900 pb-20 md:pb-0">
      <Header />
      <main className="max-w-5xl mx-auto px-4 py-8">
        <div className="flex items-center gap-4 mb-6">
          <h2 className="text-2xl font-bold">연간 분석</h2>
          <select
            value={year}
            onChange={(e) => setYear(Number(e.target.value))}
            className="px-3 py-2 border border-slate-200 rounded-xl text-sm bg-white"
          >
            {Array.from({ length: 5 }, (_, i) => now.getFullYear() - 2 + i).map((y) => (
              <option key={y} value={y}>{y}년</option>
            ))}
          </select>
        </div>

        {isLoading ? (
          <div className="text-center text-slate-400 py-16">로딩 중...</div>
        ) : (
          <>
            <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mb-6">
              <StatCard
                label="연간 총 수입"
                value={`₩${(summary?.totalIncome ?? 0).toLocaleString()}`}
                color="text-emerald-600"
              />
              <StatCard
                label="연간 총 지출"
                value={`₩${(summary?.totalExpense ?? 0).toLocaleString()}`}
                color="text-red-500"
              />
              <StatCard
                label="연간 총 저축"
                value={`₩${(summary?.totalSavings ?? 0).toLocaleString()}`}
                color="text-blue-600"
              />
              <StatCard
                label="저축률"
                value={`${(summary?.savingsRate ?? 0).toFixed(1)}%`}
              />
            </div>

            <div className="mb-6">
              <SimpleLineChart data={chartData} />
            </div>

            <div className="bg-white rounded-2xl border border-slate-100 p-5">
              <h3 className="text-sm font-bold text-slate-500 uppercase tracking-wider mb-4">월간 리포트</h3>
              <div className="grid grid-cols-3 sm:grid-cols-4 md:grid-cols-6 gap-2">
                {MONTH_LABELS.map((label, i) => {
                  const monthData = months.find((m) => m.month === i + 1);
                  return (
                    <button
                      key={i}
                      onClick={() => setReportMonth(i + 1)}
                      className="bg-slate-50 hover:bg-blue-50 rounded-xl p-3 text-center transition-colors"
                    >
                      <p className="text-xs font-bold text-slate-600">{label}</p>
                      {monthData ? (
                        <p className="text-[10px] text-blue-600 mt-1 font-medium">리포트</p>
                      ) : (
                        <p className="text-[10px] text-slate-300 mt-1">-</p>
                      )}
                    </button>
                  );
                })}
              </div>
            </div>
          </>
        )}
      </main>

      {reportMonth !== null && bookId && (
        <MonthlyReportModal
          bookId={bookId}
          year={year}
          month={reportMonth}
          onClose={() => setReportMonth(null)}
        />
      )}
    </div>
  );
}
