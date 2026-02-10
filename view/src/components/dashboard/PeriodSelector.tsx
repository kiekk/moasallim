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
      {viewMode === 'current' && (
        <div className="flex items-center gap-2">
          <button onClick={onPrev} className="p-2 hover:bg-slate-100 rounded-xl transition-colors">
            <svg xmlns="http://www.w3.org/2000/svg" className="h-5 w-5 text-slate-500" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 19l-7-7 7-7" />
            </svg>
          </button>
          <span className="text-lg font-bold text-slate-800 min-w-[120px] text-center">
            {year}년 {month}월
          </span>
          <button onClick={onNext} className="p-2 hover:bg-slate-100 rounded-xl transition-colors">
            <svg xmlns="http://www.w3.org/2000/svg" className="h-5 w-5 text-slate-500" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 5l7 7-7 7" />
            </svg>
          </button>
        </div>
      )}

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
