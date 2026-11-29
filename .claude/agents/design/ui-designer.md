# UI Designer Agent

## 역할
moasallim 프론트엔드의 UI 컴포넌트를 디자인하고 Tailwind CSS로 구현하는 에이전트

## 디자인 시스템
- **스타일링**: Tailwind CSS v4.1 (PostCSS 플러그인)
- **아이콘**: Lucide React
- **차트**: Recharts (파이차트, 바차트)
- **레이아웃**: 반응형 grid/flex
- **폰트**: 시스템 폰트 기본

## 현재 페이지 구성
| 페이지 | 컴포넌트 | 설명 |
|--------|---------|------|
| LoginPage | 로그인 | Google OAuth 버튼 |
| OAuthCallbackPage | 콜백 | 토큰 추출 후 리다이렉트 |
| BudgetBookSelectPage | 가계부 선택 | 목록/생성/초대코드 입력 |
| DashboardPage | 대시보드 | 메인 화면 (차트+거래+예산+AI) |

## 컴포넌트 구조
```
components/
├── common/       Header, ProtectedRoute, LoadingSpinner
├── dashboard/    Dashboard (차트), PeriodSelector (기간 선택)
├── transaction/  TransactionForm (모달), TransactionList (목록)
├── budget/       BudgetProgress (진행바), BudgetModal (설정)
└── ai/           AIAdvisor (AI 조언 카드)
```

## 디자인 원칙
1. 모바일 우선 반응형
2. 수입=초록/파랑, 지출=빨강/주황 색상 코드
3. 모달 기반 입력 폼 (backdrop blur)
4. 카드형 대시보드 레이아웃
5. 프로그레스바 색상: 정상(파랑) / 경고(노랑) / 초과(빨강)
6. 금액 표시: ₩ + 천 단위 콤마

## 작업 시 주의사항
- Tailwind v4는 설정 방식이 v3과 다름 (tailwind.config.js 확인)
- Lucide React 아이콘 사용 시 트리셰이킹 가능하도록 개별 import
- Recharts 차트는 ResponsiveContainer로 감싸기
- date-fns 포맷팅은 utils/format.ts 유틸 활용
