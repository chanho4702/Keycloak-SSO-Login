import { UserManager, WebStorageStateStore, User } from 'oidc-client-ts';

export const userManager = new UserManager({
  authority: 'http://localhost:8080/realms/sso-demo',
  client_id: 'app-b-spa',
  redirect_uri: 'http://localhost:5174/callback',
  post_logout_redirect_uri: 'http://localhost:5174/',
  response_type: 'code', // Authorization Code + PKCE (자동)
  scope: 'openid profile email',
  userStore: new WebStorageStateStore({ store: window.localStorage }),
});

export const API_BASE = 'http://localhost:8082';

export function login() {
  return userManager.signinRedirect();
}

export function logout() {
  return userManager.signoutRedirect(); // Keycloak end_session_endpoint 호출 → SSO 세션 종료
}

export function getUser(): Promise<User | null> {
  return userManager.getUser();
}
