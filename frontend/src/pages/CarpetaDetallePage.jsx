import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { CarpetaModal } from '../components/CarpetaModal.jsx';
import { useAuth } from '../context/useAuth.js';
import { apiDownload, apiRequest } from '../services/api.js';
import { formatearFechaHora, formatearTamano } from '../utils/format.js';

const EXTENSIONES_ACEPTADAS =
  '.pdf,.doc,.docx,.odt,.txt,.png,.jpg,.jpeg,.webp,.xls,.xlsx';

export function CarpetaDetallePage() {
  const { carpetaId, competidorId } = useParams();
  const { esPsicologa, logout } = useAuth();
  const navigate = useNavigate();

  const [carpeta, setCarpeta] = useState(null);
  const [competidor, setCompetidor] = useState(null);
  const [entradas, setEntradas] = useState([]);
  const [cargando, setCargando] = useState(true);
  const [noDisponible, setNoDisponible] = useState(false);
  const [error, setError] = useState('');

  const [modalCarpetaAbierto, setModalCarpetaAbierto] = useState(false);
  const [formNotaAbierto, setFormNotaAbierto] = useState(false);
  const [notaEditando, setNotaEditando] = useState(null);
  const [tituloNota, setTituloNota] = useState('');
  const [contenidoNota, setContenidoNota] = useState('');
  const [guardandoNota, setGuardandoNota] = useState(false);

  const [subiendoEnId, setSubiendoEnId] = useState(null);
  const [descargandoId, setDescargandoId] = useState(null);

  const rutaVolver = competidorId ? `/competidores/${competidorId}` : '/';

  useEffect(() => {
    let activo = true;

    async function cargar() {
      try {
        const idNum = Number(carpetaId);
        const listaCarpetasPromise = competidorId
          ? apiRequest(`/competidores/${competidorId}/carpetas`)
          : apiRequest('/carpetas/principales');
        const competidorPromise = competidorId
          ? apiRequest(`/competidores/${competidorId}`)
          : Promise.resolve(null);

        const [listaCarpetas, datosComp, listaEntradas] = await Promise.all([
          listaCarpetasPromise,
          competidorPromise,
          apiRequest(`/carpetas/${idNum}/contenido`),
        ]);

        if (!activo) return;
        const actual = listaCarpetas.find((item) => item.id === idNum) || null;
        if (!actual) {
          setNoDisponible(true);
          return;
        }
        setCarpeta(actual);
        setCompetidor(datosComp);
        setEntradas(listaEntradas);
      } catch (err) {
        if (err.status === 401) {
          logout();
          return;
        }
        if (!activo) return;
        if (err.status === 403 || err.status === 404) {
          setNoDisponible(true);
        } else {
          setError(err.message || 'No se pudo cargar el contenido de la carpeta.');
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
  }, [carpetaId, competidorId, logout]);

  async function editarCarpeta(datos) {
    const actualizada = await apiRequest(`/carpetas/${carpetaId}`, {
      method: 'PUT',
      body: datos,
    });
    setCarpeta(actualizada);
    setModalCarpetaAbierto(false);
  }

  async function eliminarCarpeta() {
    if (!carpeta) return;
    const confirmar = window.confirm(
      `¿Eliminar la carpeta "${carpeta.nombre}" junto con todas sus notas y archivos adjuntos?`
    );
    if (!confirmar) return;

    setError('');
    try {
      await apiRequest(`/carpetas/${carpetaId}`, { method: 'DELETE' });
      navigate(rutaVolver, { replace: true });
    } catch (err) {
      if (err.status === 401) {
        logout();
        return;
      }
      setError(err.message || 'No se pudo eliminar la carpeta.');
    }
  }

  function abrirNuevaNota() {
    setNotaEditando(null);
    setTituloNota('');
    setContenidoNota('');
    setFormNotaAbierto(true);
    setError('');
  }

  function abrirEdicionNota(nota) {
    setNotaEditando(nota);
    setTituloNota(nota.titulo || '');
    setContenidoNota(nota.contenido || '');
    setFormNotaAbierto(true);
    setError('');
  }

  function cerrarFormNota() {
    setFormNotaAbierto(false);
    setNotaEditando(null);
    setTituloNota('');
    setContenidoNota('');
  }

  async function guardarNota(event) {
    event.preventDefault();
    setError('');

    if (!tituloNota.trim()) {
      setError('El título de la nota es obligatorio.');
      return;
    }

    setGuardandoNota(true);
    try {
      const payload = {
        titulo: tituloNota.trim(),
        contenido: contenidoNota,
      };

      if (notaEditando) {
        const actualizada = await apiRequest(
          `/carpetas/contenido/${notaEditando.id}`,
          {
            method: 'PUT',
            body: payload,
          }
        );
        setEntradas((prev) =>
          prev.map((item) => (item.id === actualizada.id ? actualizada : item))
        );
      } else {
        const creada = await apiRequest(`/carpetas/${carpetaId}/contenido`, {
          method: 'POST',
          body: payload,
        });
        setEntradas((prev) => [creada, ...prev]);
      }

      cerrarFormNota();
    } catch (err) {
      if (err.status === 401) {
        logout();
        return;
      }
      setError(err.message || 'No se pudo guardar la nota.');
    } finally {
      setGuardandoNota(false);
    }
  }

  async function eliminarNota(nota) {
    const confirmar = window.confirm(
      `¿Eliminar la nota "${nota.titulo}" y todos sus archivos adjuntos?`
    );
    if (!confirmar) return;

    setError('');
    try {
      await apiRequest(`/carpetas/contenido/${nota.id}`, { method: 'DELETE' });
      setEntradas((prev) => prev.filter((item) => item.id !== nota.id));
    } catch (err) {
      if (err.status === 401) {
        logout();
        return;
      }
      setError(err.message || 'No se pudo eliminar la nota.');
    }
  }

  async function subirArchivo(idContenido, event) {
    const archivo = event.target.files?.[0];
    event.target.value = '';
    if (!archivo) return;

    setError('');
    setSubiendoEnId(idContenido);
    try {
      const formData = new FormData();
      formData.append('archivo', archivo);
      const nuevoDoc = await apiRequest(
        `/carpetas/contenido/${idContenido}/documentos`,
        {
          method: 'POST',
          body: formData,
        }
      );
      setEntradas((prev) =>
        prev.map((item) =>
          item.id === idContenido
            ? { ...item, documentos: [nuevoDoc, ...(item.documentos || [])] }
            : item
        )
      );
    } catch (err) {
      if (err.status === 401) {
        logout();
        return;
      }
      setError(err.message || 'No se pudo subir el archivo.');
    } finally {
      setSubiendoEnId(null);
    }
  }

  async function descargarArchivo(doc) {
    setError('');
    setDescargandoId(doc.id);
    try {
      await apiDownload(
        `/carpetas/documentos/${doc.id}/descargar`,
        doc.nombreOriginal
      );
    } catch (err) {
      if (err.status === 401) {
        logout();
        return;
      }
      setError(err.message || 'No se pudo descargar el archivo.');
    } finally {
      setDescargandoId(null);
    }
  }

  async function eliminarArchivo(idContenido, doc) {
    const confirmar = window.confirm(`¿Eliminar el archivo "${doc.nombreOriginal}"?`);
    if (!confirmar) return;

    setError('');
    try {
      await apiRequest(`/carpetas/documentos/${doc.id}`, { method: 'DELETE' });
      setEntradas((prev) =>
        prev.map((item) =>
          item.id === idContenido
            ? {
                ...item,
                documentos: (item.documentos || []).filter((d) => d.id !== doc.id),
              }
            : item
        )
      );
    } catch (err) {
      if (err.status === 401) {
        logout();
        return;
      }
      setError(err.message || 'No se pudo eliminar el archivo.');
    }
  }

  if (cargando) {
    return (
      <div className="loading-state">
        <div className="spinner" />
        <span>Cargando carpeta...</span>
      </div>
    );
  }

  if (noDisponible || !carpeta) {
    return (
      <section>
        <Link to={rutaVolver} className="back-link">
          ← Volver
        </Link>
        <div className="empty-state">Este apartado no está disponible.</div>
      </section>
    );
  }

  return (
    <section>
      <Link to={rutaVolver} className="back-link">
        ← {competidor ? `Volver a ${competidor.nombre}` : 'Volver al menú principal'}
      </Link>

      <div className="page-header page-header-wrap">
        <div>
          <h1 className="page-title">{carpeta.nombre}</h1>
          {esPsicologa && (
            <div className="folder-meta" style={{ marginTop: 6 }}>
              <span
                className={carpeta.visibleMaestro ? 'dot-shared' : 'dot-private'}
              />
              <span>
                {carpeta.visibleMaestro ? 'Visible para maestros' : 'Solo psicóloga'}
              </span>
            </div>
          )}
        </div>

        {esPsicologa && (
          <div className="inline-actions">
            <button
              type="button"
              className="btn btn-primary btn-sm"
              onClick={abrirNuevaNota}
            >
              + Nueva nota
            </button>
            <button
              type="button"
              className="btn btn-outline btn-sm"
              onClick={() => setModalCarpetaAbierto(true)}
            >
              Editar carpeta
            </button>
            <button
              type="button"
              className="btn btn-danger-ghost btn-sm"
              onClick={eliminarCarpeta}
            >
              Eliminar carpeta
            </button>
          </div>
        )}
      </div>

      {error && <div className="alert alert-error notice-bar">{error}</div>}

      {esPsicologa && formNotaAbierto && (
        <div className="panel-card note-editor-card">
          <h2 className="section-title" style={{ marginBottom: 14 }}>
            {notaEditando ? 'Editar nota' : 'Nueva nota'}
          </h2>
          <form className="form-stack" onSubmit={guardarNota}>
            <div className="field">
              <label htmlFor="nota-titulo">Título</label>
              <input
                id="nota-titulo"
                type="text"
                className="input"
                placeholder="Ej. Entrevista inicial"
                value={tituloNota}
                onChange={(e) => setTituloNota(e.target.value)}
                autoFocus
              />
            </div>

            <div className="field">
              <label htmlFor="nota-contenido">Contenido</label>
              <textarea
                id="nota-contenido"
                className="input textarea"
                rows={6}
                placeholder="Escribe aquí la información..."
                value={contenidoNota}
                onChange={(e) => setContenidoNota(e.target.value)}
              />
            </div>

            <div className="modal-actions">
              <button
                type="button"
                className="btn btn-outline"
                onClick={cerrarFormNota}
                disabled={guardandoNota}
              >
                Cancelar
              </button>
              <button
                type="submit"
                className="btn btn-primary"
                disabled={guardandoNota}
              >
                {guardandoNota ? 'Guardando...' : 'Guardar nota'}
              </button>
            </div>
          </form>
        </div>
      )}

      {entradas.length === 0 ? (
        <div className="empty-state">
          Todavía no hay notas ni documentos en esta carpeta.
        </div>
      ) : (
        <div className="notes-list">
          {entradas.map((nota) => (
            <article key={nota.id} className="panel-card note-card">
              <div className="note-header">
                <div>
                  <h3 className="note-title">{nota.titulo}</h3>
                  <p className="note-meta">
                    {nota.autorNombre ? `${nota.autorNombre} · ` : ''}
                    Actualizado: {formatearFechaHora(nota.fechaActualizacion)}
                  </p>
                </div>

                {esPsicologa && (
                  <div className="inline-actions">
                    <button
                      type="button"
                      className="btn btn-outline btn-sm"
                      onClick={() => abrirEdicionNota(nota)}
                    >
                      Editar
                    </button>
                    <button
                      type="button"
                      className="btn btn-danger-ghost btn-sm"
                      onClick={() => eliminarNota(nota)}
                    >
                      Eliminar
                    </button>
                  </div>
                )}
              </div>

              {nota.contenido && <p className="note-body">{nota.contenido}</p>}

              <div className="attachments-section">
                <div className="attachments-header">
                  <span className="attachments-title">
                    Archivos adjuntos ({nota.documentos?.length || 0})
                  </span>

                  {esPsicologa && (
                    <label className="btn btn-outline btn-sm file-upload-label">
                      {subiendoEnId === nota.id ? 'Subiendo...' : '+ Adjuntar archivo'}
                      <input
                        type="file"
                        className="sr-only"
                        accept={EXTENSIONES_ACEPTADAS}
                        disabled={subiendoEnId === nota.id}
                        onChange={(e) => subirArchivo(nota.id, e)}
                      />
                    </label>
                  )}
                </div>

                {nota.documentos && nota.documentos.length > 0 && (
                  <ul className="attachments-list">
                    {nota.documentos.map((doc) => (
                      <li key={doc.id} className="attachment-item">
                        <div className="attachment-info">
                          <span className="attachment-name">{doc.nombreOriginal}</span>
                          <span className="attachment-meta">
                            {formatearTamano(doc.tamanoBytes)} ·{' '}
                            {formatearFechaHora(doc.fechaSubida)}
                          </span>
                        </div>

                        <div className="inline-actions">
                          <button
                            type="button"
                            className="btn btn-outline btn-sm"
                            disabled={descargandoId === doc.id}
                            onClick={() => descargarArchivo(doc)}
                          >
                            {descargandoId === doc.id ? 'Descargando...' : 'Descargar'}
                          </button>
                          {esPsicologa && (
                            <button
                              type="button"
                              className="btn btn-danger-ghost btn-sm"
                              onClick={() => eliminarArchivo(nota.id, doc)}
                            >
                              Quitar
                            </button>
                          )}
                        </div>
                      </li>
                    ))}
                  </ul>
                )}
              </div>
            </article>
          ))}
        </div>
      )}

      {modalCarpetaAbierto && (
        <CarpetaModal
          carpetaInicial={carpeta}
          onGuardar={editarCarpeta}
          onCerrar={() => setModalCarpetaAbierto(false)}
        />
      )}
    </section>
  );
}