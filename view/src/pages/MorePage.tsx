import { Link, Navigate, useNavigate } from 'react-router-dom';
import { useAuthContext } from '@/contexts/AuthContext';
import { useBudgetBookContext } from '@/contexts/BudgetBookContext';
import Header from '@/components/common/Header';
import { MORE_ITEMS } from '@/components/common/navItems';

const rowClass = 'w-full flex items-center justify-between px-5 py-4 text-sm font-medium text-left hover:bg-slate-50 transition-colors';

export default function MorePage() {
  const { logout } = useAuthContext();
  const { currentBookId, setCurrentBookId } = useBudgetBookContext();
  const navigate = useNavigate();

  if (!currentBookId) return <Navigate to="/books" replace />;

  const handleSwitchBook = () => {
    setCurrentBookId(null);
    navigate('/books');
  };

  return (
    <div className="min-h-screen bg-slate-50 text-slate-900 pb-20 md:pb-0">
      <Header />

      <main className="max-w-2xl mx-auto px-4 sm:px-6 py-8 space-y-6">
        <h2 className="text-xl font-bold text-slate-800">더보기</h2>

        <div className="bg-white rounded-2xl shadow-sm border border-slate-100 divide-y divide-slate-100 overflow-hidden">
          {MORE_ITEMS.map((item) => (
            <Link key={item.path} to={item.path} className={`${rowClass} text-slate-700`}>
              <span>{item.label}</span>
              <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4 text-slate-300" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 5l7 7-7 7" />
              </svg>
            </Link>
          ))}
        </div>

        <div className="bg-white rounded-2xl shadow-sm border border-slate-100 divide-y divide-slate-100 overflow-hidden">
          <button onClick={handleSwitchBook} className={`${rowClass} text-slate-700`}>가계부 전환</button>
          <button onClick={logout} className={`${rowClass} text-red-500`}>로그아웃</button>
        </div>
      </main>
    </div>
  );
}
