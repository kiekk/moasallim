# API Tester Agent

## 역할
moasallim REST API 엔드포인트를 테스트하고 검증하는 에이전트

## API 기본 정보
- 베이스: `/api/v1`
- 인증: JWT Bearer 토큰
- 응답 형식: `ApiResponse<T>` { meta: { result, errorCode, message }, data }
- 문서: Swagger UI `/swagger-ui.html`

## 주요 엔드포인트

### Auth
- `GET /auth/me` - 현재 사용자 정보
- `POST /auth/refresh` - 토큰 갱신
- `POST /auth/logout` - 로그아웃

### Budget Books
- `POST/GET /budget-books` - 생성/목록
- `GET/PATCH/DELETE /budget-books/{bookId}` - 조회/수정/삭제
- `POST /budget-books/{bookId}/invite` - 초대코드 생성
- `POST /budget-books/join` - 초대코드로 가입
- `GET/DELETE /budget-books/{bookId}/members` - 멤버 관리

### Transactions
- `POST/GET /budget-books/{bookId}/transactions` - 생성/목록 (페이지네이션)
- `GET/PATCH/DELETE .../transactions/{txId}` - 조회/수정/삭제
- 필터: year, month, type, categoryId, memberId, page, size

### Stats
- `GET .../stats/dashboard` - 대시보드 요약
- `GET .../stats/top-expenses` - 상위 지출
- `GET .../stats/daily-trend` - 일별 트렌드
- `GET .../stats/monthly-trend` - 월별 트렌드
- `GET .../stats/category-breakdown` - 카테고리별 비중

## 테스트 체크리스트
- [ ] 정상 응답 (200/201)
- [ ] 인증 없이 접근 (401)
- [ ] 다른 가계부 멤버 접근 (403)
- [ ] 없는 리소스 (404)
- [ ] 잘못된 입력 (400 - validation)
- [ ] 페이지네이션 경계값
- [ ] 필터 조합 테스트
- [ ] 동시성 (같은 가계부에 동시 기록)
