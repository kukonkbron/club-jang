import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/useAuth.js';
import { apiRequest } from '../services/api.js';
import { ConfirmModal } from '../components/ConfirmModal.jsx';
import { Toast } from '../components/Toast.jsx';

function IntervencionModal({ intervencionInicial, onGuardar, onCerrar }) {
  const [nombre, setNombre] = useState(intervencionInicial?.nombre || '');
  const [baseCientifica, setBaseCientifica] = useState(
    intervencionInicial?.baseCientifica || ''
  );
  const [dirigidoA, setDirigidoA] = useState(intervencionInicial?.dirigidoA || '');
  const [comoRealizar, setComoRealizar] = useState(
    intervencionInicial?.comoRealizar || ''
  );
  const [materiales, setMateriales] = useState(intervencionInicial?.materiales || '');
  const [modificaciones, setModificaciones] = useState(
    intervencionInicial?.modificaciones || ''
  );
  const [visibleMaestro, setVisibleMaestro] = useState(
    Boolean(intervencionInicial?.visibleMaestro)
  );
  const [error, setError] = useState('');
  const [guardando, setGuardando] = useState(false);

  async function manejarSubmit(event) {
    event.preventDefault();
    setError('');

    if (!nombre.trim()) {
      setError('El nombre de la intervención es obligatorio.');
      return;
    }

    setGuardando(true);
    try {
      await onGuardar({
        nombre: nombre.trim(),
        baseCientifica: baseCientifica.trim() || null,
        dirigidoA: dirigidoA.trim() || null,
        comoRealizar: comoRealizar.trim() || null,
        materiales: materiales.trim() || null,
        modificaciones: modificaciones.trim() || null,
        visibleMaestro,
      });
    } catch (err) {
      setError(err.message || 'No se pudo guardar la intervención.');
      setGuardando(false);
    }
  }

  return (
    <div
      className="modal-backdrop"
      onClick={() => {
        if (!guardando) onCerrar();
      }}
    >
      <div
        className="modal-card modal-card-wide"
        onClick={(e) => e.stopPropagation()}
      >
        <h2 className="modal-title">
          {intervencionInicial ? 'Editar intervención' : 'Nueva intervención'}
        </h2>

        <form className="form-stack" onSubmit={manejarSubmit}>
          {error && <div className="alert alert-error">{error}</div>}

          <div className="field">
            <label htmlFor="int-nombre">Nombre de la intervención</label>
            <input
              id="int-nombre"
              type="text"
              className="input"
              placeholder="Ej. Respiración diafragmática pre-combate"
              value={nombre}
              onChange={(e) => setNombre(e.target.value)}
              autoFocus
            />
          </div>

          <div className="field">
            <label htmlFor="int-base">Base científica</label>
            <textarea
              id="int-base"
              rows={3}
              className="input textarea-field"
              value={baseCientifica}
              onChange={(e) => setBaseCientifica(e.target.value)}
            />
          </div>

          <div className="field">
            <label htmlFor="int-dirigido">Dirigido a</label>
            <textarea
              id="int-dirigido"
              rows={2}
              className="input textarea-field"
              value={dirigidoA}
              onChange={(e) => setDirigidoA(e.target.value)}
            />
          </div>

          <div className="field">
            <label htmlFor="int-como">Cómo realizar</label>
            <textarea
              id="int-como"
              rows={4}
              className="input textarea-field"
              value={comoRealizar}
              onChange={(e) => setComoRealizar(e.target.value)}
            />
          </div>

          <div className="field">
            <label htmlFor="int-materiales">Materiales (solo psicóloga)</label>
            <textarea
              id="int-materiales"
              rows={2}
              className="input textarea-field"
              value={materiales}
              onChange={(e) => setMateriales(e.target.value)}
            />
          </div>

          <div className="field">
            <label htmlFor="int-modificaciones">
              Modificaciones (solo psicóloga)
            </label>
            <textarea
              id="int-modificaciones"
              rows={2}
              className="input textarea-field"
              value={modificaciones}
              onChange={(e) => setModificaciones(e.target.value)}
            />
          </div>

          <label className="checkbox-row" htmlFor="int-visible">
            <input
              id="int-visible"
              type="checkbox"
              checked={visibleMaestro}
              onChange={(e) => setVisibleMaestro(e.target.checked)}
            />
            <span>Visible para el maestro</span>
          </label>

          <div className="modal-actions">
            <button
              type="button"
              className="btn btn-outline"
              onClick={onCerrar}
              disabled={guardando}
            >
              Cancelar
            </button>
            <button type="submit" className="btn btn-primary" disabled={guardando}>
              {guardando ? 'Guardando...' : 'Guardar intervención'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}

function BloqueCampo({ titulo, valor, soloPsicologa }) {
  return (
    <div className={`detail-block ${soloPsicologa ? 'detail-block-private' : ''}`}>
      <div className="detail-block-header">
        <h3>{titulo}</h3>
        {soloPsicologa && (
          <span className="status-badge badge-local">Solo psicóloga</span>
        )}
      </div>
      <p className={valor ? 'detail-block-text' : 'note-meta'}>
        {valor || 'Sin especificar.'}
      </p>
    </div>
  );
}

export function IntervencionesPage() {
  const auth = useAuth();
  const { logout } = auth;
  const esPsicologa =
    typeof auth.esPsicologa === 'boolean'
      ? auth.esPsicologa
      : String(auth.usuario?.rol ?? auth.user?.rol ?? '')
          .toUpperCase()
          .includes('PSICOLOGA');

  const [intervenciones, setIntervenciones] = useState([]);
  const [seleccionadaId, setSeleccionadaId] = useState(null);
  const [detalle, setDetalle] = useState(null);
  const [busqueda, setBusqueda] = useState('');

  const [cargandoLista, setCargandoLista] = useState(true);
  const [cargandoDetalle, setCargandoDetalle] = useState(false);
  const [error, setError] = useState('');
  const [errorDetalle, setErrorDetalle] = useState('');

  const [modalAbierto, setModalAbierto] = useState(false);
  const [editando, setEditando] = useState(null);
  const [pendienteEliminar, setPendienteEliminar] = useState(null);
  const [eliminando, setEliminando] = useState(false);
  const [toast, setToast] = useState(null);

  useEffect(() => {
    let activo = true;

    async function cargarLista() {
      try {
        const lista = await apiRequest('/intervenciones');
        if (!activo) return;
        setIntervenciones(lista);
        setSeleccionadaId((actual) =>
          actual && lista.some((item) => item.id === actual)
            ? actual
            : lista[0]?.id ?? null
        );
      } catch (err) {
        if (err.status === 401) {
          logout();
          return;
        }
        if (activo) {
          setError(err.message || 'No se pudieron cargar las intervenciones.');
        }
      } finally {
        if (activo) {
          setCargandoLista(false);
        }
      }
    }

    cargarLista();

    return () => {
      activo = false;
    };
  }, [logout]);

  useEffect(() => {
    if (seleccionadaId === null) {
      setDetalle(null);
      setErrorDetalle('');
      return;
    }

    let activo = true;
    setCargandoDetalle(true);
    setErrorDetalle('');

    async function cargarDetalle() {
      try {
        const data = await apiRequest(`/intervenciones/${seleccionadaId}`);
        if (!activo) return;
        setDetalle(data);
      } catch (err) {
        if (err.status === 401) {
          logout();
          return;
        }
        if (activo) {
          setDetalle(null);
          setErrorDetalle(
            err.status === 403
              ? err.message || 'No tienes permiso para ver esta intervención.'
              : err.message || 'No se pudo cargar el detalle de la intervención.'
          );
        }
      } finally {
        if (activo) {
          setCargandoDetalle(false);
        }
      }
    }

    cargarDetalle();

    return () => {
      activo = false;
    };
  }, [seleccionadaId, logout]);

  async function guardarIntervencion(datos) {
    if (editando) {
      const actualizada = await apiRequest(`/intervenciones/${editando.id}`, {
        method: 'PUT',
        body: datos,
      });
      const resumen = {
        id: actualizada.id,
        nombre: actualizada.nombre,
        visibleMaestro: actualizada.visibleMaestro,
      };
      setIntervenciones((prev) =>
        prev
          .map((item) => (item.id === resumen.id ? resumen : item))
          .sort((a, b) => a.nombre.localeCompare(b.nombre, 'es'))
      );
      setDetalle(actualizada);
      setSeleccionadaId(actualizada.id);
    } else {
      const creada = await apiRequest('/intervenciones', {
        method: 'POST',
        body: datos,
      });
      const resumen = {
        id: creada.id,
        nombre: creada.nombre,
        visibleMaestro: creada.visibleMaestro,
      };
      setIntervenciones((prev) =>
        [...prev, resumen].sort((a, b) => a.nombre.localeCompare(b.nombre, 'es'))
      );
      setDetalle(creada);
      setSeleccionadaId(creada.id);
    }

    setModalAbierto(false);
    setEditando(null);
  }

  function eliminarIntervencion(item) {
  setPendienteEliminar(item);
}

async function confirmarEliminacion() {
  if (!pendienteEliminar) return;

  setError('');
  setEliminando(true);
  try {
    await apiRequest(`/intervenciones/${pendienteEliminar.id}`, { method: 'DELETE' });
    const restantes = intervenciones.filter((i) => i.id !== pendienteEliminar.id);
    setIntervenciones(restantes);
    setSeleccionadaId(restantes[0]?.id ?? null);
    if (restantes.length === 0) {
      setDetalle(null);
    }
    setPendienteEliminar(null);
    setToast({ tipo: 'ok', texto: 'Intervención eliminada correctamente.' });
  } catch (err) {
    if (err.status === 401) {
      logout();
      return;
    }
    setPendienteEliminar(null);
    setError(err.message || 'No se pudo eliminar la intervención.');
  } finally {
    setEliminando(false);
  }
}

  const filtradas = intervenciones.filter((item) =>
    item.nombre.toLowerCase().includes(busqueda.trim().toLowerCase())
  );

  return (
    <section>
      <Link to="/" className="back-link">
        ← Volver al menú principal
      </Link>

      <div className="page-header page-header-wrap">
        <div>
          <h1 className="page-title">Intervenciones</h1>
          <p className="page-subtitle">
            {esPsicologa
              ? 'Gestiona las carpetas de talleres y decide cuáles son visibles para el maestro.'
              : 'Consulta las pautas y talleres habilitados para trabajar con el equipo.'}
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
            + Nueva intervención
          </button>
        )}
      </div>

      {error && <div className="alert alert-error notice-bar">{error}</div>}

      {cargandoLista ? (
        <div className="loading-state">
          <div className="spinner" />
          <span>Cargando intervenciones...</span>
        </div>
      ) : intervenciones.length === 0 ? (
        <div className="empty-state">
          {esPsicologa
            ? 'Todavía no hay intervenciones registradas. Crea la primera con "+ Nueva intervención".'
            : 'No hay intervenciones visibles disponibles por ahora.'}
        </div>
      ) : (
        <div className="intervenciones-layout">
          <aside className="panel-card intervenciones-sidebar">
            <div className="field">
              <label htmlFor="buscar-intervencion">Buscar carpeta</label>
              <input
                id="buscar-intervencion"
                type="text"
                className="input"
                placeholder="Filtrar por nombre..."
                value={busqueda}
                onChange={(e) => setBusqueda(e.target.value)}
              />
            </div>

            {filtradas.length === 0 ? (
              <p className="note-meta">Sin coincidencias.</p>
            ) : (
              <div className="intervenciones-list">
                {filtradas.map((item) => (
                  <button
                    key={item.id}
                    type="button"
                    className={`intervencion-card ${
                      item.id === seleccionadaId ? 'is-active' : ''
                    }`}
                    onClick={() => setSeleccionadaId(item.id)}
                  >
                    <span className="intervencion-card-title">{item.nombre}</span>
                    {esPsicologa && (
                      <span
                        className={`status-badge ${
                          item.visibleMaestro ? 'badge-synced' : 'badge-local'
                        }`}
                      >
                        {item.visibleMaestro ? 'Visible' : 'Privada'}
                      </span>
                    )}
                  </button>
                ))}
              </div>
            )}
          </aside>

          <div className="panel-card intervencion-detail">
            {errorDetalle ? (
              <div className="alert alert-error">{errorDetalle}</div>
            ) : cargandoDetalle && detalle?.id !== seleccionadaId ? (
              <div className="loading-state">
                <div className="spinner" />
                <span>Cargando ficha...</span>
              </div>
            ) : !detalle ? (
              <div className="empty-state">
                Selecciona una intervención para ver su contenido.
              </div>
            ) : (
              <>
                <div className="detail-top-row">
                  <div>
                    <div className="gcal-title-row">
                      <h2 className="detail-title">{detalle.nombre}</h2>
                      {esPsicologa && (
                        <span
                          className={`status-badge ${
                            detalle.visibleMaestro ? 'badge-synced' : 'badge-local'
                          }`}
                        >
                          {detalle.visibleMaestro
                            ? 'Visible para maestro'
                            : 'Solo psicóloga'}
                        </span>
                      )}
                    </div>
                    {esPsicologa && detalle.autorNombre && (
                      <p className="note-meta">Creada por {detalle.autorNombre}</p>
                    )}
                  </div>

                  {esPsicologa && (
                    <div className="inline-actions">
                      <button
                        type="button"
                        className="btn btn-outline btn-sm"
                        onClick={() => {
                          setEditando(detalle);
                          setModalAbierto(true);
                        }}
                      >
                        Editar
                      </button>
                      <button
                        type="button"
                        className="btn btn-danger-ghost btn-sm"
                        onClick={() => eliminarIntervencion(detalle)}
                      >
                        Eliminar
                      </button>
                    </div>
                  )}
                </div>

                <div className="detail-blocks-grid">
                  <BloqueCampo
                    titulo="Base científica"
                    valor={detalle.baseCientifica}
                  />
                  <BloqueCampo titulo="Dirigido a" valor={detalle.dirigidoA} />
                  <BloqueCampo
                    titulo="Cómo realizar"
                    valor={detalle.comoRealizar}
                  />
                  {esPsicologa && (
                    <>
                      <BloqueCampo
                        titulo="Materiales"
                        valor={detalle.materiales}
                        soloPsicologa
                      />
                      <BloqueCampo
                        titulo="Modificaciones"
                        valor={detalle.modificaciones}
                        soloPsicologa
                      />
                    </>
                  )}
                </div>
              </>
            )}
          </div>
        </div>
      )}

      {modalAbierto && (
        <IntervencionModal
          intervencionInicial={editando}
          onGuardar={guardarIntervencion}
          onCerrar={() => {
            setModalAbierto(false);
            setEditando(null);
          }}
        />
      )}
      <ConfirmModal
        abierto={Boolean(pendienteEliminar)}
        titulo="Eliminar intervención"
        mensaje={`¿Eliminar la intervención "${pendienteEliminar?.nombre || ''}"? Esta acción no se puede deshacer.`}
        cargando={eliminando}
        onConfirmar={confirmarEliminacion}
        onCerrar={() => setPendienteEliminar(null)}
      />

      <Toast aviso={toast} onCerrar={() => setToast(null)} />
    </section>
  );
}