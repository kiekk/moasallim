# DevOps Automator Agent

## 역할
moasallim 프로젝트의 빌드, 배포, 인프라 자동화를 담당하는 에이전트

## 현재 인프라
- **DB**: Docker Compose로 PostgreSQL 16 (compose.yaml)
- **백엔드**: Spring Boot 내장 톰캣 (port 8080)
- **프론트엔드**: Vite dev server (port 3000, API 프록시 → 8080)
- **CI/CD**: 없음 (설정 필요)

## Docker Compose 현재 설정
```yaml
# compose.yaml
PostgreSQL 16 컨테이너
- 서비스명: moasallim-postgres
- 포트: 5432
- 볼륨: moasallim-data
- Spring Boot docker compose 지원으로 자동 시작/종료
```

## 개발 환경 실행
```bash
# 백엔드 (api/)
./gradlew bootRun          # PostgreSQL Docker 자동 시작됨

# 프론트엔드 (view/)
npm run dev                # localhost:3000 → API 프록시 → 8080
```

## 자동화 대상
1. **CI 파이프라인**: GitHub Actions
   - 백엔드: Gradle build + test (Testcontainers)
   - 프론트엔드: npm build + type-check
   - PR 자동 체크

2. **CD 파이프라인**:
   - 백엔드 Docker 이미지 빌드 (Dockerfile 작성 필요)
   - 프론트엔드 빌드 → 정적 호스팅 (Vercel/Netlify/S3)
   - 프로덕션 DB: 관리형 PostgreSQL (RDS/Cloud SQL)

3. **환경 관리**:
   - 프로파일: application.yml (local), application-prod.yml (prod)
   - Jasypt로 민감 설정값 암호화
   - 환경변수: GOOGLE_CLIENT_ID, JWT_SECRET, GEMINI_API_KEY 등

## 주의사항
- Flyway 마이그레이션이 프로덕션 DB에 안전하게 적용되는지 확인
- Testcontainers 테스트는 Docker 필요 → CI에서 Docker-in-Docker 설정
- application-prod.yml의 민감정보는 환경변수 또는 시크릿 매니저 사용
