import MonthNav from './MonthNav';

export type ViewMode = 'current' | 'monthly_trend' | 'yearly_trend';

interface PeriodSelectorProps {
  viewMode: ViewMode;
  setViewMode: (mode: ViewMode) => void;
  year: number;
  month: number;
  onPrev: () => void;
  onNext: () => void;
}

export default function PeriodSelector({ viewMode, setViewMode, year, month, onPrev, onNext }: PeriodSelectorProps) {
  return (
    <div className="flex flex-col sm:flex-row items-start sm:items-center gap-4">
      {viewMode === 'current' && <MonthNav year={year} month={month} onPrev={onPrev} onNext={onNext} />}

      <div className="bg-white p-1.5 rounded-2xl shadow-sm border border-slate-100 flex items-center w-full sm:w-auto">
        <button
          onClick={() => setViewMode('current')}
          className={`flex-1 sm:flex-none px-6 py-2.5 rounded-xl text-sm font-bold transition-all duration-200 ${viewMode === 'current' ? 'bg-blue-600 text-white shadow-lg shadow-blue-100' : 'text-slate-400 hover:text-slate-600'}`}
        >
          월별 요약
        </button>
        <button
          onClick={() => setViewMode('monthly_trend')}
          className={`flex-1 sm:flex-none px-6 py-2.5 rounded-xl text-sm font-bold transition-all duration-200 ${viewMode === 'monthly_trend' ? 'bg-blue-600 text-white shadow-lg shadow-blue-100' : 'text-slate-400 hover:text-slate-600'}`}
        >
          월별 추이
        </button>
        <button
          onClick={() => setViewMode('yearly_trend')}
          className={`flex-1 sm:flex-none px-6 py-2.5 rounded-xl text-sm font-bold transition-all duration-200 ${viewMode === 'yearly_trend' ? 'bg-blue-600 text-white shadow-lg shadow-blue-100' : 'text-slate-400 hover:text-slate-600'}`}
        >
          연간 추이
        </button>
      </div>
    </div>
  );
}
