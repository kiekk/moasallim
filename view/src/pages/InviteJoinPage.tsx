import { useState } from 'react';
import { useParams, useNavigate, Navigate } from 'react-router-dom';
import { useAuthContext } from '@/contexts/AuthContext';
import { useBudgetBookContext } from '@/contexts/BudgetBookContext';
import { useJoinByInviteCode } from '@/hooks/useBudgetBooks';

export default function InviteJoinPage() {
  const { inviteCode } = useParams<{ inviteCode: string }>();
  const { isAuthenticated, isLoading } = useAuthContext();
  const { setCurrentBookId } = useBudgetBookContext();
  const navigate = useNavigate();
  const joinMutation = useJoinByInviteCode();
  const [nickname, setNickname] = useState('');
  const [error, setError] = useState('');

  if (isLoading) {
    return <div className="min-h-screen bg-slate-50 flex items-center justify-center"><p className="text-slate-400">로딩 중...</p></div>;
  }

  if (!isAuthenticated) {
    sessionStorage.setItem('pendingInviteCode', inviteCode || '');
    return <Navigate to="/login" replace />;
  }

  const handleJoin = () => {
    if (!inviteCode) return;
    setError('');
    joinMutation.mutate(
      { inviteCode, nickname: nickname.trim() || undefined },
      {
        onSuccess: (data) => {
          setCurrentBookId(data.id);
          navigate('/', { replace: true });
        },
        onError: () => {
          setError('유효하지 않은 초대 코드이거나 이미 참여 중인 가계부입니다.');
        },
      }
    );
  };

  return (
    <div className="min-h-screen bg-slate-50 flex items-center justify-center p-4">
      <div className="bg-white rounded-3xl shadow-lg border border-slate-100 w-full max-w-sm p-8 text-center">
        <div className="w-16 h-16 bg-blue-100 rounded-2xl flex items-center justify-center mx-auto mb-4">
          <svg xmlns="http://www.w3.org/2000/svg" className="h-8 w-8 text-blue-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0z" />
          </svg>
        </div>
        <h2 className="text-xl font-bold text-slate-900 mb-2">가계부 초대</h2>
        <p className="text-sm text-slate-500 mb-6">초대 코드로 가계부에 참여합니다.</p>

        <div className="bg-slate-50 rounded-xl px-4 py-3 mb-4">
          <p className="text-xs text-slate-400 mb-1">초대 코드</p>
          <p className="font-mono font-bold text-slate-700">{inviteCode}</p>
        </div>

        <input
          type="text"
          value={nickname}
          onChange={(e) => setNickname(e.target.value)}
          placeholder="가계부에서 사용할 닉네임 (선택)"
          className="w-full px-4 py-3 border border-slate-200 rounded-xl text-sm mb-4 focus:outline-none focus:ring-2 focus:ring-blue-500"
        />

        {error && <p className="text-xs text-red-500 mb-3">{error}</p>}

        <button
          onClick={handleJoin}
          disabled={joinMutation.isPending}
          className="w-full bg-blue-600 text-white py-3 rounded-xl font-bold hover:bg-blue-700 disabled:opacity-50 transition-colors"
        >
          {joinMutation.isPending ? '참여 중...' : '가계부 참여하기'}
        </button>
      </div>
    </div>
  );
}
