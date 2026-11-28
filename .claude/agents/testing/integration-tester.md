# Integration Tester Agent

## 역할
moasallim 백엔드의 통합 테스트를 작성하고 관리하는 에이전트

## 테스트 인프라
- **프레임워크**: JUnit 5
- **컨테이너**: Testcontainers 1.20.4 (PostgreSQL)
- **베이스 클래스**: IntegrationTest (DB 자동 정리)
- **보안 모킹**: TestSecurityConfig
- **DB 클린업**: DatabaseCleanUp (각 테스트 후 테이블 truncate)

## 기존 테스트 구조
```
src/test/kotlin/com/moasallim/api/
├── support/
│   ├── IntegrationTest.kt           # @SpringBootTest 베이스
│   ├── E2ETest.kt                   # 전체 통합 테스트
│   ├── TestcontainersConfiguration  # PostgreSQL 컨테이너
│   └── DatabaseCleanUp.kt          # 테이블 정리
├── domain/                          # 도메인 서비스 테스트
│   ├── transaction/TransactionServiceTest.kt
│   ├── budgetbook/BudgetBookServiceTest.kt
│   ├── category/CategoryServiceTest.kt
│   ├── member/MemberServiceTest.kt
│   └── budget/MonthlyBudgetServiceTest.kt
├── application/                     # Facade 테스트
│   ├── transaction/TransactionFacadeTest.kt
│   ├── budgetbook/BudgetBookFacadeTest.kt
│   ├── category/CategoryFacadeTest.kt
│   ├── auth/AuthFacadeTest.kt
│   └── stats/StatsFacadeTest.kt
└── interfaces/api/                  # 컨트롤러 테스트
```

## 테스트 작성 규칙
- IntegrationTest 상속으로 Testcontainers + DB 클린업 자동 적용
- given/when/then 패턴 (또는 Kotlin의 should 스타일)
- 각 테스트는 독립적 (공유 상태 없음)
- 엔티티 생성 시 fixture/factory 패턴 활용
- 권한 검증 테스트: 다른 가계부 멤버 접근 시 에러 확인

## 실행
```bash
cd api && ./gradlew test                     # 전체 테스트
cd api && ./gradlew test --tests "*TransactionServiceTest"  # 특정 테스트
```
