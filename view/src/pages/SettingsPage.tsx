import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import Header from '@/components/common/Header';
import { useMemberSettings, useUpdateGeminiApiKey, useDeleteGeminiApiKey } from '@/hooks/useMemberSettings';
import { useTheme } from '@/contexts/ThemeContext';
import { useBudgetBookContext } from '@/contexts/BudgetBookContext';
import { useUnitPrices, useUpsertUnitPrice } from '@/hooks/useUnitPrices';
import { useNotificationSettings, useUpdateNotificationSettings } from '@/hooks/useNotification';
import { exportTransactionsCsv, exportMaintenanceFeesCsv } from '@/api/export';

const UNIT_PRICE_TYPES = [
  { type: 'FOOD_WASTE', label: '음식물 쓰레기', unit: 'kg' },
  { type: 'ELECTRICITY', label: '전기', unit: 'kWh' },
  { type: 'GAS', label: '가스', unit: 'm³' },
  { type: 'WATER', label: '수도', unit: 'm³' },
];

export default function SettingsPage() {
  const navigate = useNavigate();
  const { currentBookId } = useBudgetBookContext();
  const bookId = currentBookId;

  const { data: settings, isLoading } = useMemberSettings();
  const updateKey = useUpdateGeminiApiKey();
  const deleteKey = useDeleteGeminiApiKey();
  const [apiKey, setApiKey] = useState('');
  const [showInput, setShowInput] = useState(false);
  const { theme, setTheme } = useTheme();

  // Unit prices
  const { data: unitPrices = [] } = useUnitPrices(bookId);
  const upsertPrice = useUpsertUnitPrice(bookId);
  const [unitPriceInputs, setUnitPriceInputs] = useState<Record<string, string>>({});

  useEffect(() => {
    if (unitPrices.length > 0) {
      const map: Record<string, string> = {};
      unitPrices.forEach((up) => { map[up.type] = String(up.pricePerUnit); });
      setUnitPriceInputs(map);
    }
  }, [unitPrices]);

  const handleSaveUnitPrice = (type: string, unit: string) => {
    const val = Number(unitPriceInputs[type] ?? 0);
    if (isNaN(val) || val < 0) return;
    upsertPrice.mutate({ type, pricePerUnit: val, unit });
  };

  // Notification settings
  const { data: notifSettings } = useNotificationSettings(bookId);
  const updateNotif = useUpdateNotificationSettings(bookId);
  const [notifForm, setNotifForm] = useState({
    budgetExceededEnabled: false,
    budgetExceededThreshold: 80,
    maintenanceFeeReminderEnabled: false,
    foodWasteAlertEnabled: false,
    foodWasteAlertDay: 1,
  });

  useEffect(() => {
    if (notifSettings) {
      setNotifForm({
        budgetExceededEnabled: notifSettings.budgetExceededEnabled,
        budgetExceededThreshold: notifSettings.budgetExceededThreshold,
        maintenanceFeeReminderEnabled: notifSettings.maintenanceFeeReminderEnabled,
        foodWasteAlertEnabled: notifSettings.foodWasteAlertEnabled,
        foodWasteAlertDay: notifSettings.foodWasteAlertDay,
      });
    }
  }, [notifSettings]);

  const handleSaveNotif = () => {
    if (!bookId) return;
    updateNotif.mutate(notifForm);
  };

  // Export
  const now = new Date();
  const [exportYear, setExportYear] = useState(now.getFullYear());
  const [exportMonth, setExportMonth] = useState(now.getMonth() + 1);
  const [exporting, setExporting] = useState(false);

  const handleSave = () => {
    if (!apiKey.trim()) return;
    updateKey.mutate({ geminiApiKey: apiKey.trim() }, {
      onSuccess: () => { setApiKey(''); setShowInput(false); },
    });
  };

  const handleDelete = () => {
    if (window.confirm('Gemini API 키를 삭제하시겠습니까?')) {
      deleteKey.mutate();
    }
  };

  return (
    <div className="min-h-screen bg-slate-50 dark:bg-slate-950 text-slate-900 dark:text-white pb-20 md:pb-0">
      <Header />
      <main className="max-w-2xl mx-auto px-4 py-8">
        <button onClick={() => navigate(-1)} className="text-sm text-slate-500 hover:text-slate-700 mb-6 flex items-center gap-1">
          <svg xmlns="http://www.w3.org/2000/svg" className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor"><path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M15 19l-7-7 7-7" /></svg>
          뒤로가기
        </button>

        <h2 className="text-2xl font-bold mb-8">설정</h2>

        <div className="bg-white dark:bg-slate-800 rounded-3xl shadow-sm border border-slate-100 dark:border-slate-700 p-6">
          <h3 className="text-lg font-bold mb-2">Gemini API 키</h3>
          <p className="text-sm text-slate-500 mb-2">
            AI 금융 조언 기능에 사용됩니다. Gemini API 키가 필요합니다.
          </p>
          <p className="text-xs text-slate-400 mb-4">
            <a href="https://aistudio.google.com/apikey" target="_blank" rel="noopener noreferrer" className="text-blue-500 hover:underline">Google AI Studio</a>에서 무료로 발급받을 수 있습니다.
          </p>

          {isLoading ? (
            <div className="text-sm text-slate-400">로딩 중...</div>
          ) : settings?.hasGeminiApiKey ? (
            <div className="space-y-3">
              <div className="flex items-center justify-between bg-slate-50 rounded-xl px-4 py-3">
                <span className="text-sm font-mono text-slate-600">{settings.maskedGeminiApiKey}</span>
                <div className="flex gap-2">
                  <button onClick={() => setShowInput(true)} className="text-xs text-blue-600 hover:text-blue-700 font-medium">변경</button>
                  <button onClick={handleDelete} className="text-xs text-red-500 hover:text-red-600 font-medium">삭제</button>
                </div>
              </div>
            </div>
          ) : (
            <button onClick={() => setShowInput(true)} className="text-sm bg-blue-600 text-white px-4 py-2 rounded-xl hover:bg-blue-700 font-medium">
              API 키 등록
            </button>
          )}

          {showInput && (
            <div className="mt-4 space-y-3">
              <input
                type="password"
                value={apiKey}
                onChange={(e) => setApiKey(e.target.value)}
                placeholder="Gemini API 키를 입력하세요"
                className="w-full px-4 py-3 border border-slate-200 rounded-xl text-sm focus:outline-none focus:ring-2 focus:ring-blue-500"
              />
              <div className="flex gap-2">
                <button onClick={handleSave} disabled={updateKey.isPending} className="bg-blue-600 text-white px-4 py-2 rounded-xl text-sm font-medium hover:bg-blue-700 disabled:opacity-50">
                  {updateKey.isPending ? '저장 중...' : '저장'}
                </button>
                <button onClick={() => { setShowInput(false); setApiKey(''); }} className="text-slate-500 px-4 py-2 rounded-xl text-sm font-medium hover:bg-slate-100">
                  취소
                </button>
              </div>
            </div>
          )}
        </div>
        <div className="bg-white dark:bg-slate-800 rounded-3xl shadow-sm border border-slate-100 dark:border-slate-700 p-6 mt-6">
          <h3 className="text-lg font-bold mb-4 dark:text-white">테마</h3>
          <div className="flex gap-2">
            {(['light', 'dark', 'system'] as const).map((t) => (
              <button key={t} onClick={() => setTheme(t)}
                className={`flex-1 py-2.5 rounded-xl text-sm font-bold transition-all ${
                  theme === t ? 'bg-blue-600 text-white' : 'bg-slate-100 dark:bg-slate-700 text-slate-600 dark:text-slate-300'
                }`}>
                {t === 'light' ? '라이트' : t === 'dark' ? '다크' : '시스템'}
              </button>
            ))}
          </div>
        </div>

        {bookId && (
          <>
            {/* 단가 설정 */}
            <div className="bg-white dark:bg-slate-800 rounded-3xl shadow-sm border border-slate-100 dark:border-slate-700 p-6 mt-6">
              <h3 className="text-lg font-bold mb-4 dark:text-white">단가 설정</h3>
              <div className="space-y-3">
                {UNIT_PRICE_TYPES.map(({ type, label, unit }) => (
                  <div key={type} className="flex items-center gap-3">
                    <span className="text-sm w-32 text-slate-600 dark:text-slate-400 flex-shrink-0">{label}</span>
                    <input
                      type="number"
                      min={0}
                      value={unitPriceInputs[type] ?? ''}
                      onChange={(e) => setUnitPriceInputs((prev) => ({ ...prev, [type]: e.target.value }))}
                      placeholder="0"
                      className="flex-1 px-3 py-2 border border-slate-200 dark:border-slate-600 rounded-xl text-sm bg-white dark:bg-slate-700 dark:text-white"
                    />
                    <span className="text-xs text-slate-400 w-10 flex-shrink-0">원/{unit}</span>
                    <button
                      onClick={() => handleSaveUnitPrice(type, unit)}
                      disabled={upsertPrice.isPending}
                      className="text-xs bg-blue-600 text-white px-3 py-2 rounded-xl hover:bg-blue-700 disabled:opacity-50 flex-shrink-0"
                    >
                      저장
                    </button>
                  </div>
                ))}
              </div>
            </div>

            {/* 알림 설정 */}
            <div className="bg-white dark:bg-slate-800 rounded-3xl shadow-sm border border-slate-100 dark:border-slate-700 p-6 mt-6">
              <h3 className="text-lg font-bold mb-4 dark:text-white">알림 설정</h3>
              <div className="space-y-4">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-sm font-medium text-slate-700 dark:text-slate-300">예산 초과 알림</p>
                    <p className="text-xs text-slate-400">예산 사용률이 임계값을 초과하면 알림</p>
                  </div>
                  <button
                    onClick={() => setNotifForm((f) => ({ ...f, budgetExceededEnabled: !f.budgetExceededEnabled }))}
                    className={`relative inline-flex h-6 w-11 items-center rounded-full transition-colors ${
                      notifForm.budgetExceededEnabled ? 'bg-blue-600' : 'bg-slate-200 dark:bg-slate-600'
                    }`}
                  >
                    <span
                      className={`inline-block h-4 w-4 transform rounded-full bg-white shadow transition-transform ${
                        notifForm.budgetExceededEnabled ? 'translate-x-6' : 'translate-x-1'
                      }`}
                    />
                  </button>
                </div>
                {notifForm.budgetExceededEnabled && (
                  <div className="flex items-center gap-2 ml-0 pl-0">
                    <span className="text-xs text-slate-400">임계값</span>
                    <input
                      type="number"
                      min={1}
                      max={100}
                      value={notifForm.budgetExceededThreshold}
                      onChange={(e) => setNotifForm((f) => ({ ...f, budgetExceededThreshold: Number(e.target.value) }))}
                      className="w-20 px-3 py-1.5 border border-slate-200 dark:border-slate-600 rounded-xl text-sm bg-white dark:bg-slate-700 dark:text-white"
                    />
                    <span className="text-xs text-slate-400">%</span>
                  </div>
                )}

                <button
                  onClick={handleSaveNotif}
                  disabled={updateNotif.isPending}
                  className="w-full bg-blue-600 text-white py-2.5 rounded-xl text-sm font-bold hover:bg-blue-700 disabled:opacity-50"
                >
                  {updateNotif.isPending ? '저장 중...' : '알림 설정 저장'}
                </button>
              </div>
            </div>

            {/* 데이터 내보내기 */}
            <div className="bg-white dark:bg-slate-800 rounded-3xl shadow-sm border border-slate-100 dark:border-slate-700 p-6 mt-6">
              <h3 className="text-lg font-bold mb-4 dark:text-white">데이터 내보내기</h3>
              <div className="flex gap-2 mb-4">
                <select
                  value={exportYear}
                  onChange={(e) => setExportYear(Number(e.target.value))}
                  className="px-3 py-2 border border-slate-200 dark:border-slate-600 rounded-xl text-sm bg-white dark:bg-slate-700 dark:text-white"
                >
                  {Array.from({ length: 5 }, (_, i) => now.getFullYear() - 2 + i).map((y) => (
                    <option key={y} value={y}>{y}년</option>
                  ))}
                </select>
                <select
                  value={exportMonth}
                  onChange={(e) => setExportMonth(Number(e.target.value))}
                  className="px-3 py-2 border border-slate-200 dark:border-slate-600 rounded-xl text-sm bg-white dark:bg-slate-700 dark:text-white"
                >
                  <option value={0}>전체</option>
                  {Array.from({ length: 12 }, (_, i) => i + 1).map((m) => (
                    <option key={m} value={m}>{m}월</option>
                  ))}
                </select>
              </div>
              <div className="flex gap-3">
                <button
                  onClick={async () => {
                    setExporting(true);
                    try {
                      await exportTransactionsCsv(bookId, exportYear, exportMonth > 0 ? exportMonth : undefined);
                    } finally {
                      setExporting(false);
                    }
                  }}
                  disabled={exporting}
                  className="flex-1 bg-emerald-600 text-white py-2.5 rounded-xl text-sm font-bold hover:bg-emerald-700 disabled:opacity-50"
                >
                  거래 내역 내보내기 (CSV)
                </button>
                <button
                  onClick={async () => {
                    setExporting(true);
                    try {
                      await exportMaintenanceFeesCsv(bookId, exportYear);
                    } finally {
                      setExporting(false);
                    }
                  }}
                  disabled={exporting}
                  className="flex-1 bg-slate-600 text-white py-2.5 rounded-xl text-sm font-bold hover:bg-slate-700 disabled:opacity-50"
                >
                  관리비 내역 내보내기 (CSV)
                </button>
              </div>
            </div>
          </>
        )}
      </main>
    </div>
  );
}
