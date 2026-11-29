import { useState } from 'react';
import { Navigate } from 'react-router-dom';
import Header from '@/components/common/Header';
import { useBudgetBookContext } from '@/contexts/BudgetBookContext';
import { useCategories, useCreateCategory, useUpdateCategory, useDeleteCategory } from '@/hooks/useCategories';
import type { CategoryResponse, CategoryCreateRequest, CategoryUpdateRequest } from '@/types/category';

type CategoryType = 'EXPENSE' | 'INCOME';

interface ModalState {
  open: boolean;
  type: CategoryType;
  editing: CategoryResponse | null;
}

const EXPENSE_EMOJIS = ['🍔', '🛒', '🏠', '🚗', '🚌', '💊', '👕', '🎬', '📱', '💡', '📚', '✈️', '🎁', '💈', '🐶', '☕', '🍺', '💳', '🏥', '🔧'];
const INCOME_EMOJIS = ['💰', '💵', '🏦', '📈', '💼', '🎯', '🏆', '🎓', '💻', '🏪'];

const INITIAL_FORM = { name: '', icon: '', color: '#6366f1' };

export default function CategoryPage() {
  const { currentBookId } = useBudgetBookContext();
  const bookId = currentBookId;

  const { data: expenseCategories } = useCategories(bookId, 'EXPENSE');
  const { data: incomeCategories } = useCategories(bookId, 'INCOME');

  const createCategory = useCreateCategory(bookId);
  const updateCategory = useUpdateCategory(bookId);
  const deleteCategory = useDeleteCategory(bookId);

  const [modal, setModal] = useState<ModalState>({ open: false, type: 'EXPENSE', editing: null });
  const [form, setForm] = useState(INITIAL_FORM);

  if (!bookId) return <Navigate to="/books" replace />;

  const openCreate = (type: CategoryType) => {
    setForm(INITIAL_FORM);
    setModal({ open: true, type, editing: null });
  };

  const openEdit = (cat: CategoryResponse) => {
    setForm({ name: cat.name, icon: cat.icon ?? '', color: cat.color ?? '#6366f1' });
    setModal({ open: true, type: cat.type as CategoryType, editing: cat });
  };

  const closeModal = () => setModal((m) => ({ ...m, open: false }));

  const handleSubmit = () => {
    if (!form.name.trim()) return;
    if (modal.editing) {
      const req: CategoryUpdateRequest = {
        name: form.name.trim(),
        icon: form.icon || undefined,
        color: form.color || undefined,
      };
      updateCategory.mutate({ id: modal.editing.id, req }, { onSuccess: closeModal });
    } else {
      const req: CategoryCreateRequest = {
        name: form.name.trim(),
        type: modal.type,
        icon: form.icon || undefined,
        color: form.color || undefined,
      };
      createCategory.mutate(req, { onSuccess: closeModal });
    }
  };

  const handleDelete = (cat: CategoryResponse) => {
    if (window.confirm(`"${cat.name}" 카테고리를 삭제하시겠습니까?`)) {
      deleteCategory.mutate(cat.id);
    }
  };

  const isPending = createCategory.isPending || updateCategory.isPending;

  return (
    <div className="min-h-screen bg-slate-50 text-slate-900 pb-20 md:pb-0">
      <Header />
      <main className="max-w-3xl mx-auto px-4 py-8">
        <h2 className="text-2xl font-bold mb-8">카테고리 관리</h2>

        <CategorySection
          title="지출 카테고리"
          categories={expenseCategories ?? []}
          onAdd={() => openCreate('EXPENSE')}
          onEdit={openEdit}
          onDelete={handleDelete}
        />

        <CategorySection
          title="수입 카테고리"
          categories={incomeCategories ?? []}
          onAdd={() => openCreate('INCOME')}
          onEdit={openEdit}
          onDelete={handleDelete}
          className="mt-8"
        />
      </main>

      {modal.open && (
        <div
          className="fixed inset-0 bg-black/40 z-50 flex items-center justify-center p-4"
          onClick={closeModal}
        >
          <div
            className="bg-white rounded-3xl shadow-2xl w-full max-w-md p-6"
            onClick={(e) => e.stopPropagation()}
          >
            <h3 className="text-lg font-bold mb-5">
              {modal.editing
                ? '카테고리 수정'
                : modal.type === 'EXPENSE'
                ? '지출 카테고리 추가'
                : '수입 카테고리 추가'}
            </h3>

            <div className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">이름</label>
                <input
                  type="text"
                  value={form.name}
                  onChange={(e) => setForm((p) => ({ ...p, name: e.target.value }))}
                  className="w-full px-4 py-3 border border-slate-200 rounded-xl text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
                  placeholder="카테고리 이름"
                  autoFocus
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">아이콘</label>
                <div className="flex flex-wrap gap-1.5 p-3 border border-slate-200 rounded-xl max-h-32 overflow-y-auto">
                  {(modal.type === 'EXPENSE' ? EXPENSE_EMOJIS : INCOME_EMOJIS).map((emoji) => (
                    <button
                      key={emoji}
                      type="button"
                      onClick={() => setForm((p) => ({ ...p, icon: emoji }))}
                      className={`w-9 h-9 flex items-center justify-center rounded-lg text-lg transition-all ${
                        form.icon === emoji
                          ? 'bg-blue-100 ring-2 ring-blue-400 scale-110'
                          : 'hover:bg-slate-100'
                      }`}
                    >
                      {emoji}
                    </button>
                  ))}
                </div>
                {form.icon && (
                  <div className="mt-2 flex items-center gap-2">
                    <span className="text-sm text-slate-500">선택됨:</span>
                    <span className="text-2xl">{form.icon}</span>
                    <button type="button" onClick={() => setForm(p => ({...p, icon: ''}))} className="text-xs text-slate-400 hover:text-red-500">초기화</button>
                  </div>
                )}
              </div>
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">색상</label>
                <div className="flex items-center gap-3">
                  <input
                    type="color"
                    value={form.color}
                    onChange={(e) => setForm((p) => ({ ...p, color: e.target.value }))}
                    className="w-12 h-12 rounded-xl border border-slate-200 cursor-pointer p-0.5"
                  />
                  <span className="text-sm text-slate-500">{form.color}</span>
                </div>
              </div>
            </div>

            <div className="flex gap-2 mt-6">
              <button
                onClick={handleSubmit}
                disabled={isPending || !form.name.trim()}
                className="flex-1 bg-blue-600 text-white py-3 rounded-xl font-medium hover:bg-blue-700 disabled:opacity-50 transition-colors"
              >
                {isPending ? '저장 중...' : '저장'}
              </button>
              <button
                onClick={closeModal}
                className="flex-1 bg-slate-100 text-slate-700 py-3 rounded-xl font-medium hover:bg-slate-200 transition-colors"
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

interface CategorySectionProps {
  title: string;
  categories: CategoryResponse[];
  onAdd: () => void;
  onEdit: (cat: CategoryResponse) => void;
  onDelete: (cat: CategoryResponse) => void;
  className?: string;
}

function CategorySection({ title, categories, onAdd, onEdit, onDelete, className = '' }: CategorySectionProps) {
  const sorted = [...categories].sort((a, b) => a.sortOrder - b.sortOrder);

  return (
    <div className={`bg-white rounded-2xl border border-slate-100 shadow-sm p-6 ${className}`}>
      <div className="flex items-center justify-between mb-4">
        <h3 className="font-bold text-slate-800 text-lg">{title}</h3>
        <button
          onClick={onAdd}
          className="flex items-center gap-1.5 text-sm font-medium text-blue-600 hover:text-blue-700 px-3 py-1.5 bg-blue-50 hover:bg-blue-100 rounded-xl transition-colors"
        >
          <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 4v16m8-8H4" />
          </svg>
          추가
        </button>
      </div>

      {sorted.length === 0 ? (
        <p className="text-sm text-slate-400 py-4 text-center">카테고리가 없습니다.</p>
      ) : (
        <ul className="divide-y divide-slate-50">
          {sorted.map((cat) => (
            <li key={cat.id} className="flex items-center gap-3 py-3">
              <div
                className="w-8 h-8 rounded-xl flex items-center justify-center text-white text-sm font-bold shrink-0"
                style={{ backgroundColor: cat.color ?? '#94a3b8' }}
              >
                {cat.icon ? cat.icon : cat.name.charAt(0)}
              </div>
              <div className="flex-1 min-w-0">
                <p className="text-sm font-medium text-slate-800 truncate">{cat.name}</p>
                <p className="text-xs text-slate-400">순서 {cat.sortOrder}</p>
              </div>
              <div className="flex items-center gap-1 shrink-0">
                <button
                  onClick={() => onEdit(cat)}
                  className="p-1.5 text-blue-500 hover:bg-blue-50 rounded-lg transition-colors"
                  title="수정"
                >
                  <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15.232 5.232l3.536 3.536m-2.036-5.036a2.5 2.5 0 113.536 3.536L6.5 21.036H3v-3.572L16.732 3.732z" />
                  </svg>
                </button>
                <button
                  onClick={() => onDelete(cat)}
                  className="p-1.5 text-red-400 hover:bg-red-50 rounded-lg transition-colors"
                  title="삭제"
                >
                  <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                  </svg>
                </button>
              </div>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}
