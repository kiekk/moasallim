import { useState } from 'react';
import { Navigate } from 'react-router-dom';
import Header from '@/components/common/Header';
import { useBudgetBookContext } from '@/contexts/BudgetBookContext';
import { useAuthContext } from '@/contexts/AuthContext';
import { useMembers, useGenerateInviteCode, useRemoveMember } from '@/hooks/useBudgetBooks';

export default function MembersPage() {
  const { currentBookId } = useBudgetBookContext();
  const { user } = useAuthContext();
  const bookId = currentBookId;
  const { data: members } = useMembers(bookId);
  const generateInvite = useGenerateInviteCode(bookId);
  const removeMember = useRemoveMember(bookId);
  const [inviteLink, setInviteLink] = useState('');
  const [copied, setCopied] = useState(false);

  if (!bookId) return <Navigate to="/books" replace />;

  const handleGenerateLink = () => {
    generateInvite.mutate(undefined as any, {
      onSuccess: (data) => {
        const link = `${window.location.origin}/invite/${data.inviteCode}`;
        setInviteLink(link);
        setCopied(false);
      },
    });
  };

  const handleCopy = async () => {
    await navigator.clipboard.writeText(inviteLink);
    setCopied(true);
    setTimeout(() => setCopied(false), 2000);
  };

  const handleShare = async () => {
    if (navigator.share) {
      try {
        await navigator.share({ title: '모아살림 가계부 초대', text: '가계부에 참여해 주세요!', url: inviteLink });
      } catch { /* user cancelled */ }
    } else {
      handleCopy();
    }
  };

  const handleRemove = (memberId: number, name: string) => {
    if (window.confirm(`${name}님을 가계부에서 내보내시겠습니까?\n${name}님이 쓴 내역과 정기지출은 지워지지 않고 가계부 소유자 이름으로 바뀝니다.`)) {
      removeMember.mutate(memberId);
    }
  };

  const currentMember = members?.find(m => m.memberId === user?.id);
  const isOwner = currentMember?.role === 'OWNER';

  return (
    <div className="min-h-screen bg-slate-50 text-slate-900 pb-20 md:pb-0">
      <Header />
      <main className="max-w-2xl mx-auto px-4 py-8">
        <h2 className="text-2xl font-bold mb-6">멤버 관리</h2>

        {/* Invite section */}
        <div className="bg-white rounded-2xl border border-slate-100 shadow-sm p-6 mb-6">
          <h3 className="font-bold text-slate-800 mb-3">멤버 초대</h3>
          <p className="text-sm text-slate-500 mb-4">초대 링크를 생성하여 가족이나 파트너에게 공유하세요.</p>

          {!inviteLink ? (
            <button
              onClick={handleGenerateLink}
              disabled={generateInvite.isPending}
              className="bg-blue-600 text-white px-5 py-2.5 rounded-xl text-sm font-bold hover:bg-blue-700 disabled:opacity-50 transition-colors flex items-center gap-2"
            >
              <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M13.828 10.172a4 4 0 00-5.656 0l-4 4a4 4 0 105.656 5.656l1.102-1.101m-.758-4.899a4 4 0 005.656 0l4-4a4 4 0 00-5.656-5.656l-1.1 1.1" /></svg>
              {generateInvite.isPending ? '생성 중...' : '초대 링크 생성'}
            </button>
          ) : (
            <div className="space-y-3">
              <div className="flex items-center gap-2 bg-slate-50 rounded-xl px-4 py-3">
                <input
                  readOnly
                  value={inviteLink}
                  className="flex-1 bg-transparent text-sm font-mono text-slate-600 outline-none truncate"
                />
              </div>
              <div className="flex gap-2">
                <button
                  onClick={handleCopy}
                  className="flex-1 bg-slate-100 text-slate-700 py-2.5 rounded-xl text-sm font-bold hover:bg-slate-200 transition-colors flex items-center justify-center gap-2"
                >
                  <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M8 16H6a2 2 0 01-2-2V6a2 2 0 012-2h8a2 2 0 012 2v2m-6 12h8a2 2 0 002-2v-8a2 2 0 00-2-2h-8a2 2 0 00-2 2v8a2 2 0 002 2z" /></svg>
                  {copied ? '복사됨!' : '복사'}
                </button>
                <button
                  onClick={handleShare}
                  className="flex-1 bg-blue-600 text-white py-2.5 rounded-xl text-sm font-bold hover:bg-blue-700 transition-colors flex items-center justify-center gap-2"
                >
                  <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M8.684 13.342C8.886 12.938 9 12.482 9 12c0-.482-.114-.938-.316-1.342m0 2.684a3 3 0 110-2.684m0 2.684l6.632 3.316m-6.632-6l6.632-3.316m0 0a3 3 0 105.367-2.684 3 3 0 00-5.367 2.684zm0 9.316a3 3 0 105.368 2.684 3 3 0 00-5.368-2.684z" /></svg>
                  공유
                </button>
              </div>
              <button onClick={handleGenerateLink} className="text-xs text-slate-400 hover:text-slate-600">새 링크 생성</button>
            </div>
          )}
        </div>

        {/* Member list */}
        <div className="bg-white rounded-2xl border border-slate-100 shadow-sm p-6">
          <div className="flex items-center justify-between mb-4">
            <h3 className="font-bold text-slate-800">멤버 목록</h3>
            <span className="text-xs text-slate-400 font-medium">{members?.length ?? 0}명</span>
          </div>

          <ul className="divide-y divide-slate-50">
            {members?.map((member) => (
              <li key={member.id} className="flex items-center gap-3 py-3">
                <div className="w-10 h-10 rounded-full bg-slate-200 flex items-center justify-center shrink-0">
                  <svg xmlns="http://www.w3.org/2000/svg" className="h-5 w-5 text-slate-500" viewBox="0 0 20 20" fill="currentColor">
                    <path fillRule="evenodd" d="M10 9a3 3 0 100-6 3 3 0 000 6zm-7 9a7 7 0 1114 0H3z" clipRule="evenodd" />
                  </svg>
                </div>
                <div className="flex-1 min-w-0">
                  <div className="flex items-center gap-2">
                    <p className="text-sm font-bold text-slate-800 truncate">
                      {member.nickname || member.memberNickname}
                    </p>
                    {member.role === 'OWNER' && (
                      <span className="text-[10px] font-bold px-1.5 py-0.5 bg-amber-50 text-amber-600 rounded">방장</span>
                    )}
                    {member.memberId === user?.id && (
                      <span className="text-[10px] font-bold px-1.5 py-0.5 bg-blue-50 text-blue-600 rounded">나</span>
                    )}
                  </div>
                  <p className="text-xs text-slate-400">{member.joinedAt?.slice(0, 10)} 가입</p>
                </div>
                {isOwner && member.memberId !== user?.id && (
                  <button
                    onClick={() => handleRemove(member.id, member.nickname || member.memberNickname)}
                    className="p-1.5 text-red-400 hover:bg-red-50 rounded-lg transition-colors"
                    title="내보내기"
                  >
                    <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M13 7a4 4 0 11-8 0 4 4 0 018 0zM9 14a6 6 0 00-6 6v1h12v-1a6 6 0 00-6-6zM21 12h-6" />
                    </svg>
                  </button>
                )}
              </li>
            ))}
          </ul>
        </div>
      </main>
    </div>
  );
}
