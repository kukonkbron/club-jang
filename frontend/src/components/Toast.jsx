import { useEffect } from 'react';

export function Toast({ aviso, onCerrar, duracion = 3200 }) {
  useEffect(() => {
    if (!aviso) return undefined;
    const timer = setTimeout(onCerrar, duracion);
    return () => clearTimeout(timer);
  }, [aviso, onCerrar, duracion]);

  if (!aviso) return null;

  return (
    <div className={`toast-notice ${aviso.tipo === 'error' ? 'toast-error' : 'toast-ok'}`}>
      {aviso.texto}
    </div>
  );
}