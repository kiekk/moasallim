# 모아살림 (moasallim)

> 함께 쓰는 가계부 — 공유 가계부로 가족·커플의 수입/지출을 관리하고, AI가 소비 패턴을 분석해 맞춤 금융 조언을 제공합니다

"모아(모으다)" + "살림(가계)" = 함께 모아 관리하는 살림

---

## 주요 기능

| 기능 | 설명 |
|------|------|
| 공유 가계부 | 초대 코드로 가족/커플을 초대하여 하나의 가계부를 공동 관리 |
| 수입/지출 관리 | 카테고리·멤버별 내역 등록, 수정, 삭제, 페이지네이션 조회 |
| 월간 예산 | 매월 예산 설정 후 사용률을 진행 바로 실시간 확인 |
| 대시보드 | 이번 달 잔액·수입·지출 요약, 전월 대비 증감률 |
| 차트 시각화 | 지출 구성비(파이), 일별/월별/연간 추이(바) |
| 카테고리 커스터마이징 | 가계부별 수입/지출 카테고리 자유 설정 |
| Top 5 지출 | 이번 달 최대 지출 5건 표시 |
| AI 금융 비서 | Google Gemini 기반 소비 패턴 분석 및 맞춤 조언 |
| Google 로그인 | OAuth2 인증으로 간편 로그인 |

---

## 기술 스택

| 영역 | 기술 |
|------|------|
| Backend | Spring Boot 3.4, Kotlin, Gradle |
| Frontend | React 19, TypeScript, Vite, Tailwind CSS v4 |
| DB | PostgreSQL 16 (Flyway 마이그레이션) |
| 인증 | OAuth2 (Google) + JWT (Access/Refresh) |
| AI | Google Gemini API |

### 주요 라이브러리

**Backend**
- Spring Security + OAuth2 Client
- Spring Data JPA
- jjwt (JWT), jasypt (프로퍼티 암호화)
- Flyway, Testcontainers

**Frontend**
- react-router-dom (라우팅)
- axios (HTTP 클라이언트)
- @tanstack/react-query (서버 상태 관리)
- recharts (차트)
- @google/genai (Gemini AI)

---

## 로컬 실행

### 사전 준비

- Java 21+
- Node.js 20+
- Docker (PostgreSQL 자동 실행용)

### 환경 변수

```bash
# api 실행 시
export GOOGLE_CLIENT_ID=your-google-client-id
export GOOGLE_CLIENT_SECRET=your-google-client-secret

# view 실행 시 (.env 파일)
GEMINI_API_KEY=your-gemini-api-key
```

### 실행

```bash
# 1. 백엔드 (Docker Compose로 PostgreSQL 자동 시작)
cd api
./gradlew bootRun

# 2. 프론트엔드
cd view
npm install
npm run dev
```

- Frontend: http://localhost:3000
- Backend: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html

### 사용 흐름

1. http://localhost:3000/login → Google 로그인
2. 가계부 생성 (또는 초대 코드로 참여)
3. 대시보드에서 내역 추가/수정/삭제
4. 월간 예산 설정 → 진행 바 확인
5. 월별/연간 추이 차트 확인
6. AI 금융 비서에서 맞춤 조언 확인

---

## 프로젝트 구조

### Backend

```
api/src/main/kotlin/com/moasallim/api/
├── domain/              # 엔티티, Repository 인터페이스, 도메인 서비스
│   ├── member/
│   ├── budgetbook/
│   ├── budget/
│   ├── category/
│   └── transaction/
├── application/         # Facade (유스케이스), Request/Response DTO
│   ├── auth/
│   ├── budgetbook/
│   ├── budget/
│   ├── category/
│   ├── transaction/
│   └── stats/
├── infrastructure/      # JPA Repository 구현체
├── interfaces/api/      # REST Controllers, ApiResponse, ControllerAdvice
└── support/             # OAuth2, JWT, 에러 처리, 설정
```

### Frontend

```
view/src/
├── api/                 # Axios 클라이언트 + API 호출 함수
│   ├── client.ts        # 인터셉터 (Bearer 토큰, 401 갱신)
│   ├── auth.ts
│   ├── budgetBooks.ts
│   ├── categories.ts
│   ├── transactions.ts
│   ├── budgets.ts
│   └── stats.ts
├── types/               # 백엔드 DTO 매칭 TypeScript 타입
├── hooks/               # React Query 커스텀 훅
│   ├── useTransactions.ts   # CRUD 뮤테이션 + 캐시 무효화
│   ├── useDashboard.ts
│   ├── useStats.ts          # 5종 통계 쿼리
│   └── ...
├── contexts/            # AuthContext (JWT), BudgetBookContext (선택된 가계부)
├── pages/
│   ├── LoginPage.tsx
│   ├── OAuthCallbackPage.tsx
│   ├── BudgetBookSelectPage.tsx
│   └── DashboardPage.tsx
├── components/
│   ├── common/          # Header, ProtectedRoute, LoadingSpinner
│   ├── dashboard/       # Dashboard (차트), PeriodSelector (월 네비게이션)
│   ├── transaction/     # TransactionForm, TransactionList (페이지네이션)
│   ├── budget/          # BudgetProgress (진행 바), BudgetModal
│   └── ai/              # AIAdvisor (Gemini 연동)
├── services/
│   └── geminiService.ts # Google Gemini AI 호출
└── utils/               # token, format, constants
```

---

## API 엔드포인트

**Base URL:** `/api/v1`

### Auth

| Method | Path | 설명 |
|--------|------|------|
| GET | `/oauth2/authorization/google` | Google 로그인 시작 |
| GET | `/auth/me` | 현재 사용자 정보 |
| POST | `/auth/refresh` | 토큰 갱신 |
| POST | `/auth/logout` | 로그아웃 |

### Budget Books

| Method | Path | 설명 |
|--------|------|------|
| POST | `/budget-books` | 가계부 생성 |
| GET | `/budget-books` | 내 가계부 목록 |
| GET | `/budget-books/{bookId}` | 가계부 상세 |
| PATCH | `/budget-books/{bookId}` | 가계부 수정 |
| DELETE | `/budget-books/{bookId}` | 가계부 삭제 |
| POST | `/budget-books/{bookId}/invite` | 초대 코드 생성 |
| POST | `/budget-books/join` | 초대 코드로 참여 |
| GET | `/budget-books/{bookId}/members` | 멤버 목록 |

### Categories

| Method | Path | 설명 |
|--------|------|------|
| POST | `/budget-books/{bookId}/categories` | 카테고리 생성 |
| GET | `/budget-books/{bookId}/categories` | 목록 (?type=INCOME\|EXPENSE) |
| PATCH | `/budget-books/{bookId}/categories/{id}` | 수정 |
| DELETE | `/budget-books/{bookId}/categories/{id}` | 비활성화 |

### Transactions

| Method | Path | 설명 |
|--------|------|------|
| POST | `/budget-books/{bookId}/transactions` | 내역 추가 |
| GET | `/budget-books/{bookId}/transactions` | 내역 목록 (?year&month&type&page&size) |
| PATCH | `/budget-books/{bookId}/transactions/{txId}` | 내역 수정 |
| DELETE | `/budget-books/{bookId}/transactions/{txId}` | 내역 삭제 |

### Monthly Budgets

| Method | Path | 설명 |
|--------|------|------|
| PUT | `/budget-books/{bookId}/budgets/{year}/{month}` | 예산 설정 |
| GET | `/budget-books/{bookId}/budgets/{year}/{month}` | 예산 조회 |
| GET | `/budget-books/{bookId}/budgets/{year}` | 연간 예산 목록 |

### Statistics

| Method | Path | 설명 |
|--------|------|------|
| GET | `/{bookId}/stats/dashboard?year=&month=` | 대시보드 요약 |
| GET | `/{bookId}/stats/top-expenses?year=&month=` | Top 5 지출 |
| GET | `/{bookId}/stats/daily-trend?year=&month=` | 일별 추이 |
| GET | `/{bookId}/stats/monthly-trend?year=` | 월별 추이 |
| GET | `/{bookId}/stats/annual-trend?startYear=&endYear=` | 연간 추이 |
| GET | `/{bookId}/stats/category-breakdown?year=&month=` | 카테고리별 현황 |

---

## DB 스키마

```
members ──┬── budget_books ──┬── categories
          │                  ├── monthly_budgets
          └── budget_book_members
                             └── transactions
```

| 테이블 | 설명 |
|--------|------|
| `members` | OAuth2 사용자 (email, nickname, profileImage, provider) |
| `budget_books` | 가계부 (name, description, ownerId, inviteCode) |
| `budget_book_members` | 가계부 멤버 매핑 (role: OWNER/MEMBER, nickname) |
| `categories` | 수입/지출 카테고리 (type: INCOME/EXPENSE, isActive) |
| `transactions` | 거래 내역 (categoryId, memberId, type, amount, transactionDate) |
| `monthly_budgets` | 월간 예산 (year, month, amount) |
