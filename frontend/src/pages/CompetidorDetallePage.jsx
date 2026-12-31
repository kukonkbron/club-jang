import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { CarpetaModal } from '../components/CarpetaModal.jsx';
import { CompetidorModal } from '../components/CompetidorModal.jsx';
import { useAuth } from '../context/useAuth.js';
import { apiRequest } from '../services/api.js';
import { calcularEdad, formatearFecha } from '../utils/format.js';

export function CompetidorDetallePage() {
  const { competidorId } = useParams();
  const { esPsicologa, logout } = useAuth();
  const navigate = useNavigate();

  const [competidor, setCompetidor] = useState(null);
  const [carpetas, setCarpetas] = useState([]);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState('');
  const [modalCarpetaAbierto, setModalCarpetaAbierto] = useState(false);
  const [modalCompetidorAbierto, setModalCompetidorAbierto] = useState(false);

  useEffect(() => {
    let activo = true;

    async function cargar() {
      try {
        const [datosComp, listaCarpetas] = await Promise.all([
          apiRequest(`/competidores/${competidorId}`),
          apiRequest(`/competidores/${competidorId}/carpetas`),
        ]);
        if (activo) {
          setCompetidor(datosComp);
          setCarpetas(listaCarpetas);
        }
      } catch (err) {
        if (err.status === 401) {
          logout();
          return;
        }
        if (activo) {
          setError(err.message || 'No se pudo cargar la ficha del competidor.');
        }
      } finally {
        if (activo) {
          setCargando(false);
        }
      }
    }

    cargar();

    return () => {
      activo = false;
    };
  }, [competidorId, logout]);

  async function actualizarCompetidor(datos) {
    const actualizado = await apiRequest(`/competidores/${competidorId}`, {
      method: 'PUT',
      body: datos,
    });
    setCompetidor(actualizado);
    setModalCompetidorAbierto(false);
  }

  async function eliminarCompetidor() {
    if (!competidor) return;
    const confirmar = window.confirm(
      `¿Eliminar a "${competidor.nombre}"? También se borrarán sus carpetas, notas y archivos adjuntos.`
    );
    if (!confirmar) return;

    setError('');
    try {
      await apiRequest(`/competidores/${competidorId}`, { method: 'DELETE' });
      navigate('/competidores', { replace: true });
    } catch (err) {
      if (err.status === 401) {
        logout();
        return;
      }
      setError(err.message || 'No se pudo eliminar el competidor.');
    }
  }

  async function crearCarpeta(datos) {
    const creada = await apiRequest(`/competidores/${competidorId}/carpetas`, {
      method: 'POST',
      body: datos,
    });
    setCarpetas((prev) => [...prev, creada]);
    setModalCarpetaAbierto(false);
  }

  function abrirCarpeta(carpeta) {
    if (carpeta.tipo === 'FIJA') {
      navigate(`/evolucion?competidorId=${competidorId}`);
      return;
    }
    navigate(`/competidores/${competidorId}/carpetas/${carpeta.id}`);
  }

  if (cargando) {
    return (
      <div className="loading-state">
        <div className="spinner" />
        <span>Cargando ficha...</span>
      </div>
    );
  }

  if (!competidor) {
    return (
      <section>
        <Link to="/competidores" className="back-link">
          ← Volver a competidores
        </Link>
        <div className="alert alert-error">{error || 'Competidor no encontrado.'}</div>
      </section>
    );
  }

  const edad = calcularEdad(competidor.fechaNacimiento);

  return (
    <section>
      <Link to="/competidores" className="back-link">
        ← Volver a competidores
      </Link>

      {error && <div className="alert alert-error notice-bar">{error}</div>}

      <div className="panel-card detail-header-card">
        <div className="detail-info">
          <h1 className="page-title">{competidor.nombre}</h1>
          <div className="detail-chips">
            <span className="info-chip">
              Cinturón: <strong>{competidor.cinturon || 'Sin indicar'}</strong>
            </span>
            <span className="info-chip">
              Categoría: <strong>{competidor.categoria || 'Sin indicar'}</strong>
            </span>
            <span className="info-chip">
              Nacimiento:{' '}
              <strong>
                {formatearFecha(competidor.fechaNacimiento)}
                {edad !== null ? ` (${edad} años)` : ''}
              </strong>
            </span>
          </div>
        </div>

        {esPsicologa && (
          <div className="inline-actions">
            <button
              type="button"
              className="btn btn-outline btn-sm"
              onClick={() => setModalCompetidorAbierto(true)}
            >
              Editar ficha
            </button>
            <button
              type="button"
              className="btn btn-danger-ghost btn-sm"
              onClick={eliminarCompetidor}
            >
              Eliminar
            </button>
          </div>
        )}
      </div>

      <div className="section-bar">
        <h2 className="section-title">Carpetas del competidor</h2>
        {esPsicologa && (
          <button
            type="button"
            className="btn btn-primary btn-sm"
            onClick={() => setModalCarpetaAbierto(true)}
          >
            + Nueva carpeta
          </button>
        )}
      </div>

      <div className="folder-grid">
        {carpetas.map((carpeta) => (
          <button
            key={carpeta.id}
            type="button"
            className="folder-card"
            onClick={() => abrirCarpeta(carpeta)}
          >
            <div className="folder-icon">
              <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
                <path d="M22 19a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h5l2 3h9a2 2 0 0 1 2 2z" />
              </svg>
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
      </div>

      {modalCarpetaAbierto && (
        <CarpetaModal
          onGuardar={crearCarpeta}
          onCerrar={() => setModalCarpetaAbierto(false)}
        />
      )}

      {modalCompetidorAbierto && (
        <CompetidorModal
          competidorInicial={competidor}
          onGuardar={actualizarCompetidor}
          onCerrar={() => setModalCompetidorAbierto(false)}
        />
      )}
    </section>
  );
}