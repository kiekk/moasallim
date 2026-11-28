import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import type { DashboardResponse } from '@/types/stats';
import { useBudgetBookContext } from '@/contexts/BudgetBookContext';
import { useAiAdvice } from '@/hooks/useAiAdvice';

interface AIAdvisorProps {
  dashboard: DashboardResponse | undefined;
}

export default function AIAdvisor({ dashboard }: AIAdvisorProps) {
  const { currentBookId } = useBudgetBookContext();
  const navigate = useNavigate();
  const aiAdvice = useAiAdvice(currentBookId);
  const [advice, setAdvice] = useState('');

  const fetchAdvice = () => {
    if (!dashboard) {
      setAdvice('내역을 추가하시면 AI가 당신의 소비 패턴을 분석하여 전문적인 금융 조언을 해드립니다!');
      return;
    }

    const { summary, budget, comparison } = dashboard;
    const dashboardSummary = `총 수입: ${summary.totalIncome.toLocaleString()}원, 총 지출: ${summary.totalExpense.toLocaleString()}원, 잔액: ${summary.balance.toLocaleString()}원, 월간 예산: ${budget.amount.toLocaleString()}원 (사용: ${budget.usedAmount.toLocaleString()}원, ${Math.round(budget.usagePercent)}%), 전월 대비: ${comparison.direction === 'UP' ? '증가' : comparison.direction === 'DOWN' ? '감소' : '동일'} (${comparison.changePercent.toFixed(1)}%)`;

    aiAdvice.mutate({ dashboardSummary }, {
      onSuccess: (data) => setAdvice(data.advice),
      onError: () => setAdvice('분석 엔진이 바쁩니다. 잠시 후 다시 조언을 요청해주세요.'),
    });
  };

  return (
    <div className="bg-gradient-to-br from-indigo-600 to-blue-700 rounded-3xl p-6 shadow-xl shadow-blue-200 text-white relative overflow-hidden">
      <div className="absolute top-0 right-0 -mr-16 -mt-16 w-48 h-48 bg-white/10 rounded-full blur-3xl"></div>

      <div className="relative z-10">
        <div className="flex items-center space-x-3 mb-4">
          <div className="p-2 bg-white/20 rounded-xl">
            <svg xmlns="http://www.w3.org/2000/svg" className="h-6 w-6 text-white" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9.663 17h4.673M12 3v1m6.364 1.636l-.707.707M21 12h-1M4 12H3m3.364-6.364l-.707-.707M6.343 17.657l-.707.707m12.728 0l-.707-.707M12 7a5 5 0 015 5 5 5 0 01-5 5 5 5 0 01-5-5 5 5 0 015-5z" />
            </svg>
          </div>
          <h3 className="font-bold text-lg">AI 금융 비서</h3>
        </div>

        <div className="min-h-[100px] flex flex-col justify-center">
          {aiAdvice.isPending ? (
            <div className="flex items-center space-x-3">
              <div className="flex space-x-1">
                <div className="w-2 h-2 bg-white rounded-full animate-bounce"></div>
                <div className="w-2 h-2 bg-white rounded-full animate-bounce" style={{ animationDelay: '0.1s' }}></div>
                <div className="w-2 h-2 bg-white rounded-full animate-bounce" style={{ animationDelay: '0.2s' }}></div>
              </div>
              <span className="text-sm font-medium opacity-80 italic">Gemini가 분석 중입니다...</span>
            </div>
          ) : advice ? (
            <p className="text-indigo-50 leading-relaxed font-medium">
              "{advice}"
            </p>
          ) : (
            <p className="text-indigo-200 text-sm">
              버튼을 눌러 AI 금융 조언을 받아보세요.
            </p>
          )}
        </div>

        <div className="mt-6 space-y-2">
          <button
            onClick={fetchAdvice}
            disabled={aiAdvice.isPending}
            className="w-full py-2 bg-white/10 hover:bg-white/20 rounded-xl text-xs font-bold uppercase tracking-widest transition-colors disabled:opacity-50"
          >
            {advice ? '조언 다시 받기' : '조언 받기'}
          </button>
          <button
            onClick={() => navigate('/settings')}
            className="w-full py-1.5 text-xs text-indigo-200 hover:text-white transition-colors"
          >
            Gemini API 키 설정
          </button>
        </div>
      </div>
    </div>
  );
}
