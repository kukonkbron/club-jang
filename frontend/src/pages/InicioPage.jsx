import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { CarpetaModal } from '../components/CarpetaModal.jsx';
import { useAuth } from '../context/useAuth.js';
import { apiRequest } from '../services/api.js';
import { obtenerRutaCarpetaPrincipal } from '../utils/format.js';

function esCarpetaEvolucion(nombre) {
  const texto = (nombre || '')
    .toLowerCase()
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '');
  return texto.includes('evoluci');
}

function resolverRutaCarpeta(carpeta) {
  if (esCarpetaEvolucion(carpeta?.nombre)) {
    return '/evolucion';
  }
  return obtenerRutaCarpetaPrincipal(carpeta);
}

function IconoCarpeta({ nombre }) {
  const texto = (nombre || '').toLowerCase();

  if (texto.includes('competidor')) {
    return (
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
        <path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2" />
        <circle cx="9" cy="7" r="4" />
        <path d="M22 21v-2a4 4 0 0 0-3-3.87" />
        <path d="M16 3.13a4 4 0 0 1 0 7.75" />
      </svg>
    );
  }

  if (texto.includes('intervenci')) {
    return (
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
        <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" />
        <polyline points="14 2 14 8 20 8" />
        <line x1="8" y1="13" x2="16" y2="13" />
        <line x1="8" y1="17" x2="13" y2="17" />
      </svg>
    );
  }

  if (texto.includes('agenda')) {
    return (
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
        <rect x="3" y="4" width="18" height="18" rx="2" ry="2" />
        <line x1="16" y1="2" x2="16" y2="6" />
        <line x1="8" y1="2" x2="8" y2="6" />
        <line x1="3" y1="10" x2="21" y2="10" />
      </svg>
    );
  }

  if (texto.includes('evoluci')) {
    return (
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
        <polyline points="9 11 12 14 22 4" />
        <path d="M21 12v7a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11" />
      </svg>
    );
  }

  return (
    <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
      <path d="M22 19a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h5l2 3h9a2 2 0 0 1 2 2z" />
    </svg>
  );
}

export function InicioPage() {
  const { usuario, esPsicologa, logout } = useAuth();
  const navigate = useNavigate();

  const [carpetas, setCarpetas] = useState([]);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState('');
  const [modalAbierto, setModalAbierto] = useState(false);

  useEffect(() => {
    let activo = true;

    async function cargarCarpetas() {
      try {
        const data = await apiRequest('/carpetas/principales');
        if (activo) {
          setCarpetas(data);
        }
      } catch (err) {
        if (err.status === 401) {
          logout();
          return;
        }
        if (activo) {
          setError(err.message || 'No se pudieron cargar las secciones.');
        }
      } finally {
        if (activo) {
          setCargando(false);
        }
      }
    }

    cargarCarpetas();

    return () => {
      activo = false;
    };
  }, [logout]);

  async function crearCarpeta(datos) {
    const creada = await apiRequest('/carpetas/principales', {
      method: 'POST',
      body: datos,
    });
    setCarpetas((prev) => [...prev, creada]);
    setModalAbierto(false);
  }

  const tieneCarpetaEvolucion = carpetas.some((carpeta) =>
    esCarpetaEvolucion(carpeta.nombre)
  );

  return (
    <section>
      <div className="page-header">
        <div>
          <h1 className="page-title">Hola, {usuario?.nombre || 'bienvenido'}</h1>
          <p className="page-subtitle">
            {esPsicologa
              ? 'Selecciona un apartado para gestionar el club.'
              : 'Secciones disponibles para consulta.'}
          </p>
        </div>

        {esPsicologa && (
          <button
            type="button"
            className="btn btn-primary"
            onClick={() => setModalAbierto(true)}
          >
            + Nueva carpeta
          </button>
        )}
      </div>

      {error && <div className="alert alert-error notice-bar">{error}</div>}

      {cargando ? (
        <div className="loading-state">
          <div className="spinner" />
          <span>Cargando menú...</span>
        </div>
      ) : (
        <div className="folder-grid">
          {carpetas.map((carpeta) => (
            <button
              key={carpeta.id}
              type="button"
              className="folder-card"
              onClick={() => navigate(resolverRutaCarpeta(carpeta))}
            >
              <div className="folder-icon">
                <IconoCarpeta nombre={carpeta.nombre} />
              </div>
              <div>
                <div className="folder-name">{carpeta.nombre}</div>
                {esPsicologa && (
                  <div className="folder-meta">
                    <span
                      className={carpeta.visibleMaestro ? 'dot-shared' : 'dot-private'}
                    />
                    <span>
                      {carpeta.visibleMaestro ? 'Visible para maestros' : 'Solo psicóloga'}
                    </span>
                  </div>
                )}
              </div>
            </button>
          ))}

          {!tieneCarpetaEvolucion && (
            <button
              type="button"
              className="folder-card"
              onClick={() => navigate('/evolucion')}
            >
              <div className="folder-icon">
                <IconoCarpeta nombre="Evolución de la planificación" />
              </div>
              <div>
                <div className="folder-name">Evolución de la planificación</div>
                {esPsicologa && (
                  <div className="folder-meta">
                    <span className="dot-shared" />
                    <span>Visible para maestros</span>
                  </div>
                )}
              </div>
            </button>
          )}
        </div>
      )}

      {modalAbierto && (
        <CarpetaModal
          onGuardar={crearCarpeta}
          onCerrar={() => setModalAbierto(false)}
        />
      )}
    </section>
  );
}