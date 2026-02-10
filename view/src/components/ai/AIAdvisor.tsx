import { useState, useEffect } from 'react';
import type { DashboardResponse } from '@/types/stats';
import { getFinancialAdviceFromDashboard } from '@/services/geminiService';

interface AIAdvisorProps {
  dashboard: DashboardResponse | undefined;
}

export default function AIAdvisor({ dashboard }: AIAdvisorProps) {
  const [advice, setAdvice] = useState('');
  const [isLoading, setIsLoading] = useState(false);

  const fetchAdvice = async () => {
    if (!dashboard) {
      setAdvice('내역을 추가하시면 AI가 당신의 소비 패턴을 분석하여 전문적인 금융 조언을 해드립니다!');
      return;
    }
    setIsLoading(true);
    try {
      const result = await getFinancialAdviceFromDashboard(dashboard);
      setAdvice(result);
    } catch {
      setAdvice('분석 엔진이 바쁩니다. 잠시 후 다시 조언을 요청해주세요.');
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    fetchAdvice();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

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
          {isLoading ? (
            <div className="flex items-center space-x-3">
              <div className="flex space-x-1">
                <div className="w-2 h-2 bg-white rounded-full animate-bounce"></div>
                <div className="w-2 h-2 bg-white rounded-full animate-bounce" style={{ animationDelay: '0.1s' }}></div>
                <div className="w-2 h-2 bg-white rounded-full animate-bounce" style={{ animationDelay: '0.2s' }}></div>
              </div>
              <span className="text-sm font-medium opacity-80 italic">Gemini가 분석 중입니다...</span>
            </div>
          ) : (
            <p className="text-indigo-50 leading-relaxed font-medium">
              "{advice}"
            </p>
          )}
        </div>

        <button
          onClick={fetchAdvice}
          disabled={isLoading}
          className="mt-6 w-full py-2 bg-white/10 hover:bg-white/20 rounded-xl text-xs font-bold uppercase tracking-widest transition-colors disabled:opacity-50"
        >
          조언 다시 받기
        </button>
      </div>
    </div>
  );
}
