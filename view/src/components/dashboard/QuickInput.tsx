import { useState } from 'react';
import { Link } from 'react-router-dom';
import { useCreateTransaction } from '@/hooks/useTransactions';
import { useCategories } from '@/hooks/useCategories';
import { todayLocal } from '@/utils/format';
import type { CategoryResponse } from '@/types/category';

const QUICK_ITEMS = [
  { label: '커피', emoji: '☕', defaultAmount: 5000, keywords: ['커피', '카페', '간식', '식비'] },
  { label: '편의점', emoji: '🏪', defaultAmount: 3000, keywords: ['편의점', '간식', '생활', '식비'] },
  { label: '점심', emoji: '🍱', defaultAmount: 10000, keywords: ['점심', '외식', '식비', '식사'] },
  { label: '교통', emoji: '🚌', defaultAmount: 1500, keywords: ['교통', '차량', '대중교통'] },
  { label: '마트', emoji: '🛒', defaultAmount: 30000, keywords: ['마트', '장보기', '식료품', '생활', '식비'] },
  { label: '배달', emoji: '🛵', defaultAmount: 20000, keywords: ['배달', '외식', '식비'] },
];

type QuickItem = typeof QUICK_ITEMS[0];

const storageKey = (bookId: number, label: string) => `moasallim_quick_category_${bookId}_${label}`;

function pickCategoryId(bookId: number, item: QuickItem, categories: CategoryResponse[]): string {
  const saved = localStorage.getItem(storageKey(bookId, item.label));
  if (saved && categories.some((c) => String(c.id) === saved)) return saved;
  for (const keyword of item.keywords) {
    const match = categories.find((c) => c.name.includes(keyword));
    if (match) return String(match.id);
  }
  return categories.length > 0 ? String(categories[0].id) : '';
}

interface QuickInputProps {
  bookId: number;
  memberId: number;
}

export default function QuickInput({ bookId, memberId }: QuickInputProps) {
  const [selected, setSelected] = useState<QuickItem | null>(null);
  const [amount, setAmount] = useState('');
  const [categoryId, setCategoryId] = useState('');
  const createTx = useCreateTransaction(bookId);
  const { data: categories } = useCategories(bookId, 'EXPENSE');

  const handleSelect = (item: QuickItem) => {
    createTx.reset();
    setSelected(item);
    setAmount(String(item.defaultAmount));
    setCategoryId(pickCategoryId(bookId, item, categories ?? []));
  };

  const handleCategoryChange = (value: string) => {
    setCategoryId(value);
    if (selected) localStorage.setItem(storageKey(bookId, selected.label), value);
  };

  const handleQuickAdd = () => {
    if (!selected || !categoryId || createTx.isPending) return;
    if (amount.trim() === '' || !(Number(amount) > 0)) return;

    createTx.mutate({
      categoryId: Number(categoryId),
      memberId,
      type: 'EXPENSE',
      amount: Math.round(Number(amount)),
      description: selected.label,
      transactionDate: todayLocal(),
    }, {
      onSuccess: () => { setSelected(null); setAmount(''); },
    });
  };

  const noCategories = categories != null && categories.length === 0;

  return (
    <div className="bg-white rounded-2xl border border-slate-100 shadow-sm p-4">
      <h4 className="text-xs font-bold text-slate-400 mb-3">빠른 입력</h4>
      {noCategories ? (
        <p className="text-sm text-slate-500">
          지출 카테고리가 없습니다.{' '}
          <Link to="/categories" className="font-bold text-blue-600">카테고리 만들기</Link>
        </p>
      ) : (
        <div className="flex gap-2 flex-wrap">
          {QUICK_ITEMS.map((item) => (
            <button
              key={item.label}
              onClick={() => handleSelect(item)}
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
      )}
      {selected && !noCategories && (
        <div className="mt-3 space-y-2">
          <div className="flex gap-2 items-center">
            <select
              value={categoryId}
              onChange={(e) => handleCategoryChange(e.target.value)}
              aria-label="카테고리"
              className="w-28 shrink-0 bg-slate-50 border border-slate-200 rounded-xl px-2 py-2.5 text-sm font-medium outline-none focus:ring-2 focus:ring-blue-500"
            >
              {categories?.map((c) => (
                <option key={c.id} value={c.id}>{c.name}</option>
              ))}
            </select>
            <input
              type="number"
              inputMode="numeric"
              value={amount}
              onChange={(e) => setAmount(e.target.value)}
              onKeyDown={(e) => { if (e.key === 'Enter') handleQuickAdd(); }}
              aria-label="금액"
              className="min-w-0 flex-1 bg-slate-50 border border-slate-200 rounded-xl px-3 py-2.5 text-sm font-bold outline-none focus:ring-2 focus:ring-blue-500"
              placeholder="금액"
            />
            <button
              onClick={handleQuickAdd}
              disabled={createTx.isPending || !amount || !categoryId}
              className="shrink-0 bg-blue-600 text-white px-4 py-2.5 rounded-xl text-sm font-bold hover:bg-blue-700 disabled:opacity-50 transition-colors"
            >
              {createTx.isPending ? '...' : '추가'}
            </button>
            <button onClick={() => setSelected(null)} aria-label="닫기" className="shrink-0 p-2 text-slate-400 hover:text-slate-600">
              <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" /></svg>
            </button>
          </div>
          {createTx.isError && (
            <p className="text-xs font-medium text-red-500">저장하지 못했습니다. 잠시 후 다시 시도해 주세요.</p>
          )}
        </div>
      )}
    </div>
  );
}
