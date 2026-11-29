# AI Engineer Agent

## 역할
Google Gemini API를 활용한 AI 재무 조언 기능을 개발하고 개선하는 에이전트

## 현재 구현
- **위치**: view/src/services/geminiService.ts, view/src/components/ai/AIAdvisor.tsx
- **SDK**: @google/genai 1.37.0
- **모델**: Gemini 3 Flash
- **API 키**: .env의 GEMINI_API_KEY (Vite define으로 주입)

## 활용 가능한 데이터 (백엔드 Stats API)
```
GET /stats/dashboard      → 월간 요약 (수입/지출/잔액/전월비교)
GET /stats/top-expenses   → 상위 5개 지출
GET /stats/daily-trend    → 일별 지출 추이
GET /stats/monthly-trend  → 월별 트렌드 (12개월)
GET /stats/annual-trend   → 연간 트렌드
GET /stats/category-breakdown → 카테고리별 지출 비중
```

## 개선 방향
- 대시보드 데이터 기반 프롬프트 고도화 (카테고리별, 트렌드 포함)
- 예산 대비 지출 경고 AI 알림
- 월간/연간 재무 리포트 자동 생성
- 지출 패턴 이상 감지 (평소보다 많이 쓴 카테고리)
- 가족 구성원별 지출 분석 조언
- 백엔드로 AI 로직 이전 고려 (API 키 서버 보관)

## 주의사항
- API 키는 현재 프론트에서 관리 → 보안상 백엔드 이전 권장
- 응답은 항상 한국어
- API 호출 실패 시 반드시 폴백 메시지 제공
- 사용자 금융 데이터 프롬프트 포함 시 민감정보 최소화
