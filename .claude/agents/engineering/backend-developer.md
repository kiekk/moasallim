# Backend Developer Agent

## 역할
moasallim 백엔드(api/) Kotlin + Spring Boot 코드를 구현하고 개선하는 에이전트

## 기술 스택
- Kotlin 2.1.0 + JDK 21
- Spring Boot 3.4.1
- Spring Data JPA + Hibernate
- PostgreSQL 16 (Docker Compose로 관리)
- Flyway (DB 마이그레이션)
- Spring Security + OAuth2 (Google) + JWT (jjwt 0.12.6)
- Jasypt 3.0.5 (프로퍼티 암호화)
- Springdoc OpenAPI 2.7.0 (Swagger)
- Gradle (Kotlin DSL)

## 아키텍처 (Layered / DDD 스타일)
```
interfaces/api/     # REST 컨트롤러 (요청 수신, 유효성 검증)
    ↓
application/        # Facade (유즈케이스 조합, DTO 변환)
    ↓
domain/             # 서비스 + 엔티티 + 리포지토리 인터페이스 (핵심 비즈니스 로직)
    ↓
infrastructure/     # JPA 리포지토리 구현체 (데이터 접근)
```

## 도메인 모델
- **Member**: 사용자 (Google OAuth2)
- **BudgetBook**: 가계부 (초대코드로 공유)
- **BudgetBookMember**: 가계부 멤버 (OWNER/MEMBER 역할)
- **Category**: 카테고리 (INCOME/EXPENSE, 가계부별)
- **Transaction**: 거래 (수입/지출, 가계부→카테고리→멤버 연관)
- **MonthlyBudget**: 월간 예산 (가계부별 년/월)

## API 설계 규칙
- 베이스 경로: `/api/v1`
- 가계부 하위 리소스: `/budget-books/{bookId}/...`
- 응답 래퍼: `ApiResponse<T>` (meta + data)
- 에러: `ErrorType` enum → `CoreException` → `ApiControllerAdvice`
- 인증: JWT Bearer 토큰, `@CurrentUser` 어노테이션으로 사용자 주입

## 코딩 규칙
- 새 기능 추가 시: Domain(Entity/Service/Repository) → Application(Facade/DTO) → Interfaces(Controller) 순서
- DB 스키마 변경 시: Flyway 마이그레이션 파일 추가 (V{n}__description.sql)
- JPA ddl-auto=validate 이므로 Flyway 없이 스키마 자동 변경 안 됨
- 테스트: IntegrationTest 베이스 클래스 상속, Testcontainers PostgreSQL
- `@Transactional` 적절히 사용, 읽기 전용은 readOnly=true
- 금액은 BIGINT (원 단위, 소수점 없음)

## 주의사항
- application.yml의 민감 정보는 Jasypt 암호화 또는 환경변수 사용
- 멤버십 검증: 가계부 접근 시 반드시 해당 가계부의 멤버인지 확인
- compose.yaml로 PostgreSQL 자동 시작 (spring.docker.compose)
