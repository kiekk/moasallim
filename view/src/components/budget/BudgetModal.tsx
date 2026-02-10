import { useState } from 'react';

interface BudgetModalProps {
  currentAmount: number;
  year: number;
  month: number;
  onClose: () => void;
  onSave: (amount: number) => void;
}

export default function BudgetModal({ currentAmount, year, month, onClose, onSave }: BudgetModalProps) {
  const [amount, setAmount] = useState(currentAmount > 0 ? currentAmount.toString() : '');

  const handleAmountChange = (value: string) => {
    const num = value.replace(/[^0-9]/g, '');
    setAmount(num);
  };

  return (
    <div className="fixed inset-0 bg-slate-900/40 backdrop-blur-sm z-50 flex items-center justify-center p-4">
      <div className="bg-white rounded-[2rem] shadow-2xl w-full max-w-md overflow-hidden">
        <div className="p-6 border-b border-slate-100 flex justify-between items-center bg-slate-50/80">
          <div className="flex items-center space-x-2">
            <div className="w-2 h-6 rounded-full bg-blue-600"></div>
            <h2 className="text-xl font-bold text-slate-800">{year}년 {month}월 예산 설정</h2>
          </div>
          <button onClick={onClose} className="p-2 hover:bg-slate-200 rounded-full transition-colors text-slate-400">
            <svg xmlns="http://www.w3.org/2000/svg" className="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2.5} d="M6 18L18 6M6 6l12 12" />
            </svg>
          </button>
        </div>

        <div className="p-8 space-y-6">
          <div>
            <label className="block text-[10px] font-black text-slate-400 uppercase tracking-[0.2em] mb-3 ml-1">월간 예산 금액</label>
            <div className="relative flex items-center">
              <span className="absolute left-4 text-2xl font-black text-blue-300">₩</span>
              <input
                autoFocus
                type="text"
                placeholder="0"
                value={amount ? Number(amount).toLocaleString() : ''}
                onChange={(e) => handleAmountChange(e.target.value)}
                className="w-full text-3xl font-black text-slate-800 bg-slate-50 border-2 border-slate-100 rounded-2xl pl-12 pr-6 py-4 outline-none transition-all focus:bg-white focus:shadow-lg focus:border-blue-100 focus:ring-4 focus:ring-blue-50 placeholder:text-slate-200 tabular-nums"
              />
            </div>
          </div>
        </div>

        <div className="p-6 bg-slate-50 border-t border-slate-100">
          <button
            onClick={() => onSave(Number(amount) || 0)}
            className="w-full py-4 bg-blue-600 hover:bg-blue-700 text-white font-black rounded-2xl shadow-lg shadow-blue-100 transition-all transform active:scale-95"
          >
            예산 저장하기
          </button>
        </div>
      </div>
    </div>
  );
}
