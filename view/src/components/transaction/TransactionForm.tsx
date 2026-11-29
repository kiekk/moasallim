import React, { useState, useEffect } from 'react';
import { useCategories } from '@/hooks/useCategories';
import { useMembers } from '@/hooks/useMembers';
import { useBudgetBookContext } from '@/contexts/BudgetBookContext';
import { useAuthContext } from '@/contexts/AuthContext';
import { todayLocal } from '@/utils/format';
import type { TransactionResponse, TransactionType, PaymentType } from '@/types/transaction';

const CARD_COMPANIES = ['신한카드', '삼성카드', 'NH카드', '현대카드', 'KB국민카드', '롯데카드', '하나카드', 'BC카드'];
const BANKS = ['신한은행', '우리은행', 'KB국민은행', '하나은행', 'NH농협은행', 'IBK기업은행', '카카오뱅크', '토스뱅크'];

interface TransactionFormProps {
  initialData?: TransactionResponse;
  onClose: () => void;
  onSubmit: (data: {
    id?: number;
    categoryId: number;
    memberId: number;
    type: TransactionType;
    amount: number;
    description: string;
    transactionDate: string;
    paymentType?: PaymentType;
    paymentDetail?: string;
    accountNumber?: string;
  }) => void;
}

export default function TransactionForm({ initialData, onClose, onSubmit }: TransactionFormProps) {
  const { currentBookId } = useBudgetBookContext();
  const [type, setType] = useState<TransactionType>(
    (initialData?.type as TransactionType) || 'EXPENSE'
  );

  const { data: categories } = useCategories(currentBookId, type);
  const { data: members } = useMembers(currentBookId);
  const { user } = useAuthContext();

  const [formData, setFormData] = useState({
    amount: initialData?.amount.toString() || '',
    categoryId: initialData?.categoryId.toString() || '',
    description: initialData?.description || '',
    transactionDate: initialData?.transactionDate || todayLocal(),
    memberId: initialData?.memberId.toString() || '',
    paymentType: (initialData?.paymentType as PaymentType) || '',
    paymentDetail: initialData?.paymentDetail || '',
    accountNumber: initialData?.accountNumber || '',
  });

  useEffect(() => {
    if (categories?.length && !formData.categoryId) {
      setFormData((prev) => ({ ...prev, categoryId: String(categories[0].id) }));
    }
  }, [categories, formData.categoryId]);

  useEffect(() => {
    if (members?.length && !formData.memberId) {
      const mine = members.find((m) => m.memberId === user?.id) ?? members[0];
      setFormData((prev) => ({ ...prev, memberId: String(mine.id) }));
    }
  }, [members, formData.memberId, user?.id]);

  useEffect(() => {
    if (!initialData && categories?.length) {
      setFormData((prev) => ({ ...prev, categoryId: String(categories[0].id) }));
    }
  }, [type, categories, initialData]);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!formData.amount || !formData.categoryId || !formData.memberId) return;
    onSubmit({
      id: initialData?.id,
      categoryId: Number(formData.categoryId),
      memberId: Number(formData.memberId),
      type,
      amount: Math.round(Number(formData.amount)),
      description: formData.description,
      transactionDate: formData.transactionDate,
      paymentType: formData.paymentType || undefined,
      paymentDetail: formData.paymentDetail || undefined,
      accountNumber: formData.accountNumber || undefined,
    });
  };

  const isEdit = !!initialData;

  return (
    <div className="fixed inset-0 bg-slate-900/40 backdrop-blur-sm z-50 flex items-center justify-center p-4">
      <div className="bg-white rounded-[2rem] shadow-2xl w-full max-w-md overflow-hidden">
        <div className="p-6 border-b border-slate-100 flex justify-between items-center bg-slate-50/80">
          <div className="flex items-center space-x-2">
            <div className={`w-2 h-6 rounded-full ${type === 'EXPENSE' ? 'bg-red-500' : 'bg-emerald-500'}`}></div>
            <h2 className="text-xl font-bold text-slate-800">{isEdit ? '내역 수정' : '새로운 내역'}</h2>
          </div>
          <button onClick={onClose} className="p-2 hover:bg-slate-200 rounded-full transition-colors text-slate-400">
            <svg xmlns="http://www.w3.org/2000/svg" className="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2.5} d="M6 18L18 6M6 6l12 12" />
            </svg>
          </button>
        </div>

        <form onSubmit={handleSubmit} className="p-8 space-y-6">
          <div className="flex bg-slate-100 p-1.5 rounded-2xl">
            <button
              type="button"
              onClick={() => setType('EXPENSE')}
              className={`flex-1 py-3 px-4 rounded-xl text-sm font-bold transition-all duration-200 ${type === 'EXPENSE' ? 'bg-white text-red-500 shadow-sm' : 'text-slate-400 hover:text-slate-600'}`}
            >
              지출
            </button>
            <button
              type="button"
              onClick={() => setType('INCOME')}
              className={`flex-1 py-3 px-4 rounded-xl text-sm font-bold transition-all duration-200 ${type === 'INCOME' ? 'bg-white text-emerald-500 shadow-sm' : 'text-slate-400 hover:text-slate-600'}`}
            >
              수입
            </button>
          </div>

          <div className="space-y-4">
            <div>
              <label className="block text-[10px] font-black text-slate-400 uppercase tracking-[0.2em] mb-3 ml-1">금액</label>
              <div className="relative flex items-center">
                <span className={`absolute left-4 text-2xl font-black transition-colors ${type === 'EXPENSE' ? 'text-red-300' : 'text-emerald-300'}`}>₩</span>
                <input
                  required
                  autoFocus
                  type="number"
                  placeholder="0"
                  value={formData.amount}
                  onChange={(e) => setFormData((prev) => ({ ...prev, amount: e.target.value }))}
                  className={`w-full text-3xl font-black text-slate-800 bg-slate-50 border-2 border-slate-100 rounded-2xl pl-12 pr-6 py-4 outline-none transition-all focus:bg-white focus:shadow-lg ${type === 'EXPENSE' ? 'focus:border-red-100 focus:ring-4 focus:ring-red-50' : 'focus:border-emerald-100 focus:ring-4 focus:ring-emerald-50'} placeholder:text-slate-200 tabular-nums`}
                />
              </div>
            </div>

            <div className="grid grid-cols-2 gap-4">
              <div>
                <label className="block text-[10px] font-black text-slate-400 uppercase tracking-[0.2em] mb-2 ml-1">사용자</label>
                <select
                  value={formData.memberId}
                  onChange={(e) => setFormData((prev) => ({ ...prev, memberId: e.target.value }))}
                  className="w-full bg-slate-50 border-2 border-slate-100 rounded-xl px-4 py-3 text-sm font-bold text-slate-700 outline-none focus:bg-white focus:border-blue-100 transition-all cursor-pointer appearance-none"
                >
                  {members?.map((m) => (
                    <option key={m.id} value={m.id}>
                      {m.nickname || m.memberNickname}
                    </option>
                  ))}
                </select>
              </div>
              <div>
                <label className="block text-[10px] font-black text-slate-400 uppercase tracking-[0.2em] mb-2 ml-1">날짜</label>
                <input
                  type="date"
                  value={formData.transactionDate}
                  onChange={(e) => setFormData((prev) => ({ ...prev, transactionDate: e.target.value }))}
                  className="w-full bg-slate-50 border-2 border-slate-100 rounded-xl px-4 py-3 text-sm font-bold text-slate-700 outline-none focus:bg-white focus:border-blue-100 transition-all cursor-pointer"
                />
              </div>
            </div>

            <div>
              <label className="block text-[10px] font-black text-slate-400 uppercase tracking-[0.2em] mb-2 ml-1">카테고리</label>
              <select
                value={formData.categoryId}
                onChange={(e) => setFormData((prev) => ({ ...prev, categoryId: e.target.value }))}
                className="w-full bg-slate-50 border-2 border-slate-100 rounded-xl px-4 py-3 text-sm font-bold text-slate-700 outline-none focus:bg-white focus:border-blue-100 transition-all cursor-pointer appearance-none"
              >
                {categories?.map((cat) => (
                  <option key={cat.id} value={cat.id}>
                    {cat.name}
                  </option>
                ))}
              </select>
            </div>

            <div>
              <label className="block text-[10px] font-black text-slate-400 uppercase tracking-[0.2em] mb-2 ml-1">결제수단</label>
              <div className="flex bg-slate-100 p-1 rounded-xl mb-3">
                {(['CARD', 'CASH', 'ACCOUNT'] as const).map((pt) => (
                  <button
                    key={pt}
                    type="button"
                    onClick={() => setFormData(prev => ({ ...prev, paymentType: pt, paymentDetail: '', accountNumber: '' }))}
                    className={`flex-1 py-2 px-3 rounded-lg text-xs font-bold transition-all ${
                      formData.paymentType === pt ? 'bg-white text-blue-600 shadow-sm' : 'text-slate-400 hover:text-slate-600'
                    }`}
                  >
                    {pt === 'CARD' ? '카드' : pt === 'CASH' ? '현금' : '계좌'}
                  </button>
                ))}
              </div>

              {formData.paymentType === 'CARD' && (
                <select
                  value={formData.paymentDetail}
                  onChange={(e) => setFormData(prev => ({ ...prev, paymentDetail: e.target.value }))}
                  className="w-full bg-slate-50 border-2 border-slate-100 rounded-xl px-4 py-3 text-sm font-bold text-slate-700 outline-none focus:bg-white focus:border-blue-100 transition-all cursor-pointer appearance-none"
                >
                  <option value="">카드사 선택</option>
                  {CARD_COMPANIES.map(c => <option key={c} value={c}>{c}</option>)}
                </select>
              )}

              {formData.paymentType === 'ACCOUNT' && (
                <div className="space-y-3">
                  <select
                    value={formData.paymentDetail}
                    onChange={(e) => setFormData(prev => ({ ...prev, paymentDetail: e.target.value }))}
                    className="w-full bg-slate-50 border-2 border-slate-100 rounded-xl px-4 py-3 text-sm font-bold text-slate-700 outline-none focus:bg-white focus:border-blue-100 transition-all cursor-pointer appearance-none"
                  >
                    <option value="">은행 선택</option>
                    {BANKS.map(b => <option key={b} value={b}>{b}</option>)}
                  </select>
                  <input
                    type="text"
                    placeholder="계좌번호"
                    value={formData.accountNumber}
                    onChange={(e) => setFormData(prev => ({ ...prev, accountNumber: e.target.value }))}
                    className="w-full bg-slate-50 border-2 border-slate-100 rounded-xl px-5 py-3 text-sm font-bold text-slate-700 outline-none focus:bg-white focus:border-blue-100 transition-all placeholder:text-slate-300"
                  />
                </div>
              )}
            </div>

            <div>
              <label className="block text-[10px] font-black text-slate-400 uppercase tracking-[0.2em] mb-2 ml-1">내용</label>
              <input
                type="text"
                placeholder="어디에 사용하셨나요?"
                value={formData.description}
                onChange={(e) => setFormData((prev) => ({ ...prev, description: e.target.value }))}
                className="w-full bg-slate-50 border-2 border-slate-100 rounded-xl px-5 py-4 text-sm font-bold text-slate-700 outline-none focus:bg-white focus:border-blue-100 transition-all placeholder:text-slate-300"
              />
            </div>
          </div>

          <button
            type="submit"
            className={`w-full py-4 px-6 rounded-2xl font-black text-white text-lg transition-all transform active:scale-[0.98] shadow-xl hover:-translate-y-1 ${type === 'EXPENSE' ? 'bg-red-500 hover:bg-red-600 shadow-red-100' : 'bg-emerald-500 hover:bg-emerald-600 shadow-emerald-100'}`}
          >
            {isEdit ? '수정 완료' : (type === 'EXPENSE' ? '지출 기록' : '수입 기록')}
          </button>
        </form>
      </div>
    </div>
  );
}
