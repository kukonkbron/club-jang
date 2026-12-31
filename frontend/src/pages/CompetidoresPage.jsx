import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { CompetidorModal } from '../components/CompetidorModal.jsx';
import { useAuth } from '../context/useAuth.js';
import { apiRequest } from '../services/api.js';
import { calcularEdad, formatearFecha } from '../utils/format.js';

export function CompetidoresPage() {
  const { esPsicologa, logout } = useAuth();
  const navigate = useNavigate();

  const [competidores, setCompetidores] = useState([]);
  const [busqueda, setBusqueda] = useState('');
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState('');
  const [modalAbierto, setModalAbierto] = useState(false);
  const [editando, setEditando] = useState(null);

  useEffect(() => {
    let activo = true;

    async function cargar() {
      try {
        const data = await apiRequest('/competidores');
        if (activo) {
          setCompetidores(data);
        }
      } catch (err) {
        if (err.status === 401) {
          logout();
          return;
        }
        if (activo) {
          setError(err.message || 'No se pudieron cargar los competidores.');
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
  }, [logout]);

  async function guardarCompetidor(datos) {
    if (editando) {
      const actualizado = await apiRequest(`/competidores/${editando.id}`, {
        method: 'PUT',
        body: datos,
      });
      setCompetidores((prev) =>
        prev.map((item) => (item.id === actualizado.id ? actualizado : item))
      );
    } else {
      const creado = await apiRequest('/competidores', {
        method: 'POST',
        body: datos,
      });
      setCompetidores((prev) => [...prev, creado]);
    }
    setModalAbierto(false);
    setEditando(null);
  }

  async function eliminarCompetidor(event, comp) {
    event.stopPropagation();
    const confirmar = window.confirm(
      `¿Eliminar a "${comp.nombre}"? También se borrarán sus carpetas, notas y archivos adjuntos.`
    );
    if (!confirmar) return;

    setError('');
    try {
      await apiRequest(`/competidores/${comp.id}`, { method: 'DELETE' });
      setCompetidores((prev) => prev.filter((item) => item.id !== comp.id));
    } catch (err) {
      if (err.status === 401) {
        logout();
        return;
      }
      setError(err.message || 'No se pudo eliminar el competidor.');
    }
  }

  function abrirEdicion(event, comp) {
    event.stopPropagation();
    setEditando(comp);
    setModalAbierto(true);
  }

  const termino = busqueda.trim().toLowerCase();
  const filtrados = competidores.filter((comp) => {
    if (!termino) return true;
    return [comp.nombre, comp.cinturon, comp.categoria]
      .filter(Boolean)
      .some((campo) => campo.toLowerCase().includes(termino));
  });

  return (
    <section>
      <Link to="/" className="back-link">
        ← Volver al menú principal
      </Link>

      <div className="page-header">
        <div>
          <h1 className="page-title">Competidores</h1>
          <p className="page-subtitle">
            {esPsicologa
              ? 'Gestiona las fichas y carpetas de cada deportista.'
              : 'Consulta de fichas y carpetas disponibles.'}
          </p>
        </div>

        {esPsicologa && (
          <button
            type="button"
            className="btn btn-primary"
            onClick={() => {
              setEditando(null);
              setModalAbierto(true);
            }}
          >
            + Nuevo competidor
          </button>
        )}
      </div>

      {error && <div className="alert alert-error notice-bar">{error}</div>}

      <div className="toolbar">
        <input
          type="search"
          className="input search-input"
          placeholder="Buscar por nombre, cinturón o categoría..."
          value={busqueda}
          onChange={(e) => setBusqueda(e.target.value)}
        />
      </div>

      {cargando ? (
        <div className="loading-state">
          <div className="spinner" />
          <span>Cargando competidores...</span>
        </div>
      ) : filtrados.length === 0 ? (
        <div className="empty-state">
          {termino
            ? 'No hay competidores que coincidan con la búsqueda.'
            : 'Todavía no hay competidores registrados.'}
        </div>
      ) : (
        <div className="panel-card table-wrapper">
          <table className="data-table">
            <thead>
              <tr>
                <th>Nombre</th>
                <th>Cinturón</th>
                <th>Categoría</th>
                <th>Fecha de nacimiento</th>
                {esPsicologa && <th className="col-actions">Acciones</th>}
              </tr>
            </thead>
            <tbody>
              {filtrados.map((comp) => {
                const edad = calcularEdad(comp.fechaNacimiento);
                return (
                  <tr
                    key={comp.id}
                    className="row-clickable"
                    onClick={() => navigate(`/competidores/${comp.id}`)}
                  >
                    <td className="cell-strong">{comp.nombre}</td>
                    <td>{comp.cinturon || '—'}</td>
                    <td>{comp.categoria || '—'}</td>
                    <td>
                      {formatearFecha(comp.fechaNacimiento)}
                      {edad !== null ? ` (${edad} años)` : ''}
                    </td>
                    {esPsicologa && (
                      <td className="col-actions">
                        <div className="inline-actions">
                          <button
                            type="button"
                            className="btn btn-outline btn-sm"
                            onClick={(e) => abrirEdicion(e, comp)}
                          >
                            Editar
                          </button>
                          <button
                            type="button"
                            className="btn btn-danger-ghost btn-sm"
                            onClick={(e) => eliminarCompetidor(e, comp)}
                          >
                            Eliminar
                          </button>
                        </div>
                      </td>
                    )}
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      )}

      {modalAbierto && (
        <CompetidorModal
          competidorInicial={editando}
          onGuardar={guardarCompetidor}
          onCerrar={() => {
            setModalAbierto(false);
            setEditando(null);
          }}
        />
      )}
    </section>
  );
}