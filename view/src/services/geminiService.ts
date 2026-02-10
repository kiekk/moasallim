import { GoogleGenAI } from "@google/genai";
import type { DashboardResponse } from "@/types/stats";

export const getFinancialAdviceFromDashboard = async (dashboard: DashboardResponse): Promise<string> => {
  const ai = new GoogleGenAI({ apiKey: process.env.API_KEY });

  const { summary, budget, comparison } = dashboard;

  const prompt = `
    다음 가계부 요약을 바탕으로 2-3문장 내외의 전문적인 금융 조언을 한국어로 제공해주세요.
    총 수입: ${summary.totalIncome.toLocaleString()}원
    총 지출: ${summary.totalExpense.toLocaleString()}원
    잔액: ${summary.balance.toLocaleString()}원
    월간 예산: ${budget.amount.toLocaleString()}원 (사용: ${budget.usedAmount.toLocaleString()}원, ${Math.round(budget.usagePercent)}%)
    전월 대비: ${comparison.direction === 'UP' ? '증가' : comparison.direction === 'DOWN' ? '감소' : '동일'} (${comparison.changePercent.toFixed(1)}%)

    실질적으로 자산 관리에 도움이 되는 팁을 친절한 말투로 설명해주세요.
  `;

  try {
    const response = await ai.models.generateContent({
      model: 'gemini-3-flash-preview',
      contents: prompt,
      config: {
        systemInstruction: "당신은 전문 자산 관리사입니다. 사용자의 소비 패턴을 분석하여 한국어로 정확하고 친절하게 조언합니다.",
        temperature: 0.7,
      },
    });

    return response.text || "지출 내역을 분석 중입니다. 더 많은 내역을 입력하시면 구체적인 조언이 가능합니다.";
  } catch (error) {
    console.error("Gemini API Error:", error);
    return "현재 조언을 생성할 수 없습니다. 잠시 후 다시 시도해주세요.";
  }
};
