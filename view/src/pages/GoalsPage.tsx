import { useState } from 'react';
import { Navigate } from 'react-router-dom';
import { useBudgetBookContext } from '@/contexts/BudgetBookContext';
import Header from '@/components/common/Header';
import {
  useSpendingGoals,
  useCreateSpendingGoal,
  useUpdateSpendingGoal,
  useDeleteSpendingGoal,
} from '@/hooks/useSpendingGoals';
import { useCategories } from '@/hooks/useCategories';
import type { SpendingGoalResponse, SpendingGoalCreateRequest, SpendingGoalUpdateRequest } from '@/types/spendingGoal';

function ProgressBar({ percent }: { percent: number }) {
  const clamped = Math.min(percent, 100);
  const color =
    percent > 100
      ? 'bg-red-500'
      : percent >= 80
      ? 'bg-yellow-400'
      : 'bg-emerald-500';

  return (
    <div className="w-full bg-slate-100 rounded-full h-2.5 overflow-hidden">
      <div
        className={`h-2.5 rounded-full transition-all ${color}`}
        style={{ width: `${clamped}%` }}
      />
    </div>
  );
}

function percentLabel(percent: number) {
  const color =
    percent > 100
      ? 'text-red-500'
      : percent >= 80
      ? 'text-yellow-500'
      : 'text-emerald-600';
  return <span className={`text-sm font-bold ${color}`}>{percent.toFixed(1)}%</span>;
}

const defaultForm = (year: number, month: number): SpendingGoalCreateRequest => ({
  name: '',
  targetAmount: 0,
  categoryId: undefined,
  year,
  month,
});

export default function GoalsPage() {
  const { currentBookId } = useBudgetBookContext();
  const bookId = currentBookId;

  const now = new Date();
  const [year, setYear] = useState(now.getFullYear());
  const [month, setMonth] = useState(now.getMonth() + 1);

  const { data: goals = [], isLoading } = useSpendingGoals(bookId, year, month);
  const { data: categories = [] } = useCategories(bookId, 'EXPENSE');

  const create = useCreateSpendingGoal(bookId);
  const update = useUpdateSpendingGoal(bookId);
  const remove = useDeleteSpendingGoal(bookId);

  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editing, setEditing] = useState<SpendingGoalResponse | null>(null);
  const [form, setForm] = useState<SpendingGoalCreateRequest>(defaultForm(year, month));

  if (!bookId) return <Navigate to="/books" replace />;

  const openCreate = () => {
    setEditing(null);
    setForm(defaultForm(year, month));
    setIsModalOpen(true);
  };

  const openEdit = (goal: SpendingGoalResponse) => {
    setEditing(goal);
    setForm({
      name: goal.name,
      targetAmount: goal.targetAmount,
      categoryId: goal.categoryId ?? undefined,
      year: goal.year,
      month: goal.month,
    });
    setIsModalOpen(true);
  };

  const handleSubmit = () => {
    if (editing) {
      const req: SpendingGoalUpdateRequest = {
        name: form.name,
        targetAmount: form.targetAmount,
        categoryId: form.categoryId,
      };
      update.mutate({ id: editing.id, req }, { onSuccess: () => setIsModalOpen(false) });
    } else {
      create.mutate(form, { onSuccess: () => setIsModalOpen(false) });
    }
  };

  const handleDelete = (id: number) => {
    if (window.confirm('목표를 삭제하시겠습니까?')) {
      remove.mutate(id);
    }
  };

  return (
    <div className="min-h-screen bg-slate-50 text-slate-900 pb-20 md:pb-0">
      <Header />
      <main className="max-w-3xl mx-auto px-4 py-8">
        <div className="flex items-center justify-between mb-6">
          <h2 className="text-2xl font-bold">소비 목표</h2>
          <button
            onClick={openCreate}
            className="bg-blue-600 text-white px-4 py-2 rounded-xl text-sm font-medium hover:bg-blue-700"
          >
            + 추가
          </button>
        </div>

        <div className="flex items-center gap-2 mb-6">
          <select
            value={year}
            onChange={(e) => setYear(Number(e.target.value))}
            className="px-3 py-2 border border-slate-200 rounded-xl text-sm bg-white"
          >
            {Array.from({ length: 5 }, (_, i) => now.getFullYear() - 2 + i).map((y) => (
              <option key={y} value={y}>{y}년</option>
            ))}
          </select>
          <select
            value={month}
            onChange={(e) => setMonth(Number(e.target.value))}
            className="px-3 py-2 border border-slate-200 rounded-xl text-sm bg-white"
          >
            {Array.from({ length: 12 }, (_, i) => i + 1).map((m) => (
              <option key={m} value={m}>{m}월</option>
            ))}
          </select>
        </div>

        {isLoading ? (
          <div className="text-center text-slate-400 py-16">로딩 중...</div>
        ) : goals.length === 0 ? (
          <div className="text-center text-slate-400 py-16">이 달의 목표가 없습니다.</div>
        ) : (
          <div className="space-y-4">
            {goals.map((goal) => (
              <div
                key={goal.id}
                className="bg-white rounded-2xl border border-slate-100 p-5"
              >
                <div className="flex items-start justify-between mb-2">
                  <div>
                    <p className="font-semibold">{goal.name}</p>
                    {goal.categoryName && (
                      <p className="text-xs text-slate-400">{goal.categoryName}</p>
                    )}
                  </div>
                  <div className="flex items-center gap-2">
                    {percentLabel(goal.achievementPercent)}
                    <button
                      onClick={() => openEdit(goal)}
                      className="text-xs text-blue-600 hover:text-blue-700 font-medium"
                    >
                      수정
                    </button>
                    <button
                      onClick={() => handleDelete(goal.id)}
                      className="text-xs text-red-500 hover:text-red-600 font-medium"
                    >
                      삭제
                    </button>
                  </div>
                </div>
                <ProgressBar percent={goal.achievementPercent} />
                <div className="flex justify-between mt-2 text-xs text-slate-500">
                  <span>현재: ₩{goal.currentAmount.toLocaleString()}</span>
                  <span>목표: ₩{goal.targetAmount.toLocaleString()}</span>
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
              {editing ? '목표 수정' : '목표 추가'}
            </h3>

            <div className="space-y-4">
              <label className="block">
                <span className="text-xs font-medium text-slate-500 mb-1 block">목표 이름</span>
                <input
                  type="text"
                  value={form.name}
                  onChange={(e) => setForm((f) => ({ ...f, name: e.target.value }))}
                  className="w-full px-3 py-2 border border-slate-200 rounded-xl text-sm bg-white"
                  placeholder="예: 외식비 절약"
                />
              </label>

              <label className="block">
                <span className="text-xs font-medium text-slate-500 mb-1 block">목표 금액 (원)</span>
                <input
                  type="number"
                  min={0}
                  value={form.targetAmount || ''}
                  onChange={(e) => setForm((f) => ({ ...f, targetAmount: Number(e.target.value) }))}
                  className="w-full px-3 py-2 border border-slate-200 rounded-xl text-sm bg-white"
                  placeholder="0"
                />
              </label>

              <label className="block">
                <span className="text-xs font-medium text-slate-500 mb-1 block">카테고리 (선택)</span>
                <select
                  value={form.categoryId ?? ''}
                  onChange={(e) =>
                    setForm((f) => ({
                      ...f,
                      categoryId: e.target.value ? Number(e.target.value) : undefined,
                    }))
                  }
                  className="w-full px-3 py-2 border border-slate-200 rounded-xl text-sm bg-white"
                >
                  <option value="">전체 지출</option>
                  {categories.map((c) => (
                    <option key={c.id} value={c.id}>{c.name}</option>
                  ))}
                </select>
              </label>

              {!editing && (
                <div className="grid grid-cols-2 gap-3">
                  <label className="block">
                    <span className="text-xs font-medium text-slate-500 mb-1 block">연도</span>
                    <input
                      type="number"
                      value={form.year}
                      onChange={(e) => setForm((f) => ({ ...f, year: Number(e.target.value) }))}
                      className="w-full px-3 py-2 border border-slate-200 rounded-xl text-sm bg-white"
                    />
                  </label>
                  <label className="block">
                    <span className="text-xs font-medium text-slate-500 mb-1 block">월</span>
                    <input
                      type="number"
                      min={1}
                      max={12}
                      value={form.month}
                      onChange={(e) => setForm((f) => ({ ...f, month: Number(e.target.value) }))}
                      className="w-full px-3 py-2 border border-slate-200 rounded-xl text-sm bg-white"
                    />
                  </label>
                </div>
              )}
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
