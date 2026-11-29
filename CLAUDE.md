# 모아살림 (moasallim)

> 함께 쓰는 가계부 — 공유 가계부로 가족·커플의 수입/지출을 관리하고, AI가 소비 패턴을 분석해 맞춤 금융 조언을 제공

## 기술 스택
- **백엔드**: Kotlin 2.1 + Spring Boot 3.4 + JPA + PostgreSQL 16 + Flyway
- **프론트엔드**: React 19 + TypeScript 5.8 + Vite 6.2 + Tailwind CSS v4 + React Query 5
- **인증**: Google OAuth2 + JWT (jjwt)
- **AI**: Google Gemini API (@google/genai)
- **테스트**: JUnit 5 + Testcontainers (PostgreSQL)
- **인프라**: Docker Compose (PostgreSQL)

## 명령어

### 백엔드 (api/)
```bash
cd api && ./gradlew bootRun        # 개발 서버 (8080, PostgreSQL Docker 자동 시작)
cd api && ./gradlew test           # 전체 테스트
cd api && ./gradlew test --tests "*ServiceTest"  # 특정 테스트
```

### 프론트엔드 (view/)
```bash
cd view && npm run dev             # 개발 서버 (3000, API 프록시 → 8080)
cd view && npm run build           # 프로덕션 빌드
```

### 기타
- Swagger UI: http://localhost:8080/swagger-ui.html

## 백엔드 아키텍처
```
interfaces/api/   → REST 컨트롤러 (요청 수신, ApiResponse 래퍼)
application/      → Facade (유즈케이스 조합, DTO 변환)
domain/           → 서비스 + 엔티티 + 리포지토리 인터페이스
infrastructure/   → JPA 리포지토리 구현체
support/          → 보안(OAuth2/JWT), 에러처리, 설정
```

## 프론트엔드 구조
```
api/       → Axios 클라이언트 (인터셉터: Bearer 토큰, 401 refresh)
types/     → 백엔드 DTO 매칭 TypeScript 타입
hooks/     → React Query 커스텀 훅
contexts/  → AuthContext (JWT), BudgetBookContext (선택 가계부)
pages/     → Login, OAuthCallback, BudgetBookSelect, Dashboard
components/→ common/, dashboard/, transaction/, budget/, ai/
```

## 코딩 컨벤션

### 백엔드
- 새 기능: Domain → Application(Facade/DTO) → Interfaces(Controller) 순서
- DB 변경: Flyway 마이그레이션 파일 필수 (V{n}__description.sql)
- JPA ddl-auto=validate (Flyway 없이 스키마 자동 변경 안 됨)
- 가계부 접근 시 반드시 멤버십 검증
- 금액: BIGINT (원 단위)
- 테스트: IntegrationTest 상속 (Testcontainers + DB 자동 정리)

### 프론트엔드
- 새 API: api/ → types/ → hooks/ → components 순서
- React Query 쿼리키 기존 패턴 일관 유지
- Tailwind 유틸리티만 사용, path alias @/
- 금액: ₩ + 천 단위 콤마 (utils/format.ts)
- 모든 UI 텍스트 한국어

## 주의사항
- API 키/시크릿은 절대 커밋 금지 (.env, application-prod.yml)
- Gemini API 키가 프론트엔드에 노출됨 → 백엔드 이전 권장
- JWT는 localStorage 저장 (XSS 취약 → HttpOnly Cookie 전환 검토)
- Jasypt로 프로퍼티 암호화 사용 중

## 에이전트 구성
`.claude/agents/` 디렉토리에 역할별 전문 에이전트가 구성됨:
- `engineering/` - 프론트엔드, 백엔드, AI, DevOps
- `product/` - 스프린트 우선순위, 피드백 분석
- `design/` - UI 디자인, UX 리서치
- `testing/` - 통합 테스트, API 테스트, 성능 벤치마크
- `operations/` - 보안 감사, 분석 리포트
