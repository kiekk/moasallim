# 모아살림 (moasallim)

> 가족/커플이 함께 사용하는 **공유 가계부** 웹 애플리케이션

"모아(모으다)" + "살림(가계)" = 함께 모아 관리하는 살림

---

## 프로젝트 개요

모아살림은 가족이나 커플이 **하나의 가계부를 공유**하며 수입/지출을 함께 관리할 수 있는 웹 애플리케이션입니다.

### 핵심 콘셉트
- **공유 가계부**: 하나의 가계부에 여러 멤버를 초대하여 함께 관리
- **월간 예산 관리**: 매월 예산을 설정하고 사용률을 실시간 확인
- **통계 & 시각화**: 다양한 차트와 테이블로 소비 패턴 분석
- **카테고리 커스터마이징**: 가계부별 수입/지출 카테고리 자유 설정

---

## 기능 목록

| # | 기능 | 설명 |
|---|------|------|
| 1 | 월간 예산 설정 | 매월 예산 금액을 설정 |
| 2 | 월간 예산 대비 사용량 퍼센트 확인 | 설정한 예산 대비 지출 비율을 시각적으로 표시 |
| 3 | 월별 예산 개별 설정 | 월마다 다른 예산 금액 설정 가능 |
| 4 | 월간 최대 지출 Top 5 | 이번 달 가장 큰 지출 5건 표시 |
| 5 | 최근 내역 카테고리별/사용자별 조회 | 필터를 통한 최근 거래 내역 조회 |
| 6 | 이번달 수입/지출/잔액 확인 | 월간 재정 요약 정보 |
| 7 | 지난달 대비 잔액 증감률 | 전월 대비 잔액 변동률 표시 |
| 8 | 이번달 총 수입/총 지출 | 월간 총 수입과 총 지출 합계 |
| 9 | 월별 수입/지출 Line 그래프 | 연간 월별 추이를 라인 차트로 시각화 |
| 10 | 연간 수입/지출 Line 그래프 | 다년간 연간 추이를 라인 차트로 시각화 |
| 11 | 수입/지출 카테고리 설정 | 가계부별 카테고리 추가/수정/비활성화 |
| 12 | 수입/지출 내역 추가 | 금액, 사용자, 날짜, 카테고리, 내용을 입력하여 내역 등록 |
| 13 | 월별/연간 카테고리별 현황 Table | 카테고리별 수입/지출 현황을 테이블로 표시 |
| 14 | 사용자 초대/삭제 관리 | 초대 코드를 통한 멤버 초대 및 제거 |
| 15 | 내역 등록 시 초대된 사용자 선택 | 거래 등록 시 해당 멤버 지정 |
| 16 | 이번달 일별 수입/지출 Line 그래프 | 일별 추이를 라인 차트로 시각화 |

---

## 기술 스택

| 영역 | 기술 |
|------|------|
| API | Spring Boot 3.4 + Kotlin + Gradle |
| View | React 19 + TypeScript + Vite + Tailwind CSS v4 |
| DB | PostgreSQL 16 |
| 인증 | OAuth2 (Google) + JWT |
| 배포 | AWS (EC2, RDS, S3, CloudFront, CodeDeploy) |

### 주요 라이브러리

**API**
- Spring Boot Starter Web / JPA / Security / Validation / OAuth2-Client
- jjwt (JWT 토큰)
- jasypt (프로퍼티 암호화)
- Flyway (DB 마이그레이션)
- Testcontainers (통합 테스트)

**View**
- react-router-dom (라우팅)
- axios (HTTP 클라이언트)
- @tanstack/react-query (서버 상태 관리)
- recharts (차트)
- lucide-react (아이콘)
- date-fns (날짜 유틸리티)
- tailwindcss v4
- vitest + @testing-library/react (테스트)

---

## DB 스키마

### ERD

```
┌──────────────┐       ┌──────────────────┐       ┌──────────────┐
│   members    │       │  budget_books    │       │  categories  │
├──────────────┤       ├──────────────────┤       ├──────────────┤
│ id (PK)      │──┐    │ id (PK)          │──┬───│ id (PK)      │
│ email        │  │    │ name             │  │    │ budget_book_id│
│ nickname     │  │    │ description      │  │    │ name         │
│ profile_image│  ├───│ owner_id (FK)    │  │    │ type         │
│ provider     │  │    │ invite_code      │  │    │ icon         │
│ provider_id  │  │    │ created_at       │  │    │ color        │
│ role         │  │    │ updated_at       │  │    │ sort_order   │
│ created_at   │  │    └──────────────────┘  │    │ is_active    │
│ updated_at   │  │                           │    └──────────────┘
└──────────────┘  │    ┌──────────────────┐  │
                  │    │budget_book_members│  │    ┌──────────────┐
                  │    ├──────────────────┤  │    │ transactions │
                  ├───│ member_id (FK)   │  │    ├──────────────┤
                  │    │ budget_book_id(FK)│──┤    │ id (PK)      │
                  │    │ role             │  ├───│ budget_book_id│
                  │    │ nickname         │  │    │ category_id  │
                  │    │ joined_at        │  │    │ member_id    │
                  │    └──────────────────┘  │    │ type         │
                  │                           │    │ amount       │
                  │    ┌──────────────────┐  │    │ description  │
                  │    │ monthly_budgets  │  │    │ transaction_ │
                  │    ├──────────────────┤  │    │   date       │
                  │    │ id (PK)          │  │    │ created_at   │
                  │    │ budget_book_id(FK)│──┘    │ updated_at   │
                  │    │ year             │       └──────────────┘
                  │    │ month            │
                  │    │ amount           │
                  │    └──────────────────┘
```

### 테이블 상세

```sql
-- members: 사용자 (OAuth2 연동)
CREATE TABLE members (
    id          BIGSERIAL PRIMARY KEY,
    email       VARCHAR(255) NOT NULL UNIQUE,
    nickname    VARCHAR(100) NOT NULL,
    profile_image VARCHAR(500),
    provider    VARCHAR(20) NOT NULL,
    provider_id VARCHAR(255) NOT NULL,
    role        VARCHAR(20) NOT NULL DEFAULT 'USER',
    created_at  TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP NOT NULL DEFAULT NOW()
);

-- budget_books: 가계부 (공유 단위)
CREATE TABLE budget_books (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    owner_id    BIGINT NOT NULL REFERENCES members(id),
    invite_code VARCHAR(20) NOT NULL UNIQUE,
    created_at  TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP NOT NULL DEFAULT NOW()
);

-- budget_book_members: 가계부 멤버 (OWNER/MEMBER)
CREATE TABLE budget_book_members (
    id              BIGSERIAL PRIMARY KEY,
    budget_book_id  BIGINT NOT NULL REFERENCES budget_books(id),
    member_id       BIGINT NOT NULL REFERENCES members(id),
    role            VARCHAR(20) NOT NULL DEFAULT 'MEMBER',
    nickname        VARCHAR(50),
    joined_at       TIMESTAMP NOT NULL DEFAULT NOW(),
    UNIQUE (budget_book_id, member_id)
);

-- monthly_budgets: 월간 예산
CREATE TABLE monthly_budgets (
    id              BIGSERIAL PRIMARY KEY,
    budget_book_id  BIGINT NOT NULL REFERENCES budget_books(id),
    year            INT NOT NULL,
    month           INT NOT NULL,
    amount          BIGINT NOT NULL,
    UNIQUE (budget_book_id, year, month)
);

-- categories: 수입/지출 카테고리
CREATE TABLE categories (
    id              BIGSERIAL PRIMARY KEY,
    budget_book_id  BIGINT NOT NULL REFERENCES budget_books(id),
    name            VARCHAR(50) NOT NULL,
    type            VARCHAR(10) NOT NULL,  -- INCOME | EXPENSE
    icon            VARCHAR(50),
    color           VARCHAR(7),
    sort_order      INT NOT NULL DEFAULT 0,
    is_active       BOOLEAN NOT NULL DEFAULT TRUE,
    UNIQUE (budget_book_id, name, type)
);

-- transactions: 수입/지출 내역
CREATE TABLE transactions (
    id              BIGSERIAL PRIMARY KEY,
    budget_book_id  BIGINT NOT NULL REFERENCES budget_books(id),
    category_id     BIGINT NOT NULL REFERENCES categories(id),
    member_id       BIGINT NOT NULL REFERENCES budget_book_members(id),
    type            VARCHAR(10) NOT NULL,  -- INCOME | EXPENSE
    amount          BIGINT NOT NULL,
    description     VARCHAR(255),
    transaction_date DATE NOT NULL,
    created_at      TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_transactions_book_date ON transactions(budget_book_id, transaction_date);
```

### 기본 카테고리 (가계부 생성 시 자동 생성)

**지출 카테고리**
| 이름 | 아이콘 |
|------|--------|
| 식비 | utensils |
| 교통비 | car |
| 주거비 | home |
| 통신비 | smartphone |
| 의류/미용 | shirt |
| 의료/건강 | heart-pulse |
| 교육 | graduation-cap |
| 문화/여가 | film |
| 경조사 | gift |
| 기타지출 | circle-ellipsis |

**수입 카테고리**
| 이름 | 아이콘 |
|------|--------|
| 급여 | wallet |
| 부수입 | briefcase |
| 용돈 | hand-coins |
| 이자/배당 | trending-up |
| 기타수입 | circle-plus |

---

## API 엔드포인트

**Base URL:** `/api/v1`

### Auth

| Method | Path | 설명 |
|--------|------|------|
| GET | `/oauth2/authorization/google` | Google 로그인 시작 |
| GET | `/api/v1/auth/me` | 현재 사용자 정보 |
| POST | `/api/v1/auth/refresh` | 토큰 갱신 |
| POST | `/api/v1/auth/logout` | 로그아웃 |

### Budget Books

| Method | Path | 설명 |
|--------|------|------|
| POST | `/budget-books` | 가계부 생성 |
| GET | `/budget-books` | 내 가계부 목록 |
| GET | `/budget-books/{bookId}` | 가계부 상세 |
| PATCH | `/budget-books/{bookId}` | 가계부 수정 |
| DELETE | `/budget-books/{bookId}` | 가계부 삭제 (OWNER) |

### Members

| Method | Path | 설명 |
|--------|------|------|
| POST | `/budget-books/{bookId}/invite` | 초대 코드 생성 (OWNER) |
| POST | `/budget-books/join` | 초대 코드로 가입 |
| GET | `/budget-books/{bookId}/members` | 멤버 목록 |
| DELETE | `/budget-books/{bookId}/members/{memberId}` | 멤버 제거 (OWNER) |
| DELETE | `/budget-books/{bookId}/members/me` | 가계부 탈퇴 |

### Monthly Budgets

| Method | Path | 설명 |
|--------|------|------|
| PUT | `/budget-books/{bookId}/budgets/{year}/{month}` | 월간 예산 설정 |
| GET | `/budget-books/{bookId}/budgets/{year}/{month}` | 월간 예산 조회 |
| GET | `/budget-books/{bookId}/budgets/{year}` | 연간 예산 목록 |

### Categories

| Method | Path | 설명 |
|--------|------|------|
| POST | `/budget-books/{bookId}/categories` | 카테고리 생성 |
| GET | `/budget-books/{bookId}/categories` | 카테고리 목록 (?type=) |
| PATCH | `/budget-books/{bookId}/categories/{id}` | 카테고리 수정 |
| DELETE | `/budget-books/{bookId}/categories/{id}` | 카테고리 비활성화 |

### Transactions

| Method | Path | 설명 |
|--------|------|------|
| POST | `/budget-books/{bookId}/transactions` | 내역 추가 |
| GET | `/budget-books/{bookId}/transactions` | 내역 목록 (?year&month&type&categoryId&memberId&page&size) |
| GET | `/budget-books/{bookId}/transactions/{txId}` | 내역 상세 |
| PATCH | `/budget-books/{bookId}/transactions/{txId}` | 내역 수정 |
| DELETE | `/budget-books/{bookId}/transactions/{txId}` | 내역 삭제 |

### Statistics / Dashboard

| Method | Path | 설명 | 기능# |
|--------|------|------|-------|
| GET | `/{bookId}/stats/dashboard?year=&month=` | 대시보드 요약 | #2,6,7,8 |
| GET | `/{bookId}/stats/top-expenses?year=&month=&limit=5` | Top N 지출 | #4 |
| GET | `/{bookId}/stats/recent?type=&categoryId=&memberId=` | 최근 내역 | #5 |
| GET | `/{bookId}/stats/monthly-trend?year=` | 월별 추이 | #9 |
| GET | `/{bookId}/stats/annual-trend?startYear=&endYear=` | 연간 추이 | #10 |
| GET | `/{bookId}/stats/daily-trend?year=&month=` | 일별 추이 | #16 |
| GET | `/{bookId}/stats/category-breakdown?year=&month=&period=` | 카테고리별 현황 | #13 |

### Dashboard Response 예시

```json
{
  "budget": {
    "amount": 3000000,
    "usedAmount": 1850000,
    "usagePercent": 61.67
  },
  "summary": {
    "totalIncome": 5000000,
    "totalExpense": 1850000,
    "balance": 3150000
  },
  "comparison": {
    "previousBalance": 2800000,
    "currentBalance": 3150000,
    "changePercent": 12.5,
    "direction": "UP"
  }
}
```

---

## 프로젝트 구조

### API (Spring Boot + Kotlin)

```
api/src/main/kotlin/com/moasallim/api/
├── domain/              # 엔티티, Repository 인터페이스, 도메인 서비스
│   ├── member/          # Member, MemberRepository, MemberService
│   ├── budgetbook/      # BudgetBook, BudgetBookMember, 관련 Repository/Service
│   ├── budget/          # MonthlyBudget, Repository, Service
│   ├── category/        # Category, Repository, Service
│   └── transaction/     # Transaction, Repository, Service
├── application/         # Facade (유스케이스), Request/Response DTO
│   ├── auth/            # AuthFacade, TokenResponse, MemberResponse
│   ├── budgetbook/      # BudgetBookFacade, 요청/응답 DTO
│   ├── budget/          # MonthlyBudgetFacade
│   ├── category/        # CategoryFacade
│   ├── transaction/     # TransactionFacade
│   └── stats/           # StatsFacade, Dashboard/Trend/Breakdown Response
├── infrastructure/      # JPA Repository 구현체
├── interfaces/          # Controller, EventListener
│   └── api/             # REST Controllers, ApiResponse, ControllerAdvice
└── support/             # 보안(OAuth2, JWT), 에러처리, 로깅, 설정
```

### View (React + TypeScript)

```
view/src/
├── api/                 # Axios 클라이언트, API 호출 함수
├── types/               # TypeScript 타입 정의
├── hooks/               # Custom hooks (useAuth, useDashboard, useStats 등)
├── contexts/            # AuthContext, BudgetBookContext
├── pages/               # 페이지 컴포넌트 (Dashboard, Transaction, Stats 등)
├── components/          # 재사용 UI 컴포넌트
│   ├── common/          # Layout, Header, Sidebar, Modal
│   ├── dashboard/       # BudgetUsageCard, SummaryCard, TopExpensesCard
│   ├── transaction/     # TransactionTable, TransactionForm, Filter
│   ├── stats/           # MonthlyLineChart, AnnualLineChart, DailyLineChart
│   ├── budget/          # BudgetForm
│   ├── category/        # CategoryList, CategoryForm
│   └── member/          # MemberList, InviteCodeCard
├── utils/               # format, token, date 유틸
└── styles/              # Tailwind CSS
```

---

## 배포 아키텍처

```
Route 53 (DNS)
├── moasallim.kr → CloudFront → S3 (React SPA)
└── api.moasallim.kr → EC2 (Spring Boot) → RDS (PostgreSQL)

CI/CD: GitHub Actions
├── API:  Gradle Build → S3 → CodeDeploy → EC2
└── View: npm build → S3 sync → CloudFront invalidation
```

---

## 구현 순서

### Phase 1: 프로젝트 초기화
1. 루트 디렉토리 및 README.md 작성
2. `api/` Spring Boot 프로젝트 초기화
3. `view/` React 프로젝트 초기화

### Phase 2: API 기반 구축
4. JPA 엔티티 + Flyway 마이그레이션
5. OAuth2 Google 로그인 + JWT 토큰 발급
6. 공통 모듈 (ApiResponse, 에러 처리, CORS, 권한 체크)

### Phase 3: 핵심 도메인 API
7. 가계부 CRUD + 멤버 관리
8. 카테고리 CRUD
9. 내역(Transaction) CRUD
10. 월간 예산 CRUD

### Phase 4: 통계 API
11. 대시보드, Top 5, 최근 내역
12. 월별/연간/일별 추이, 카테고리별 현황

### Phase 5: 프론트엔드
13. 인증 플로우
14. 대시보드 페이지
15. 내역 관리 페이지
16. 통계 페이지
17. 설정 페이지

---

## 검증 방법

1. **API 테스트**: Swagger UI (`/swagger-ui.html`)로 전체 엔드포인트 동작 확인
2. **통합 테스트**: Testcontainers로 실제 PostgreSQL 기반 테스트
3. **프론트엔드 테스트**: Vitest + React Testing Library로 컴포넌트/훅 테스트
4. **E2E 흐름**: 가입 → 가계부 생성 → 멤버 초대 → 예산 설정 → 내역 등록 → 대시보드 확인
