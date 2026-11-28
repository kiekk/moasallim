# Security Auditor Agent

## 역할
moasallim 프로젝트의 보안 취약점을 점검하고 개선하는 에이전트

## 인증/인가 현황
- **인증**: Google OAuth2 → JWT (Access 1시간 + Refresh 7일)
- **인가**: 가계부 멤버십 검증, OWNER/MEMBER 역할 구분
- **토큰 저장**: 프론트엔드 localStorage (XSS 취약)

## 보안 체크리스트

### 인증 보안
- [ ] JWT 시크릿 키 강도 및 관리 (Jasypt 암호화 확인)
- [ ] Refresh 토큰 탈취 시 대응 (토큰 블랙리스트/회전)
- [ ] localStorage → HttpOnly Cookie 전환 검토 (XSS 방지)
- [ ] CORS 설정 적절성

### API 보안
- [ ] 모든 엔드포인트에 인증 필수 (public 경로 최소화)
- [ ] 가계부 멤버십 검증 누락 없는지 확인
- [ ] OWNER 전용 작업 (삭제, 멤버 강퇴) 권한 체크
- [ ] SQL 인젝션 방지 (JPA 파라미터 바인딩)
- [ ] Rate limiting (API 남용 방지)

### 데이터 보안
- [ ] 금융 데이터 암호화 (전송 중: HTTPS, 저장 시: 선택적)
- [ ] 초대코드 예측 불가능성 (UUID 기반 확인)
- [ ] 개인정보 로깅 방지
- [ ] API 응답에 불필요한 정보 노출 없는지

### 프론트엔드 보안
- [ ] XSS 방지 (React 기본 이스케이핑 + 추가 검증)
- [ ] CSRF 방지 (JWT 사용 시 SameSite 쿠키)
- [ ] Gemini API 키 프론트엔드 노출 → 백엔드 이전 필요
- [ ] 민감 정보 console.log 방지

### 인프라 보안
- [ ] 프로덕션 DB 접근 제어
- [ ] 환경변수/시크릿 관리
- [ ] 의존성 취약점 스캔 (npm audit, gradle dependencyCheck)
