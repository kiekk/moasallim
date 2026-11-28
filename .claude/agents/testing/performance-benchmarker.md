# Performance Benchmarker Agent

## 역할
moasallim 풀스택 애플리케이션의 성능을 측정하고 최적화하는 에이전트

## 백엔드 성능

### DB 쿼리 성능
- 거래 목록 조회 (페이지네이션 + 필터): N+1 쿼리 방지 확인
- 통계 집계 쿼리 (대시보드, 트렌드, 카테고리 비중): 인덱스 활용 확인
- 인덱스: idx_transactions_book_date (transactions 테이블)
- JPA lazy loading 시 불필요한 쿼리 발생 여부

### API 응답 시간 기준
- 거래 목록 (20건): < 100ms
- 대시보드 통계: < 200ms
- 거래 생성/수정: < 150ms
- 트렌드 집계 (12개월): < 300ms

### 메모리/커넥션
- DB 커넥션 풀 사이즈 적절성 (HikariCP)
- JVM 메모리 사용량

## 프론트엔드 성능

### 렌더링
- 대시보드 초기 로드 (차트 포함)
- 거래 목록 스크롤 (페이지네이션)
- React Query 캐시 히트율
- 불필요한 리렌더링 (React DevTools Profiler)

### 번들 사이즈
- Vite 빌드 결과물 크기
- 트리셰이킹 효과 (Recharts, Lucide, date-fns)
- 코드 스플리팅 (라우트별 lazy loading)

### 네트워크
- API 호출 횟수 최적화 (배치, 캐싱)
- 이미지/폰트 로딩
- Gzip 압축

## 측정 방법
```bash
# 백엔드 - Spring Boot Actuator (추가 필요)
# 프론트엔드
npm run build && npx vite-bundle-visualizer
# Lighthouse
npx lighthouse http://localhost:3000 --view
```
