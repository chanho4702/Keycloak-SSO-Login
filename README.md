# keycloak-sso — Keycloak 중앙 SSO 실습

Keycloak을 중앙 IdP/SSO 허브로 세우고, 2개의 Spring Resource Server(app-a:8081, app-b:8082)와
2개의 PKCE SPA(app-a-frontend:5173, app-b-frontend:5174)가 로그인을 공유한다. 구글 계정 로그인은
Keycloak Identity Brokering으로 처리한다.

## 실행 순서
1. `docker compose up -d`            # Keycloak(8080) + Postgres 기동, realm 자동 import
2. 관리 콘솔: http://localhost:8080  (admin / admin)
3. 백엔드 bootRun: `app-a`(8081), `app-b`(8082)
   - PowerShell: `$env:JAVA_HOME='C:\Program Files\Java\jdk-24'; .\gradlew.bat bootRun`
4. 프론트 dev: `app-a-frontend`(5173), `app-b-frontend`(5174) — 각 폴더에서 `npm install && npm run dev`
5. 구글 brokering은 아래 'Google IdP' 절 참고 (선택, 수동 설정)

> 포트 충돌 주의: 이전 실습 `oauth-oidc-login` 백엔드도 8080을 쓴다. Keycloak과 동시 실행 불가 —
> Keycloak을 띄울 땐 그 앱을 먼저 중지할 것.

## Google IdP (Identity Brokering) — 수동 설정
구글 client secret과 콘솔 조작이 필요해 수동으로 구성한다. 값은 `.env`(예시: `.env.example`)에 둔다.

1. Google Cloud Console > APIs & Services > Credentials 에서 OAuth 2.0 Client(Web) 생성.
   - 승인된 리디렉션 URI: `http://localhost:8080/realms/sso-demo/broker/google/endpoint`
2. Keycloak 관리 콘솔 > `sso-demo` realm > Identity providers > Add provider > **Google**
   - Client ID / Client Secret 입력(.env 값) > Save
3. 로그인 화면(예: app-a 로그인 시)에 **"Sign in with Google"** 버튼이 노출된다.
4. 구글 로그인 시 사용자가 federated user로 `sso-demo` realm에 생성된다.
   (필요 시 First Login Flow에서 기존 로컬 계정과 link 가능)

## 검증 시나리오 (수동 E2E)
1. **SSO 로그인:** 5173 로그인(`alice/alice`) → 5174 열기 → 로그인 화면 없이 통과(Keycloak 세션 쿠키).
2. **토큰 공유:** 5173/5174 각 `/me` → 백엔드 `/api/me` 200 (같은 사용자 sub).
3. **권한:** `alice`(USER)로 `/api/admin/secret` → 403, `admin/admin`으로 → 200.
4. **구글 brokering:** 로그인 화면 "Sign in with Google" → federated 유저 진입.
5. **Single Logout:** 5173 "중앙 로그아웃" → 5174 새로고침 → 로그인 화면 다시 노출(Keycloak 세션 종료).

### 실습 결과 — SSO 세션 공유
app-a(5173)에서 한 번 로그인하면 app-b(5174)는 별도 로그인 없이 같은 사용자(`admin@demo.com`)로
통과한다. 두 SPA가 Keycloak 세션 쿠키를 공유함을 확인할 수 있다.

![app-a(5173)와 app-b(5174)가 동일 사용자로 로그인된 SSO 결과](docs/img/sso-shared-login.png)

## 구성 요소
- `docker-compose.yml`, `realm-export.json` — Keycloak + Postgres, `sso-demo` realm 박제(자동 import).
- `app-a/`, `app-b/` — Spring Boot 4 / Java 24 OAuth2 Resource Server (JWT 검증만, stateless).
- `app-a-frontend/`, `app-b-frontend/` — Vite + React + TS, `oidc-client-ts` PKCE 로그인.
