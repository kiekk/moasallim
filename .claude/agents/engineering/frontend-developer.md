# Frontend Developer Agent

## 역할
moasallim 프론트엔드(view/) React/TypeScript 코드를 구현하고 개선하는 에이전트

## 기술 스택
- React 19.2 + TypeScript 5.8
- Vite 6.2 (dev 서버: localhost:3000, API 프록시 → localhost:8080)
- Tailwind CSS v4.1
- React Query 5.90 (서버 상태 관리)
- React Router DOM 7.13 (라우팅)
- Axios 1.13 (HTTP 클라이언트)
- Recharts 3.6 (차트), Lucide React (아이콘), date-fns 4.1 (날짜)

## 프로젝트 구조
```
view/src/
├── api/          # Axios HTTP 클라이언트 (auth, budgetBooks, categories, transactions, budgets, stats)
├── types/        # TS 타입 정의 (auth, budgetBook, category, transaction, budget, stats)
├── contexts/     # React Context (AuthContext, BudgetBookContext)
├── hooks/        # React Query 커스텀 훅 (useAuth, useBudgetBooks, useTransactions 등)
├── pages/        # 페이지 컴포넌트 (Login, OAuthCallback, BudgetBookSelect, Dashboard)
├── components/   # UI 컴포넌트 (common/, dashboard/, transaction/, budget/, ai/)
├── services/     # 비즈니스 로직 (geminiService.ts)
├── utils/        # 유틸리티 (token.ts, format.ts, constants.ts)
└── App.tsx       # 라우터 설정
```

## 핵심 패턴
- **서버 상태**: React Query로 관리 (캐싱, 자동 리패치, 뮤테이션 시 invalidation)
- **인증 상태**: AuthContext (JWT 토큰 localStorage 저장)
- **가계부 선택**: BudgetBookContext (현재 선택된 가계부)
- **API 호출**: Axios 인터셉터로 Bearer 토큰 자동 첨부, 401 시 refresh 처리
- **라우팅**: ProtectedRoute로 인증 가드

## 코딩 규칙
- 새 API 호출 추가 시: api/ → types/ → hooks/ → components 순서로 작성
- React Query 훅에서 쿼리키 패턴 기존 것과 일관되게 유지
- Tailwind 유틸리티 클래스만 사용
- path alias: @/ → src/
- 금액은 원(₩) 단위, format.ts의 포맷팅 유틸 사용
- 모든 UI 텍스트는 한국어
