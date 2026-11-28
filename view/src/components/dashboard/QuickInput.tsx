import { useState } from 'react';
import { useCreateTransaction } from '@/hooks/useTransactions';
import { useCategories } from '@/hooks/useCategories';

const QUICK_ITEMS = [
  { label: '커피', emoji: '☕', defaultAmount: 5000 },
  { label: '편의점', emoji: '🏪', defaultAmount: 3000 },
  { label: '점심', emoji: '🍱', defaultAmount: 10000 },
  { label: '교통', emoji: '🚌', defaultAmount: 1500 },
  { label: '마트', emoji: '🛒', defaultAmount: 30000 },
  { label: '배달', emoji: '🛵', defaultAmount: 20000 },
];

interface QuickInputProps {
  bookId: number;
  memberId: number;
}

export default function QuickInput({ bookId, memberId }: QuickInputProps) {
  const [selected, setSelected] = useState<typeof QUICK_ITEMS[0] | null>(null);
  const [amount, setAmount] = useState('');
  const createTx = useCreateTransaction(bookId);
  const { data: categories } = useCategories(bookId, 'EXPENSE');

  const handleQuickAdd = () => {
    if (!selected || !amount) return;
    const defaultCategory = categories?.[0];
    if (!defaultCategory) return;

    createTx.mutate({
      categoryId: defaultCategory.id,
      memberId,
      type: 'EXPENSE',
      amount: Number(amount),
      description: selected.label,
      transactionDate: new Date().toISOString().split('T')[0],
    }, {
      onSuccess: () => { setSelected(null); setAmount(''); },
    });
  };

  return (
    <div className="bg-white rounded-2xl border border-slate-100 shadow-sm p-4 mb-6">
      <h4 className="text-xs font-bold text-slate-400 uppercase tracking-widest mb-3">빠른 입력</h4>
      <div className="flex gap-2 flex-wrap mb-3">
        {QUICK_ITEMS.map((item) => (
          <button
            key={item.label}
            onClick={() => { setSelected(item); setAmount(String(item.defaultAmount)); }}
            className={`px-3 py-2 rounded-xl text-sm font-medium transition-all flex items-center gap-1.5 ${
              selected?.label === item.label
                ? 'bg-blue-100 text-blue-700 ring-2 ring-blue-300'
                : 'bg-slate-50 text-slate-600 hover:bg-slate-100'
            }`}
          >
            <span>{item.emoji}</span>
            <span>{item.label}</span>
          </button>
        ))}
      </div>
      {selected && (
        <div className="flex gap-2 items-center">
          <span className="text-lg">{selected.emoji}</span>
          <input
            type="number"
            value={amount}
            onChange={(e) => setAmount(e.target.value)}
            className="flex-1 bg-slate-50 border border-slate-200 rounded-xl px-4 py-2.5 text-sm font-bold outline-none focus:ring-2 focus:ring-blue-500"
            placeholder="금액"
          />
          <button
            onClick={handleQuickAdd}
            disabled={createTx.isPending || !amount}
            className="bg-blue-600 text-white px-4 py-2.5 rounded-xl text-sm font-bold hover:bg-blue-700 disabled:opacity-50 transition-colors"
          >
            {createTx.isPending ? '...' : '추가'}
          </button>
          <button onClick={() => setSelected(null)} className="p-2 text-slate-400 hover:text-slate-600">
            <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" /></svg>
          </button>
        </div>
      )}
    </div>
  );
}
