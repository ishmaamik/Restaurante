'use client';

import { useEffect } from 'react';
import { usePathname, useRouter } from 'next/navigation';
import { useAuth } from '@/context/auth';
import { homeFor } from '@/lib/format';
import { Loading } from './ui';

// UI guard only; the backend enforces the real permissions
export default function Guard({ roles, children }) {
  const { user } = useAuth();
  const router = useRouter();
  const pathname = usePathname();
  const allowed = user && roles.includes(user.role);

  useEffect(() => {
    if (!user) router.replace(`/login?next=${pathname}`);
    else if (!allowed) router.replace(homeFor(user.role));
  }, [user, allowed, pathname, router]);

  return allowed ? children : <Loading />;
}
