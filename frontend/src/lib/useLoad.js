'use client';

import { useCallback, useEffect, useRef, useState } from 'react';

/** Loads data on mount and, when pollMs is set, keeps it fresh. `loader` must be stable. */
export function useLoad(loader, pollMs) {
  const [state, setState] = useState({ data: null, error: '' });
  const latest = useRef(0);

  const reload = useCallback(() => {
    const call = ++latest.current;
    // Ignore responses that arrive after a newer request has started
    return loader().then(
      (data) => { if (call === latest.current) setState({ data, error: '' }); },
      (e) => { if (call === latest.current) setState((s) => ({ ...s, error: e.message })); },
    );
  }, [loader]);

  useEffect(() => {
    reload();
    if (!pollMs) return undefined;
    const timer = setInterval(reload, pollMs);
    return () => clearInterval(timer);
  }, [reload, pollMs]);

  return { ...state, reload };
}
