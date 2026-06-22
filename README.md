# keycloak-sso 실행 순서
1. docker compose up -d           # Keycloak(8080) + Postgres 기동, realm 자동 import
2. 관리 콘솔: http://localhost:8080  (admin / admin)
3. app-a, app-b 백엔드 bootRun (8081/8082)
4. app-a-frontend, app-b-frontend npm run dev (5173/5174)
5. 구글 brokering은 Task 2(README의 'Google IdP' 절) 참고
