import { useState } from 'react';
import { Navigate } from 'react-router-dom';
import { useBudgetBookContext } from '@/contexts/BudgetBookContext';
import Header from '@/components/common/Header';
import {
  useRecurringTransactions,
  useCreateRecurring,
  useUpdateRecurring,
  useDeleteRecurring,
  useToggleRecurring,
} from '@/hooks/useRecurring';
import { useCategories } from '@/hooks/useCategories';
import { useMembers } from '@/hooks/useMembers';
import type { RecurringTransactionResponse, RecurringTransactionCreateRequest } from '@/types/recurring';

const PAYMENT_TYPES = [
  { value: 'CARD', label: '카드' },
  { value: 'CASH', label: '현금' },
  { value: 'ACCOUNT', label: '계좌이체' },
];

const defaultForm = (): RecurringTransactionCreateRequest => ({
  categoryId: 0,
  memberId: 0,
  type: 'EXPENSE',
  amount: 0,
  description: '',
  paymentType: '',
  paymentDetail: '',
  dayOfMonth: 1,
});

export default function RecurringPage() {
  const { currentBookId } = useBudgetBookContext();
  const bookId = currentBookId;

  const { data: list = [], isLoading } = useRecurringTransactions(bookId);
  const { data: categories = [] } = useCategories(bookId);
  const { data: members = [] } = useMembers(bookId);

  const create = useCreateRecurring(bookId);
  const update = useUpdateRecurring(bookId);
  const remove = useDeleteRecurring(bookId);
  const toggle = useToggleRecurring(bookId);

  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editing, setEditing] = useState<RecurringTransactionResponse | null>(null);
  const [form, setForm] = useState<RecurringTransactionCreateRequest>(defaultForm());

  if (!bookId) return <Navigate to="/books" replace />;

  const openCreate = () => {
    setEditing(null);
    setForm(defaultForm());
    setIsModalOpen(true);
  };

  const openEdit = (item: RecurringTransactionResponse) => {
    setEditing(item);
    setForm({
      categoryId: item.categoryId,
      memberId: item.memberId,
      type: item.type as 'INCOME' | 'EXPENSE',
      amount: item.amount,
      description: item.description ?? '',
      paymentType: item.paymentType ?? '',
      paymentDetail: item.paymentDetail ?? '',
      dayOfMonth: item.dayOfMonth,
    });
    setIsModalOpen(true);
  };

  const handleSubmit = () => {
    const req = { ...form, categoryId: Number(form.categoryId), memberId: Number(form.memberId) };
    if (editing) {
      update.mutate({ id: editing.id, req }, { onSuccess: () => setIsModalOpen(false) });
    } else {
      create.mutate(req, { onSuccess: () => setIsModalOpen(false) });
    }
  };

  const handleDelete = (id: number) => {
    if (window.confirm('정기 거래를 삭제하시겠습니까?')) {
      remove.mutate(id);
    }
  };

  const filteredCategories = categories.filter((c) => !form.type || c.type === form.type);

  return (
    <div className="min-h-screen bg-slate-50 text-slate-900 pb-20 md:pb-0">
      <Header />
      <main className="max-w-3xl mx-auto px-4 py-8">
        <div className="flex items-center justify-between mb-6">
          <h2 className="text-2xl font-bold">정기지출 관리</h2>
          <button
            onClick={openCreate}
            className="bg-blue-600 text-white px-4 py-2 rounded-xl text-sm font-medium hover:bg-blue-700"
          >
            + 추가
          </button>
        </div>

        {isLoading ? (
          <div className="text-center text-slate-400 py-16">로딩 중...</div>
        ) : list.length === 0 ? (
          <div className="text-center text-slate-400 py-16">등록된 정기 거래가 없습니다.</div>
        ) : (
          <div className="space-y-3">
            {list.map((item) => (
              <div
                key={item.id}
                className="bg-white rounded-2xl border border-slate-100 px-5 py-4 flex items-center justify-between gap-4"
              >
                <div className="flex items-center gap-3 min-w-0">
                  <span
                    className={`px-2 py-0.5 rounded-full text-xs font-bold flex-shrink-0 ${
                      item.type === 'INCOME'
                        ? 'bg-emerald-100 text-emerald-700'
                        : 'bg-red-100 text-red-600'
                    }`}
                  >
                    {item.type === 'INCOME' ? '수입' : '지출'}
                  </span>
                  <div className="min-w-0">
                    <p className="font-semibold truncate">{item.description ?? '(설명 없음)'}</p>
                    <p className="text-xs text-slate-400">
                      {item.categoryName} · 매월 {item.dayOfMonth}일 · {item.memberNickname ?? '나'}
                    </p>
                  </div>
                </div>
                <div className="flex items-center gap-3 flex-shrink-0">
                  <span
                    className={`font-bold ${item.type === 'INCOME' ? 'text-emerald-600' : 'text-red-500'}`}
                  >
                    ₩{item.amount.toLocaleString()}
                  </span>
                  <button
                    onClick={() => toggle.mutate(item.id)}
                    className={`relative inline-flex h-6 w-11 items-center rounded-full transition-colors ${
                      item.isActive ? 'bg-blue-600' : 'bg-slate-200'
                    }`}
                    title={item.isActive ? '비활성화' : '활성화'}
                  >
                    <span
                      className={`inline-block h-4 w-4 transform rounded-full bg-white shadow transition-transform ${
                        item.isActive ? 'translate-x-6' : 'translate-x-1'
                      }`}
                    />
                  </button>
                  <button
                    onClick={() => openEdit(item)}
                    className="text-xs text-blue-600 hover:text-blue-700 font-medium"
                  >
                    수정
                  </button>
                  <button
                    onClick={() => handleDelete(item.id)}
                    className="text-xs text-red-500 hover:text-red-600 font-medium"
                  >
                    삭제
                  </button>
                </div>
              </div>
            ))}
          </div>
        )}
      </main>

      {isModalOpen && (
        <div className="fixed inset-0 bg-black/50 z-50 flex items-center justify-center p-4">
          <div className="bg-white rounded-3xl shadow-2xl w-full max-w-md p-6">
            <h3 className="text-lg font-bold mb-5">
              {editing ? '정기 거래 수정' : '정기 거래 추가'}
            </h3>

            <div className="space-y-4">
              <div className="grid grid-cols-2 gap-3">
                <label className="block">
                  <span className="text-xs font-medium text-slate-500 mb-1 block">유형</span>
                  <select
                    value={form.type}
                    onChange={(e) => setForm((f) => ({ ...f, type: e.target.value as 'INCOME' | 'EXPENSE', categoryId: 0 }))}
                    className="w-full px-3 py-2 border border-slate-200 rounded-xl text-sm bg-white"
                  >
                    <option value="EXPENSE">지출</option>
                    <option value="INCOME">수입</option>
                  </select>
                </label>
                <label className="block">
                  <span className="text-xs font-medium text-slate-500 mb-1 block">매월 날짜</span>
                  <input
                    type="number"
                    min={1}
                    max={28}
                    value={form.dayOfMonth}
                    onChange={(e) => setForm((f) => ({ ...f, dayOfMonth: Number(e.target.value) }))}
                    className="w-full px-3 py-2 border border-slate-200 rounded-xl text-sm bg-white"
                  />
                </label>
              </div>

              <label className="block">
                <span className="text-xs font-medium text-slate-500 mb-1 block">금액 (원)</span>
                <input
                  type="number"
                  min={0}
                  value={form.amount || ''}
                  onChange={(e) => setForm((f) => ({ ...f, amount: Number(e.target.value) }))}
                  className="w-full px-3 py-2 border border-slate-200 rounded-xl text-sm bg-white"
                  placeholder="0"
                />
              </label>

              <label className="block">
                <span className="text-xs font-medium text-slate-500 mb-1 block">카테고리</span>
                <select
                  value={form.categoryId}
                  onChange={(e) => setForm((f) => ({ ...f, categoryId: Number(e.target.value) }))}
                  className="w-full px-3 py-2 border border-slate-200 rounded-xl text-sm bg-white"
                >
                  <option value={0}>선택</option>
                  {filteredCategories.map((c) => (
                    <option key={c.id} value={c.id}>{c.name}</option>
                  ))}
                </select>
              </label>

              <label className="block">
                <span className="text-xs font-medium text-slate-500 mb-1 block">멤버</span>
                <select
                  value={form.memberId}
                  onChange={(e) => setForm((f) => ({ ...f, memberId: Number(e.target.value) }))}
                  className="w-full px-3 py-2 border border-slate-200 rounded-xl text-sm bg-white"
                >
                  <option value={0}>선택</option>
                  {members.map((m) => (
                    <option key={m.id} value={m.id}>{m.nickname ?? m.memberNickname}</option>
                  ))}
                </select>
              </label>

              <label className="block">
                <span className="text-xs font-medium text-slate-500 mb-1 block">설명</span>
                <input
                  type="text"
                  value={form.description ?? ''}
                  onChange={(e) => setForm((f) => ({ ...f, description: e.target.value }))}
                  className="w-full px-3 py-2 border border-slate-200 rounded-xl text-sm bg-white"
                  placeholder="예: 넷플릭스 구독"
                />
              </label>

              <label className="block">
                <span className="text-xs font-medium text-slate-500 mb-1 block">결제 방법</span>
                <select
                  value={form.paymentType ?? ''}
                  onChange={(e) => setForm((f) => ({ ...f, paymentType: e.target.value }))}
                  className="w-full px-3 py-2 border border-slate-200 rounded-xl text-sm bg-white"
                >
                  <option value="">선택 안 함</option>
                  {PAYMENT_TYPES.map((pt) => (
                    <option key={pt.value} value={pt.value}>{pt.label}</option>
                  ))}
                </select>
              </label>
            </div>

            <div className="flex gap-2 mt-6">
              <button
                onClick={handleSubmit}
                disabled={create.isPending || update.isPending}
                className="flex-1 bg-blue-600 text-white py-2.5 rounded-xl text-sm font-bold hover:bg-blue-700 disabled:opacity-50"
              >
                {create.isPending || update.isPending ? '저장 중...' : '저장'}
              </button>
              <button
                onClick={() => setIsModalOpen(false)}
                className="flex-1 bg-slate-100 text-slate-700 py-2.5 rounded-xl text-sm font-bold hover:bg-slate-200"
              >
                취소
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
