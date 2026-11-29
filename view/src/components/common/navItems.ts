export const MAIN_TABS = [
  { path: '/', label: '홈', icon: 'M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6' },
  { path: '/assets', label: '자산', icon: 'M3 10h18M7 15h1m4 0h1m-7 4h12a3 3 0 003-3V8a3 3 0 00-3-3H6a3 3 0 00-3 3v8a3 3 0 003 3z' },
  { path: '/analysis', label: '분석', icon: 'M9 19v-6a2 2 0 00-2-2H5a2 2 0 00-2 2v6a2 2 0 002 2h2a2 2 0 002-2zm0 0V9a2 2 0 012-2h2a2 2 0 012 2v10m-6 0a2 2 0 002 2h2a2 2 0 002-2m0 0V5a2 2 0 012-2h2a2 2 0 012 2v14a2 2 0 01-2 2h-2a2 2 0 01-2-2z' },
  { path: '/budgets', label: '예산', icon: 'M9 7h6m0 10v-3m-3 3h.01M9 17h.01M9 14h.01M12 14h.01M15 11h.01M12 11h.01M9 11h.01M7 21h10a2 2 0 002-2V5a2 2 0 00-2-2H7a2 2 0 00-2 2v14a2 2 0 002 2z' },
  { path: '/more', label: '더보기', icon: 'M4 6h16M4 12h16M4 18h16' },
];

export const MORE_ITEMS = [
  { path: '/recurring', label: '정기지출' },
  { path: '/goals', label: '목표' },
  { path: '/maintenance', label: '관리비' },
  { path: '/food-waste', label: '음식물 쓰레기' },
  { path: '/annual', label: '연간분석' },
  { path: '/categories', label: '카테고리' },
  { path: '/members', label: '멤버' },
  { path: '/settings', label: '설정' },
];

export function isTabActive(tabPath: string, pathname: string): boolean {
  if (tabPath === '/more') {
    return pathname === '/more' || MORE_ITEMS.some((item) => item.path === pathname);
  }
  return pathname === tabPath;
}
