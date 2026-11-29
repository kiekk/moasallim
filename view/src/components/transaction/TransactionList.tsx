import { useState } from 'react';
import type { TransactionResponse, TransactionPageResponse } from '@/types/transaction';

interface TransactionListProps {
  pageData: TransactionPageResponse | undefined;
  onDelete: (id: number) => void;
  onEdit: (transaction: TransactionResponse) => void;
  page: number;
  onPageChange: (page: number) => void;
}

export default function TransactionList({ pageData, onDelete, onEdit, page, onPageChange }: TransactionListProps) {
  const [viewMode, setViewMode] = useState<'all' | 'category' | 'user'>('all');

  const transactions = pageData?.content ?? [];

  const groupedByField = (() => {
    const groups: Record<string, TransactionResponse[]> = {};
    transactions.forEach((t) => {
      const key = viewMode === 'category' ? (t.categoryName ?? '기타') : (t.memberNickname ?? '나');
      if (!groups[key]) groups[key] = [];
      groups[key].push(t);
    });
    return Object.entries(groups).sort((a, b) => b[1].length - a[1].length);
  })();

  return (
    <div className="bg-white rounded-3xl shadow-sm border border-slate-100 overflow-hidden">
      <div className="p-4 md:p-6 border-b border-slate-100 flex flex-col sm:flex-row justify-between items-start sm:items-center gap-3">
        <div>
          <h3 className="text-lg font-bold text-slate-800">내역</h3>
        </div>

        <div className="flex bg-slate-100 p-1 rounded-xl w-full sm:w-auto overflow-x-auto">
          <button
            onClick={() => setViewMode('all')}
            className={`flex-1 sm:flex-none px-4 py-1.5 rounded-lg text-xs font-bold transition-all whitespace-nowrap ${viewMode === 'all' ? 'bg-white text-blue-600 shadow-sm' : 'text-slate-500'}`}
          >
            전체 보기
          </button>
          <button
            onClick={() => setViewMode('category')}
            className={`flex-1 sm:flex-none px-4 py-1.5 rounded-lg text-xs font-bold transition-all whitespace-nowrap ${viewMode === 'category' ? 'bg-white text-blue-600 shadow-sm' : 'text-slate-500'}`}
          >
            카테고리별
          </button>
          <button
            onClick={() => setViewMode('user')}
            className={`flex-1 sm:flex-none px-4 py-1.5 rounded-lg text-xs font-bold transition-all whitespace-nowrap ${viewMode === 'user' ? 'bg-white text-blue-600 shadow-sm' : 'text-slate-500'}`}
          >
            사용자별
          </button>
        </div>
      </div>

      <div className="overflow-x-auto">
        {viewMode === 'all' ? (
          <>
          <ul className="md:hidden divide-y divide-slate-100">
            {transactions.length > 0 ? (
              transactions.map((t) => (
                <li key={t.id} className="flex items-center gap-2 pl-4 pr-2 py-3">
                  <button onClick={() => onEdit(t)} className="min-w-0 flex-1 flex items-center justify-between gap-3 text-left">
                    <span className="min-w-0">
                      <span className="block font-bold text-slate-700 truncate">{t.description || t.categoryName}</span>
                      <span className="block text-xs text-slate-400 truncate">
                        {t.transactionDate.slice(5).replace('-', '/')} · {t.categoryName} · {t.memberNickname ?? '나'}
                      </span>
                    </span>
                    <span className={`shrink-0 font-black tabular-nums ${t.type === 'INCOME' ? 'text-emerald-500' : 'text-red-500'}`}>
                      {t.type === 'INCOME' ? '+' : '-'}₩{t.amount.toLocaleString()}
                    </span>
                  </button>
                  <button onClick={() => onDelete(t.id)} aria-label="삭제" className="shrink-0 p-2 text-slate-300 hover:text-red-500">
                    <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                      <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                    </svg>
                  </button>
                </li>
              ))
            ) : (
              <li className="px-6 py-12 text-center text-slate-400 font-bold">내역이 없습니다.</li>
            )}
          </ul>
          <table className="hidden md:table w-full text-left whitespace-nowrap">
            <thead>
              <tr className="bg-slate-50/50">
                <th className="px-6 py-4 text-[10px] font-bold text-slate-400 uppercase tracking-widest">사용자</th>
                <th className="px-6 py-4 text-[10px] font-bold text-slate-400 uppercase tracking-widest">내용</th>
                <th className="px-6 py-4 text-[10px] font-bold text-slate-400 uppercase tracking-widest">카테고리</th>
                <th className="px-6 py-4 text-[10px] font-bold text-slate-400 uppercase tracking-widest">결제수단</th>
                <th className="px-6 py-4 text-[10px] font-bold text-slate-400 uppercase tracking-widest">금액</th>
                <th className="px-6 py-4 text-[10px] font-bold text-slate-400 uppercase tracking-widest">날짜</th>
                <th className="px-6 py-4"></th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {transactions.length > 0 ? (
                transactions.map((t) => (
                  <tr key={t.id} className="group hover:bg-slate-50/80 transition-colors">
                    <td className="px-6 py-4">
                      <span className="text-[10px] font-bold text-blue-500 bg-blue-50 px-2 py-1 rounded-md">
                        {t.memberNickname ?? '나'}
                      </span>
                    </td>
                    <td className="px-6 py-4">
                      <div className="font-bold text-slate-700">{t.description}</div>
                    </td>
                    <td className="px-6 py-4">
                      <span className="text-[10px] font-bold text-slate-500 bg-slate-100 px-2 py-1 rounded-lg uppercase">
                        {t.categoryName}
                      </span>
                    </td>
                    <td className="px-6 py-4">
                      {t.paymentType ? (
                        <div className="flex flex-col gap-1">
                          <span className={`text-[10px] font-bold px-2 py-0.5 rounded-md w-fit ${
                            t.paymentType === 'CARD' ? 'bg-blue-50 text-blue-500' :
                            t.paymentType === 'CASH' ? 'bg-emerald-50 text-emerald-500' :
                            'bg-purple-50 text-purple-500'
                          }`}>
                            {t.paymentType === 'CARD' ? '카드' : t.paymentType === 'CASH' ? '현금' : '계좌'}
                          </span>
                          {t.paymentDetail && (
                            <span className="text-[10px] text-slate-400 font-medium">{t.paymentDetail}</span>
                          )}
                        </div>
                      ) : (
                        <span className="text-[10px] text-slate-300">-</span>
                      )}
                    </td>
                    <td className="px-6 py-4 font-black tabular-nums">
                      <span className={t.type === 'INCOME' ? 'text-emerald-500' : 'text-red-500'}>
                        {t.type === 'INCOME' ? '+' : '-'}₩{t.amount.toLocaleString()}
                      </span>
                    </td>
                    <td className="px-6 py-4 text-xs font-semibold text-slate-400 italic">
                      {t.transactionDate}
                    </td>
                    <td className="px-6 py-4 text-right">
                      <div className="flex items-center justify-end space-x-2 opacity-0 group-hover:opacity-100 transition-opacity">
                        <button
                          onClick={() => onEdit(t)}
                          className="p-2 text-slate-300 hover:text-blue-500 transition-colors transform hover:scale-110"
                        >
                          <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15.232 5.232l3.536 3.536m-2.036-5.036a2.5 2.5 0 113.536 3.536L6.5 21.036H3v-3.572L16.732 3.732z" />
                          </svg>
                        </button>
                        <button
                          onClick={() => onDelete(t.id)}
                          className="p-2 text-slate-300 hover:text-red-500 transition-colors transform hover:scale-110"
                        >
                          <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                          </svg>
                        </button>
                      </div>
                    </td>
                  </tr>
                ))
              ) : (
                <tr>
                  <td colSpan={7} className="px-6 py-20 text-center text-slate-400 font-bold italic">
                    내역이 없습니다.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
          </>
        ) : (
          <div className="p-6 space-y-8">
            {groupedByField.map(([groupName, items]) => {
              const income = items.filter((i) => i.type === 'INCOME').reduce((sum, item) => sum + item.amount, 0);
              const expense = items.filter((i) => i.type === 'EXPENSE').reduce((sum, item) => sum + item.amount, 0);
              const diff = income - expense;

              return (
                <div key={groupName} className="space-y-3">
                  <div className="flex justify-between items-center bg-slate-50 p-4 rounded-2xl border border-slate-100">
                    <div className="flex items-center space-x-3">
                      <div className={`w-10 h-10 rounded-xl shadow-sm flex items-center justify-center font-bold ${viewMode === 'user' ? 'bg-blue-600 text-white' : 'bg-white text-blue-600'}`}>
                        {viewMode === 'user' ? groupName[0] : items.length}
                      </div>
                      <div>
                        <h4 className="font-black text-slate-800 uppercase tracking-tight">{groupName}</h4>
                        <p className="text-[10px] text-slate-400 font-bold">{items.length}개의 내역</p>
                      </div>
                    </div>
                    <div className="text-right">
                      <div className="flex flex-col">
                        <p className="text-[10px] font-bold text-slate-400 uppercase tracking-widest">정산 금액</p>
                        <p className={`font-black text-lg ${diff >= 0 ? 'text-emerald-600' : 'text-red-500'}`}>
                          {diff >= 0 ? '+' : ''}₩{diff.toLocaleString()}
                        </p>
                      </div>
                    </div>
                  </div>
                  <div className="ml-4 space-y-2 border-l-2 border-slate-100 pl-4">
                    {items.map((t) => (
                      <div key={t.id} className="flex justify-between items-center group py-1">
                        <div className="flex items-center space-x-3">
                          <span className={`text-[10px] font-bold px-2 py-0.5 rounded-md ${viewMode === 'user' ? 'bg-slate-100 text-slate-500' : 'bg-blue-50 text-blue-500'}`}>
                            {viewMode === 'user' ? t.categoryName : t.memberNickname}
                          </span>
                          <div>
                            <p className="text-sm font-bold text-slate-600">{t.description}</p>
                            <p className="text-[9px] text-slate-300">{t.transactionDate}</p>
                          </div>
                        </div>
                        <div className="flex items-center space-x-4">
                          <span className={`text-sm font-black ${t.type === 'INCOME' ? 'text-emerald-500' : 'text-red-500'}`}>
                            {t.type === 'INCOME' ? '+' : '-'}₩{t.amount.toLocaleString()}
                          </span>
                        </div>
                      </div>
                    ))}
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </div>

      {pageData && pageData.totalPages > 1 && (
        <div className="p-4 border-t border-slate-100 flex items-center justify-center gap-2">
          <button
            disabled={page === 0}
            onClick={() => onPageChange(page - 1)}
            className="px-4 py-2 rounded-xl text-sm font-bold bg-slate-100 text-slate-600 hover:bg-slate-200 disabled:opacity-40 disabled:cursor-not-allowed transition-colors"
          >
            이전
          </button>
          <span className="text-sm font-medium text-slate-500">
            {page + 1} / {pageData.totalPages}
          </span>
          <button
            disabled={page >= pageData.totalPages - 1}
            onClick={() => onPageChange(page + 1)}
            className="px-4 py-2 rounded-xl text-sm font-bold bg-slate-100 text-slate-600 hover:bg-slate-200 disabled:opacity-40 disabled:cursor-not-allowed transition-colors"
          >
            다음
          </button>
        </div>
      )}
    </div>
  );
}
