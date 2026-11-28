import { useState } from 'react';
import { Navigate } from 'react-router-dom';
import axios from 'axios';
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer } from 'recharts';
import { useBudgetBookContext } from '@/contexts/BudgetBookContext';
import Header from '@/components/common/Header';
import { useMembers } from '@/hooks/useMembers';
import {
  useAssetSummary,
  useAssetTrend,
  useCreateAsset,
  useUpdateAsset,
  useDeleteAsset,
  useSetAssetBalance,
} from '@/hooks/useAssets';
import { formatCurrency } from '@/utils/format';
import { ASSET_TYPE_LABELS } from '@/types/asset';
import type { AssetType, AssetAccountRequest, AssetSummaryAccount } from '@/types/asset';

const TYPE_ORDER = Object.keys(ASSET_TYPE_LABELS) as AssetType[];

const inputClass = 'w-full px-3 py-2 border border-slate-200 rounded-xl text-sm bg-white';

function staleLabel(account: AssetSummaryAccount, year: number, month: number) {
  if (account.balanceYear == null || account.balanceMonth == null) return '미입력';
  if (account.balanceYear === year && account.balanceMonth === month) return null;
  return account.balanceYear === year
    ? `${account.balanceMonth}월값`
    : `${account.balanceYear}년 ${account.balanceMonth}월값`;
}

export default function AssetsPage() {
  const { currentBookId } = useBudgetBookContext();
  const bookId = currentBookId;

  const now = new Date();
  const [year, setYear] = useState(now.getFullYear());
  const [month, setMonth] = useState(now.getMonth() + 1);

  const { data: summary, isLoading, isError } = useAssetSummary(bookId, year, month);
  const { data: trend = [] } = useAssetTrend(bookId, year, month);
  const { data: members = [] } = useMembers(bookId);

  const create = useCreateAsset(bookId);
  const update = useUpdateAsset(bookId);
  const remove = useDeleteAsset(bookId);
  const setBalance = useSetAssetBalance(bookId);

  const [balanceEditId, setBalanceEditId] = useState<number | null>(null);
  const [balanceInput, setBalanceInput] = useState('');

  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingId, setEditingId] = useState<number | null>(null);
  const [form, setForm] = useState<AssetAccountRequest>({ name: '', type: 'DEPOSIT', ownerMemberId: null });

  if (!bookId) return <Navigate to="/books" replace />;

  const moveMonth = (delta: number) => {
    const d = new Date(year, month - 1 + delta, 1);
    setYear(d.getFullYear());
    setMonth(d.getMonth() + 1);
    setBalanceEditId(null);
    setBalance.reset();
  };

  const cancelBalanceEdit = () => {
    setBalanceEditId(null);
    setBalance.reset();
  };

  const closeModal = () => {
    setIsModalOpen(false);
    create.reset();
    update.reset();
    remove.reset();
  };

  const startBalanceEdit = (a: AssetSummaryAccount) => {
    setBalance.reset();
    setBalanceEditId(a.id);
    setBalanceInput(a.balanceYear != null ? String(a.balance) : '');
  };

  const saveBalance = (assetId: number) => {
    if (setBalance.isPending) return;
    if (balanceInput.trim() === '' || Number.isNaN(Number(balanceInput))) return;
    setBalance.reset();
    setBalance.mutate(
      { assetId, year, month, amount: Math.round(Number(balanceInput)) },
      { onSuccess: () => setBalanceEditId(null) },
    );
  };

  const openCreate = () => {
    closeModal();
    setEditingId(null);
    setForm({ name: '', type: 'DEPOSIT', ownerMemberId: null });
    setIsModalOpen(true);
  };

  const openEdit = (a: AssetSummaryAccount) => {
    closeModal();
    setEditingId(a.id);
    setForm({ name: a.name, type: a.type, ownerMemberId: a.ownerMemberId });
    setIsModalOpen(true);
  };

  const handleSubmit = () => {
    if (!form.name.trim()) return;
    const req = { ...form, name: form.name.trim() };
    create.reset();
    update.reset();
    remove.reset();
    if (editingId != null) {
      update.mutate({ assetId: editingId, req }, { onSuccess: closeModal });
    } else {
      create.mutate(req, { onSuccess: closeModal });
    }
  };

  const handleDelete = () => {
    if (editingId == null) return;
    if (window.confirm('이 계좌를 삭제할까요? 목록과 순자산 계산에서 빠집니다.')) {
      remove.reset();
      remove.mutate(editingId, { onSuccess: closeModal });
    }
  };

  const accounts = summary?.accounts ?? [];
  const trendData = trend.map((t) => ({ label: `${t.month}월`, netWorth: t.netWorth }));
  const change = summary?.change ?? null;
  const saving = create.isPending || update.isPending;

  return (
    <div className="min-h-screen bg-slate-50 text-slate-900 pb-20 md:pb-0">
      <Header />
      <main className="max-w-3xl mx-auto px-4 py-8">
        <div className="flex items-center justify-between mb-6">
          <h2 className="text-2xl font-bold">자산</h2>
          <button
            onClick={openCreate}
            className="bg-blue-600 text-white px-4 py-2 rounded-xl text-sm font-medium hover:bg-blue-700"
          >
            + 계좌 추가
          </button>
        </div>

        <div className="flex items-center justify-center gap-4 mb-6">
          <button
            onClick={() => moveMonth(-1)}
            aria-label="이전 달"
            className="px-3 py-1.5 rounded-xl bg-white border border-slate-200 text-sm hover:bg-slate-100"
          >
            ◀
          </button>
          <span className="text-lg font-bold">{year}년 {month}월</span>
          <button
            onClick={() => moveMonth(1)}
            aria-label="다음 달"
            className="px-3 py-1.5 rounded-xl bg-white border border-slate-200 text-sm hover:bg-slate-100"
          >
            ▶
          </button>
        </div>

        {isError ? (
          <div className="text-center text-red-500 py-16">자산 정보를 불러오지 못했습니다. 잠시 후 다시 시도해 주세요.</div>
        ) : isLoading || !summary ? (
          <div className="text-center text-slate-400 py-16">로딩 중...</div>
        ) : accounts.length === 0 ? (
          <div className="text-center py-16">
            <p className="text-slate-400 mb-4">계좌를 추가해 자산 관리를 시작하세요</p>
            <button
              onClick={openCreate}
              className="bg-blue-600 text-white px-4 py-2 rounded-xl text-sm font-medium hover:bg-blue-700"
            >
              + 계좌 추가
            </button>
          </div>
        ) : (
          <div className="space-y-6">
            <div className="bg-white rounded-2xl border border-slate-100 p-5">
              <p className="text-xs font-medium text-slate-500 mb-1">순자산</p>
              <div className="flex items-baseline gap-3">
                <span className="text-3xl font-bold">{formatCurrency(summary.netWorth)}</span>
                {change != null && change !== 0 && (
                  <span className={`text-sm font-bold ${change > 0 ? 'text-emerald-600' : 'text-red-500'}`}>
                    {change > 0 ? '▲' : '▼'} {formatCurrency(Math.abs(change))}
                  </span>
                )}
              </div>
              <div className="grid grid-cols-2 gap-3 mt-4 text-sm">
                <div>
                  <p className="text-xs text-slate-500">자산</p>
                  <p className="font-semibold">{formatCurrency(summary.totalAssets)}</p>
                </div>
                <div>
                  <p className="text-xs text-slate-500">부채</p>
                  <p className="font-semibold">{formatCurrency(summary.totalLiabilities)}</p>
                </div>
              </div>
            </div>

            <div className="bg-white rounded-2xl border border-slate-100 p-5">
              <p className="text-xs font-medium text-slate-500 mb-3">최근 12개월 순자산</p>
              <div className="h-56">
                <ResponsiveContainer width="100%" height="100%">
                  <BarChart data={trendData}>
                    <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#f1f5f9" />
                    <XAxis dataKey="label" axisLine={false} tickLine={false} tick={{ fontSize: 10, fill: '#94a3b8' }} />
                    <YAxis
                      axisLine={false}
                      tickLine={false}
                      tick={{ fontSize: 10, fill: '#94a3b8' }}
                      tickFormatter={(val) => `${(val / 10000).toLocaleString()}만`}
                    />
                    <Tooltip
                      cursor={{ fill: '#f8fafc' }}
                      contentStyle={{ borderRadius: '16px', border: 'none', boxShadow: '0 10px 15px -3px rgb(0 0 0 / 0.1)' }}
                      formatter={(value: number) => formatCurrency(value)}
                    />
                    <Bar dataKey="netWorth" fill="#3b82f6" radius={[4, 4, 0, 0]} name="순자산" />
                  </BarChart>
                </ResponsiveContainer>
              </div>
            </div>

            {TYPE_ORDER.map((type) => {
              const group = accounts.filter((a) => a.type === type);
              if (group.length === 0) return null;
              return (
                <div key={type}>
                  <h3 className="text-sm font-bold text-slate-600 mb-2">{ASSET_TYPE_LABELS[type]}</h3>
                  <div className="bg-white rounded-2xl border border-slate-100 divide-y divide-slate-100">
                    {group.map((a) => {
                      const stale = staleLabel(a, year, month);
                      const editingBalance = balanceEditId === a.id;
                      return (
                        <div key={a.id} className="p-4">
                        <div className="flex items-center justify-between gap-3">
                          <div className="min-w-0">
                            <p className="font-semibold truncate">{a.name}</p>
                            <p className="text-xs text-slate-400">{a.ownerNickname ?? '공동'}</p>
                          </div>
                          {editingBalance ? (
                            <div className="flex items-center gap-2">
                              <input
                                type="number"
                                autoFocus
                                value={balanceInput}
                                onChange={(e) => setBalanceInput(e.target.value)}
                                onKeyDown={(e) => {
                                  if (e.key === 'Enter') saveBalance(a.id);
                                  if (e.key === 'Escape') cancelBalanceEdit();
                                }}
                                className="w-32 px-3 py-1.5 border border-slate-200 rounded-xl text-sm bg-white text-right"
                                placeholder="0"
                              />
                              <button
                                onClick={() => saveBalance(a.id)}
                                disabled={setBalance.isPending}
                                className="text-xs text-blue-600 hover:text-blue-700 font-medium disabled:opacity-50"
                              >
                                저장
                              </button>
                              <button
                                onClick={cancelBalanceEdit}
                                className="text-xs text-slate-500 hover:text-slate-700 font-medium"
                              >
                                취소
                              </button>
                            </div>
                          ) : (
                            <div className="flex items-center gap-3">
                              <div className="text-right">
                                <p className="font-semibold">{formatCurrency(a.balance)}</p>
                                {stale && <p className="text-xs text-slate-400">{stale}</p>}
                              </div>
                              <button
                                onClick={() => startBalanceEdit(a)}
                                className="text-xs text-blue-600 hover:text-blue-700 font-medium"
                              >
                                수정
                              </button>
                              <button
                                onClick={() => openEdit(a)}
                                className="text-xs text-slate-500 hover:text-slate-700 font-medium"
                              >
                                편집
                              </button>
                            </div>
                          )}
                        </div>
                        {editingBalance && setBalance.isError && (
                          <p className="text-sm text-red-500 text-right mt-2">
                            {axios.isAxiosError(setBalance.error) && setBalance.error.response?.status === 400
                              ? '잔액을 저장하지 못했습니다. 금액을 확인해 주세요. (음수는 입력할 수 없습니다)'
                              : '잔액을 저장하지 못했습니다. 잠시 후 다시 시도해 주세요.'}
                          </p>
                        )}
                        </div>
                      );
                    })}
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </main>

      {isModalOpen && (
        <div className="fixed inset-0 bg-black/50 z-50 flex items-center justify-center p-4">
          <div className="bg-white rounded-3xl shadow-2xl w-full max-w-md p-6">
            <h3 className="text-lg font-bold mb-5">{editingId != null ? '계좌 수정' : '계좌 추가'}</h3>

            <div className="space-y-4">
              <label className="block">
                <span className="text-xs font-medium text-slate-500 mb-1 block">이름</span>
                <input
                  type="text"
                  value={form.name}
                  maxLength={50}
                  onChange={(e) => setForm((f) => ({ ...f, name: e.target.value }))}
                  className={inputClass}
                  placeholder="예: 신한 주거래 통장"
                />
              </label>

              <label className="block">
                <span className="text-xs font-medium text-slate-500 mb-1 block">종류</span>
                <select
                  value={form.type}
                  onChange={(e) => setForm((f) => ({ ...f, type: e.target.value as AssetType }))}
                  className={inputClass}
                >
                  {TYPE_ORDER.map((t) => (
                    <option key={t} value={t}>{ASSET_TYPE_LABELS[t]}</option>
                  ))}
                </select>
              </label>

              <label className="block">
                <span className="text-xs font-medium text-slate-500 mb-1 block">명의</span>
                <select
                  value={form.ownerMemberId ?? ''}
                  onChange={(e) =>
                    setForm((f) => ({ ...f, ownerMemberId: e.target.value ? Number(e.target.value) : null }))
                  }
                  className={inputClass}
                >
                  <option value="">공동</option>
                  {members.map((m) => (
                    <option key={m.id} value={m.id}>{m.nickname || m.memberNickname}</option>
                  ))}
                </select>
              </label>
            </div>

            {(create.isError || update.isError || remove.isError) && (
              <p className="text-sm text-red-500 mt-4">
                {remove.isError ? '계좌를 삭제하지 못했습니다.' : '계좌를 저장하지 못했습니다.'} 잠시 후 다시 시도해 주세요.
              </p>
            )}

            <div className="flex gap-2 mt-6">
              <button
                onClick={handleSubmit}
                disabled={saving || !form.name.trim()}
                className="flex-1 bg-blue-600 text-white py-2.5 rounded-xl text-sm font-bold hover:bg-blue-700 disabled:opacity-50"
              >
                {saving ? '저장 중...' : '저장'}
              </button>
              {editingId != null && (
                <button
                  onClick={handleDelete}
                  disabled={remove.isPending}
                  className="flex-1 bg-red-50 text-red-600 py-2.5 rounded-xl text-sm font-bold hover:bg-red-100 disabled:opacity-50"
                >
                  삭제
                </button>
              )}
              <button
                onClick={closeModal}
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
