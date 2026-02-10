import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { getBudgetBooks, createBudgetBook, joinByInviteCode } from '@/api/budgetBooks';
import { useBudgetBookContext } from '@/contexts/BudgetBookContext';
import { useAuthContext } from '@/contexts/AuthContext';
import LoadingSpinner from '@/components/common/LoadingSpinner';

export default function BudgetBookSelectPage() {
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const { setCurrentBookId } = useBudgetBookContext();
  const { user, logout } = useAuthContext();

  const [showCreate, setShowCreate] = useState(false);
  const [showJoin, setShowJoin] = useState(false);
  const [newName, setNewName] = useState('');
  const [newDesc, setNewDesc] = useState('');
  const [inviteCode, setInviteCode] = useState('');

  const { data: books, isLoading } = useQuery({
    queryKey: ['budgetBooks'],
    queryFn: getBudgetBooks,
  });

  const createMutation = useMutation({
    mutationFn: () => createBudgetBook({ name: newName, description: newDesc || undefined }),
    onSuccess: (book) => {
      queryClient.invalidateQueries({ queryKey: ['budgetBooks'] });
      setCurrentBookId(book.id);
      navigate('/', { replace: true });
    },
  });

  const joinMutation = useMutation({
    mutationFn: () => joinByInviteCode({ inviteCode }),
    onSuccess: (book) => {
      queryClient.invalidateQueries({ queryKey: ['budgetBooks'] });
      setCurrentBookId(book.id);
      navigate('/', { replace: true });
    },
  });

  const selectBook = (bookId: number) => {
    setCurrentBookId(bookId);
    navigate('/', { replace: true });
  };

  if (isLoading) return <LoadingSpinner />;

  return (
    <div className="min-h-screen bg-slate-50">
      <header className="bg-white border-b border-slate-200 sticky top-0 z-30">
        <div className="max-w-3xl mx-auto px-4 h-16 flex items-center justify-between">
          <h1 className="text-xl font-bold text-slate-900">모아살림</h1>
          <div className="flex items-center gap-3">
            <span className="text-sm text-slate-500">{user?.nickname}</span>
            <button onClick={logout} className="text-xs text-slate-400 hover:text-red-500 font-bold">로그아웃</button>
          </div>
        </div>
      </header>

      <main className="max-w-3xl mx-auto px-4 py-10">
        <h2 className="text-2xl font-bold text-slate-800 mb-2">가계부 선택</h2>
        <p className="text-sm text-slate-400 mb-8">관리할 가계부를 선택하거나 새로 만드세요</p>

        <div className="grid gap-4 mb-8">
          {books?.map((book) => (
            <button
              key={book.id}
              onClick={() => selectBook(book.id)}
              className="bg-white p-6 rounded-2xl border border-slate-100 shadow-sm hover:shadow-md hover:border-blue-200 transition-all text-left"
            >
              <h3 className="font-bold text-slate-800 text-lg">{book.name}</h3>
              {book.description && <p className="text-sm text-slate-400 mt-1">{book.description}</p>}
            </button>
          ))}
        </div>

        <div className="flex gap-3">
          <button
            onClick={() => { setShowCreate(true); setShowJoin(false); }}
            className="flex-1 bg-blue-600 text-white font-bold py-3 px-6 rounded-2xl hover:bg-blue-700 transition-colors"
          >
            새 가계부 만들기
          </button>
          <button
            onClick={() => { setShowJoin(true); setShowCreate(false); }}
            className="flex-1 bg-white border-2 border-slate-200 text-slate-700 font-bold py-3 px-6 rounded-2xl hover:border-blue-300 transition-colors"
          >
            초대 코드로 참여
          </button>
        </div>

        {showCreate && (
          <div className="mt-6 bg-white p-6 rounded-2xl border border-slate-100 shadow-sm space-y-4">
            <h3 className="font-bold text-slate-800">새 가계부</h3>
            <input
              value={newName}
              onChange={(e) => setNewName(e.target.value)}
              placeholder="가계부 이름"
              className="w-full bg-slate-50 border border-slate-200 rounded-xl px-4 py-3 text-sm font-medium outline-none focus:border-blue-300"
            />
            <input
              value={newDesc}
              onChange={(e) => setNewDesc(e.target.value)}
              placeholder="설명 (선택)"
              className="w-full bg-slate-50 border border-slate-200 rounded-xl px-4 py-3 text-sm font-medium outline-none focus:border-blue-300"
            />
            <button
              onClick={() => createMutation.mutate()}
              disabled={!newName.trim() || createMutation.isPending}
              className="w-full bg-blue-600 text-white font-bold py-3 rounded-xl hover:bg-blue-700 disabled:opacity-50 transition-colors"
            >
              {createMutation.isPending ? '생성 중...' : '만들기'}
            </button>
          </div>
        )}

        {showJoin && (
          <div className="mt-6 bg-white p-6 rounded-2xl border border-slate-100 shadow-sm space-y-4">
            <h3 className="font-bold text-slate-800">초대 코드 입력</h3>
            <input
              value={inviteCode}
              onChange={(e) => setInviteCode(e.target.value)}
              placeholder="초대 코드를 입력하세요"
              className="w-full bg-slate-50 border border-slate-200 rounded-xl px-4 py-3 text-sm font-medium outline-none focus:border-blue-300"
            />
            <button
              onClick={() => joinMutation.mutate()}
              disabled={!inviteCode.trim() || joinMutation.isPending}
              className="w-full bg-blue-600 text-white font-bold py-3 rounded-xl hover:bg-blue-700 disabled:opacity-50 transition-colors"
            >
              {joinMutation.isPending ? '참여 중...' : '참여하기'}
            </button>
            {joinMutation.isError && <p className="text-sm text-red-500">유효하지 않은 초대 코드입니다.</p>}
          </div>
        )}
      </main>
    </div>
  );
}
