import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { getBudgetBooks, createBudgetBook, joinByInviteCode, deleteBudgetBook } from '@/api/budgetBooks';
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

  const deleteBookMutation = useMutation({
    mutationFn: (bookId: number) => deleteBudgetBook(bookId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['budgetBooks'] });
    },
  });

  const selectBook = (bookId: number) => {
    setCurrentBookId(bookId);
    navigate('/', { replace: true });
  };

  const handleDeleteBook = (bookId: number, name: string) => {
    if (window.confirm(`"${name}" 가계부를 삭제하시겠습니까? 모든 데이터가 삭제됩니다.`)) {
      deleteBookMutation.mutate(bookId);
    }
  };

  if (isLoading) return <LoadingSpinner />;

  const myBooks = books?.filter((b) => b.ownerId === user?.id) ?? [];
  const joinedBooks = books?.filter((b) => b.ownerId !== user?.id) ?? [];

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

        {/* 내가 만든 가계부 */}
        {myBooks.length > 0 && (
          <div className="mb-8">
            <h3 className="text-xs font-bold text-slate-400 uppercase tracking-widest mb-3">내가 만든 가계부</h3>
            <div className="grid gap-3">
              {myBooks.map((book) => (
                <div key={book.id} className="bg-white rounded-2xl border border-slate-100 shadow-sm hover:shadow-md hover:border-blue-200 transition-all flex items-center">
                  <button
                    onClick={() => selectBook(book.id)}
                    className="flex-1 p-5 text-left"
                  >
                    <div className="flex items-center gap-2">
                      <h4 className="font-bold text-slate-800 text-lg">{book.name}</h4>
                      <span className="text-[10px] font-bold px-1.5 py-0.5 bg-amber-50 text-amber-600 rounded">방장</span>
                    </div>
                    {book.description && <p className="text-sm text-slate-400 mt-1">{book.description}</p>}
                  </button>
                  <button
                    onClick={() => handleDeleteBook(book.id, book.name)}
                    className="p-3 mr-3 text-slate-300 hover:text-red-500 hover:bg-red-50 rounded-xl transition-colors"
                    title="삭제"
                  >
                    <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" /></svg>
                  </button>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* 참여 중인 가계부 */}
        {joinedBooks.length > 0 && (
          <div className="mb-8">
            <h3 className="text-xs font-bold text-slate-400 uppercase tracking-widest mb-3">참여 중인 가계부</h3>
            <div className="grid gap-3">
              {joinedBooks.map((book) => (
                <button
                  key={book.id}
                  onClick={() => selectBook(book.id)}
                  className="bg-white p-5 rounded-2xl border border-slate-100 shadow-sm hover:shadow-md hover:border-blue-200 transition-all text-left"
                >
                  <div className="flex items-center gap-2">
                    <h4 className="font-bold text-slate-800 text-lg">{book.name}</h4>
                    <span className="text-[10px] font-bold px-1.5 py-0.5 bg-blue-50 text-blue-600 rounded">참여</span>
                  </div>
                  {book.description && <p className="text-sm text-slate-400 mt-1">{book.description}</p>}
                </button>
              ))}
            </div>
          </div>
        )}

        {(!books || books.length === 0) && (
          <div className="text-center py-12 text-slate-400 text-sm mb-8">
            가계부가 없습니다. 새로 만들거나 초대 코드로 참여하세요.
          </div>
        )}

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
