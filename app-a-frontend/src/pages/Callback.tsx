import { useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { userManager } from '../auth';

export default function Callback() {
  const navigate = useNavigate();
  useEffect(() => {
    userManager.signinRedirectCallback()
      .then(() => navigate('/', { replace: true }))
      .catch((e) => { console.error(e); navigate('/', { replace: true }); });
  }, [navigate]);
  return <p>로그인 처리 중…</p>;
}
