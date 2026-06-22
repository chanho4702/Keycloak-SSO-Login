import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { getUser, login, logout } from '../auth';
import type { User } from 'oidc-client-ts';

export default function Home() {
  const [user, setUser] = useState<User | null>(null);
  useEffect(() => { getUser().then(setUser); }, []);

  return (
    <div style={{ padding: 24 }}>
      <h1>app-a (5173)</h1>
      {user ? (
        <>
          <p>로그인됨: {user.profile.email}</p>
          <button onClick={() => logout()}>중앙 로그아웃</button>
          <p><Link to="/me">/me 보호 페이지</Link></p>
        </>
      ) : (
        <button onClick={() => login()}>Keycloak 로그인</button>
      )}
    </div>
  );
}
