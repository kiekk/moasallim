import { PieChart, Pie, Cell, ResponsiveContainer, Tooltip, BarChart, Bar, XAxis, YAxis, CartesianGrid } from 'recharts';
import { COLORS } from '@/utils/constants';
import type { DashboardResponse, CategoryBreakdownResponse, DailyTrendResponse, MonthlyTrendResponse, AnnualTrendResponse } from '@/types/stats';
import type { ViewMode } from './PeriodSelector';

interface DashboardProps {
  dashboard: DashboardResponse | undefined;
  categoryBreakdown: CategoryBreakdownResponse | undefined;
  dailyTrend: DailyTrendResponse | undefined;
  monthlyTrend: MonthlyTrendResponse | undefined;
  annualTrend: AnnualTrendResponse | undefined;
  viewMode: ViewMode;
}

export default function Dashboard({
  dashboard,
  categoryBreakdown,
  dailyTrend,
  monthlyTrend,
  annualTrend,
  viewMode,
}: DashboardProps) {
  const summary = dashboard?.summary ?? { totalIncome: 0, totalExpense: 0, balance: 0 };
  const comparison = dashboard?.comparison;

  const categoryData = (categoryBreakdown?.items ?? [])
    .filter((i) => i.type === 'EXPENSE')
    .map((i) => ({ name: i.categoryName, value: i.totalAmount }));

  const isTrendMode = viewMode === 'monthly_trend' || viewMode === 'yearly_trend';

  const trendData = (() => {
    if (viewMode === 'monthly_trend' && monthlyTrend) {
      return monthlyTrend.items.map((i) => ({
        label: `${i.year}-${String(i.month).padStart(2, '0')}`,
        income: i.totalIncome,
        expense: i.totalExpense,
      }));
    }
    if (viewMode === 'yearly_trend' && annualTrend) {
      return annualTrend.items.map((i) => ({
        label: `${i.year}년`,
        income: i.totalIncome,
        expense: i.totalExpense,
      }));
    }
    if (viewMode === 'current' && dailyTrend) {
      return dailyTrend.items.map((i) => ({
        label: `${i.day}일`,
        income: i.totalIncome,
        expense: i.totalExpense,
      }));
    }
    return [];
  })();

  return (
    <div className="space-y-6">
      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        <div className="bg-white p-6 rounded-3xl shadow-sm border border-slate-100 transition-all hover:shadow-md relative overflow-hidden group">
          <div className="relative z-10">
            <p className="text-sm font-semibold text-slate-400 uppercase tracking-wider">
              {isTrendMode ? '누적 자산' : '이번 달 잔액'}
            </p>
            <p className={`text-2xl font-bold mt-1 tabular-nums ${summary.balance >= 0 ? 'text-blue-600' : 'text-red-600'}`}>
              ₩{summary.balance.toLocaleString()}
            </p>
            {viewMode === 'current' && comparison && (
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
        <div className="bg-white p-6 rounded-3xl shadow-sm border border-slate-100">
          <p className="text-sm font-semibold text-slate-400 uppercase tracking-wider">총 수입</p>
          <p className="text-2xl font-bold mt-1 text-emerald-600 tabular-nums">
            +₩{summary.totalIncome.toLocaleString()}
          </p>
        </div>
        <div className="bg-white p-6 rounded-3xl shadow-sm border border-slate-100">
          <p className="text-sm font-semibold text-slate-400 uppercase tracking-wider">총 지출</p>
          <p className="text-2xl font-bold mt-1 text-red-500 tabular-nums">
            -₩{summary.totalExpense.toLocaleString()}
          </p>
        </div>
      </div>

      <div className="grid grid-cols-1 gap-6">
        {isTrendMode ? (
          <div className="bg-white p-6 sm:p-8 rounded-3xl shadow-sm border border-slate-100 flex flex-col min-h-[450px]" key={`trend-${viewMode}`}>
            <div className="flex flex-col sm:flex-row justify-between items-start sm:items-center mb-8 gap-4">
              <h3 className="text-xl font-bold text-slate-800">
                {viewMode === 'monthly_trend' ? '월별 수입/지출 추이' : '연간 자산 흐름 분석'}
              </h3>
              <div className="flex flex-wrap gap-4 bg-slate-50 px-4 py-2 rounded-2xl">
                <div className="flex items-center gap-1.5"><div className="w-3 h-3 bg-[#10b981] rounded-full"></div><span className="text-[10px] font-bold text-slate-500">수입</span></div>
                <div className="flex items-center gap-1.5"><div className="w-3 h-3 bg-[#ef4444] rounded-full"></div><span className="text-[10px] font-bold text-slate-500">지출</span></div>
              </div>
            </div>
            <div className="flex-1 w-full min-h-[320px]">
              {trendData.length > 0 ? (
                <ResponsiveContainer width="100%" height="100%">
                  <BarChart data={trendData} margin={{ top: 10, right: 30, left: 10, bottom: 0 }}>
                    <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#f1f5f9" />
                    <XAxis dataKey="label" axisLine={false} tickLine={false} tick={{ fontSize: 10, fill: '#94a3b8', fontWeight: 600 }} dy={10} />
                    <YAxis axisLine={false} tickLine={false} tick={{ fontSize: 10, fill: '#94a3b8', fontWeight: 600 }} tickFormatter={(val) => `₩${(val / 10000).toLocaleString()}만`} />
                    <Tooltip
                      cursor={{ fill: '#f8fafc' }}
                      contentStyle={{ borderRadius: '16px', border: 'none', boxShadow: '0 10px 15px -3px rgb(0 0 0 / 0.1)' }}
                      formatter={(value: number) => `₩${value.toLocaleString()}`}
                    />
                    <Bar dataKey="income" fill="#10b981" radius={[4, 4, 0, 0]} name="수입" barSize={24} />
                    <Bar dataKey="expense" fill="#ef4444" radius={[4, 4, 0, 0]} name="지출" barSize={24} />
                  </BarChart>
                </ResponsiveContainer>
              ) : (
                <div className="h-full flex items-center justify-center text-slate-400 italic bg-slate-50 rounded-2xl">데이터가 부족합니다.</div>
              )}
            </div>
          </div>
        ) : (
          <div className="grid grid-cols-1 xl:grid-cols-2 gap-6">
            <div className="bg-white p-6 sm:p-8 rounded-3xl shadow-sm border border-slate-100 flex flex-col">
              <div className="flex justify-between items-center mb-6">
                <h3 className="text-xl font-bold text-slate-800">지출 구성비</h3>
              </div>
              <div className="flex flex-col md:flex-row items-center gap-4 flex-1">
                <div className="w-full md:w-2/5 h-[200px]">
                  {categoryData.length > 0 ? (
                    <ResponsiveContainer width="100%" height="100%">
                      <PieChart>
                        <Pie data={categoryData} cx="50%" cy="50%" innerRadius="65%" outerRadius="85%" paddingAngle={4} dataKey="value">
                          {categoryData.map((_entry, index) => <Cell key={`cell-${index}`} fill={COLORS[index % COLORS.length]} stroke="none" />)}
                        </Pie>
                        <Tooltip />
                      </PieChart>
                    </ResponsiveContainer>
                  ) : <div className="h-full flex items-center justify-center text-slate-400 italic bg-slate-50 rounded-2xl w-full">데이터 없음</div>}
                </div>
                <div className="w-full md:w-3/5 space-y-3 overflow-y-auto max-h-[250px] pr-1">
                  {categoryData.map((cat, index) => (
                    <div key={cat.name}>
                      <div className="flex justify-between text-xs font-bold mb-1">
                        <div className="flex items-center space-x-2"><div className="w-2 h-2 rounded-full" style={{ backgroundColor: COLORS[index % COLORS.length] }}></div><span>{cat.name}</span></div>
                        <span>{summary.totalExpense > 0 ? ((cat.value / summary.totalExpense) * 100).toFixed(1) : '0'}%</span>
                      </div>
                      <div className="w-full bg-slate-100 h-1.5 rounded-full">
                        <div className="h-full rounded-full transition-all duration-700" style={{ width: `${Math.min(100, (cat.value / Math.max(1, summary.totalExpense)) * 100)}%`, backgroundColor: COLORS[index % COLORS.length] }}></div>
                      </div>
                    </div>
                  ))}
                </div>
              </div>
            </div>

            <div className="bg-white p-6 sm:p-8 rounded-3xl shadow-sm border border-slate-100 flex flex-col">
              <div className="flex justify-between items-center mb-6">
                <h3 className="text-xl font-bold text-slate-800">이번 달 일별 흐름</h3>
              </div>
              <div className="flex-1 w-full min-h-[250px]">
                {trendData.length > 0 ? (
                  <ResponsiveContainer width="100%" height="100%">
                    <BarChart data={trendData}>
                      <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#f1f5f9" />
                      <XAxis dataKey="label" axisLine={false} tickLine={false} tick={{ fontSize: 10, fill: '#94a3b8' }} />
                      <YAxis axisLine={false} tickLine={false} tick={{ fontSize: 10, fill: '#94a3b8' }} />
                      <Tooltip
                        cursor={{ fill: '#f8fafc' }}
                        contentStyle={{ borderRadius: '16px', border: 'none', boxShadow: '0 10px 15px -3px rgb(0 0 0 / 0.1)' }}
                        formatter={(value: number) => `₩${value.toLocaleString()}`}
                      />
                      <Bar dataKey="income" fill="#10b981" radius={[4, 4, 0, 0]} name="수입" />
                      <Bar dataKey="expense" fill="#ef4444" radius={[4, 4, 0, 0]} name="지출" />
                    </BarChart>
                  </ResponsiveContainer>
                ) : <div className="h-full flex items-center justify-center text-slate-400 italic bg-slate-50 rounded-2xl">데이터 없음</div>}
              </div>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
