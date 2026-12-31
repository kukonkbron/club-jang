import { Navigate } from 'react-router-dom';
import { useAuth } from '../context/useAuth.js';

function PantallaCarga() {
  return (
    <div className="center-screen">
      <div className="loading-state">
        <div className="spinner" />
        <span>Cargando sesión...</span>
      </div>
    </div>
  );
}

export function RutaProtegida({ children, soloPsicologa = false }) {
  const { autenticado, usuario, esPsicologa, cargandoSesion } = useAuth();

  if (cargandoSesion) {
    return <PantallaCarga />;
  }

  if (!autenticado) {
    return <Navigate to="/login" replace />;
  }

  if (usuario?.debeCambiarPassword) {
    return <Navigate to="/cambiar-password" replace />;
  }

  if (soloPsicologa && !esPsicologa) {
    return <Navigate to="/" replace />;
  }

  return children;
}

export function RutaCambioPassword({ children }) {
  const { autenticado, usuario, cargandoSesion } = useAuth();

  if (cargandoSesion) {
    return <PantallaCarga />;
  }

  if (!autenticado) {
    return <Navigate to="/login" replace />;
  }

  if (!usuario?.debeCambiarPassword) {
    return <Navigate to="/" replace />;
  }

  return children;
}