import { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { useAuth } from '../context/useAuth.js';
import { apiRequest } from '../services/api.js';
import { ConfirmModal } from '../components/ConfirmModal.jsx';
import { Toast } from '../components/Toast.jsx';

function fechaHoyInput() {
  const hoy = new Date();
  const anio = hoy.getFullYear();
  const mes = String(hoy.getMonth() + 1).padStart(2, '0');
  const dia = String(hoy.getDate()).padStart(2, '0');
  return `${anio}-${mes}-${dia}`;
}

function formatearFechaCorta(valor) {
  if (!valor) return '—';
  const partes = String(valor).slice(0, 10).split('-');
  if (partes.length !== 3) return String(valor);
  return `${partes[2]}/${partes[1]}/${partes[0]}`;
}

function calcularResumen(evoluciones) {
  const lista = Array.isArray(evoluciones) ? evoluciones : [];
  const hayRegistros = lista.length > 0;
  return {
    totalRegistros: lista.length,
    todasEntrevistasVerificadas:
      hayRegistros && lista.every((item) => Boolean(item.entrevistasVerificado)),
    todasIntervencionesVerificadas:
      hayRegistros && lista.every((item) => Boolean(item.intervencionVerificada)),
    todosResultadosVerificados:
      hayRegistros && lista.every((item) => Boolean(item.resultadoVerificado)),
    evoluciones: lista,
  };
}

function normalizarResumen(data) {
  if (Array.isArray(data)) {
    return calcularResumen(data);
  }
  const lista = Array.isArray(data?.evoluciones) ? data.evoluciones : [];
  return {
    totalRegistros:
      typeof data?.totalRegistros === 'number' ? data.totalRegistros : lista.length,
    todasEntrevistasVerificadas: Boolean(data?.todasEntrevistasVerificadas),
    todasIntervencionesVerificadas: Boolean(data?.todasIntervencionesVerificadas),
    todosResultadosVerificados: Boolean(data?.todosResultadosVerificados),
    evoluciones: lista,
  };
}

function ordenarEvoluciones(lista) {
  return [...lista].sort((a, b) => {
    const porFecha = String(b.fecha || '').localeCompare(String(a.fecha || ''));
    if (porFecha !== 0) return porFecha;
    return (b.id || 0) - (a.id || 0);
  });
}

function EvolucionModal({
  evolucionInicial,
  competidorPorDefecto,
  competidores,
  intervenciones,
  onGuardar,
  onCerrar,
}) {
  const [competidorId, setCompetidorId] = useState(
    evolucionInicial?.competidorId
      ? String(evolucionInicial.competidorId)
      : competidorPorDefecto || ''
  );
  const [intervencionId, setIntervencionId] = useState(
    evolucionInicial?.intervencionId ? String(evolucionInicial.intervencionId) : ''
  );
  const [fecha, setFecha] = useState(
    evolucionInicial?.fecha ? String(evolucionInicial.fecha).slice(0, 10) : fechaHoyInput()
  );
  const [entrevistas, setEntrevistas] = useState(evolucionInicial?.entrevistas || '');
  const [intervencionRealizada, setIntervencionRealizada] = useState(
    evolucionInicial?.intervencionRealizada || ''
  );
  const [resultado, setResultado] = useState(evolucionInicial?.resultado || '');
  const [evolucion, setEvolucion] = useState(evolucionInicial?.evolucion || '');
  const [dificultades, setDificultades] = useState(evolucionInicial?.dificultades || '');
  const [entrevistasVerificado, setEntrevistasVerificado] = useState(
    Boolean(evolucionInicial?.entrevistasVerificado)
  );
  const [intervencionVerificada, setIntervencionVerificada] = useState(
    Boolean(evolucionInicial?.intervencionVerificada)
  );
  const [resultadoVerificado, setResultadoVerificado] = useState(
    Boolean(evolucionInicial?.resultadoVerificado)
  );
  const [error, setError] = useState('');
  const [guardando, setGuardando] = useState(false);

  async function manejarSubmit(event) {
    event.preventDefault();
    setError('');

    if (!competidorId) {
      setError('Selecciona un competidor.');
      return;
    }

    if (!fecha) {
      setError('La fecha es obligatoria.');
      return;
    }

    setGuardando(true);
    try {
      await onGuardar({
        competidorId: Number(competidorId),
        intervencionId: intervencionId ? Number(intervencionId) : null,
        fecha,
        entrevistas: entrevistas.trim() || null,
        intervencionRealizada: intervencionRealizada.trim() || null,
        resultado: resultado.trim() || null,
        evolucion: evolucion.trim() || null,
        dificultades: dificultades.trim() || null,
        entrevistasVerificado,
        intervencionVerificada,
        resultadoVerificado,
      });
    } catch (err) {
      setError(err.message || 'No se pudo guardar el registro.');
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
          {evolucionInicial
            ? 'Editar registro de evolución'
            : 'Nuevo registro de evolución'}
        </h2>

        <form className="form-stack" onSubmit={manejarSubmit}>
          {error && <div className="alert alert-error">{error}</div>}

          <div className="form-grid-2">
            <div className="field">
              <label htmlFor="evo-competidor">Competidor</label>
              <select
                id="evo-competidor"
                className="input"
                value={competidorId}
                onChange={(e) => setCompetidorId(e.target.value)}
              >
                <option value="">Selecciona un competidor</option>
                {competidores.map((comp) => (
                  <option key={comp.id} value={comp.id}>
                    {comp.nombre}
                  </option>
                ))}
              </select>
            </div>

            <div className="field">
              <label htmlFor="evo-fecha">Fecha</label>
              <input
                id="evo-fecha"
                type="date"
                className="input"
                value={fecha}
                onChange={(e) => setFecha(e.target.value)}
              />
            </div>
          </div>

          <div className="field">
            <label htmlFor="evo-intervencion">Intervención asociada (opcional)</label>
            <select
              id="evo-intervencion"
              className="input"
              value={intervencionId}
              onChange={(e) => setIntervencionId(e.target.value)}
            >
              <option value="">Sin intervención vinculada</option>
              {intervenciones.map((item) => (
                <option key={item.id} value={item.id}>
                  {item.nombre}
                </option>
              ))}
            </select>
          </div>

          <div className="field">
            <label htmlFor="evo-entrevistas">Entrevistas</label>
            <textarea
              id="evo-entrevistas"
              rows={2}
              className="input textarea-field"
              value={entrevistas}
              onChange={(e) => setEntrevistas(e.target.value)}
            />
          </div>

          <div className="field">
            <label htmlFor="evo-realizada">Intervención realizada</label>
            <textarea
              id="evo-realizada"
              rows={2}
              className="input textarea-field"
              value={intervencionRealizada}
              onChange={(e) => setIntervencionRealizada(e.target.value)}
            />
          </div>

          <div className="field">
            <label htmlFor="evo-resultado">Resultado</label>
            <textarea
              id="evo-resultado"
              rows={2}
              className="input textarea-field"
              value={resultado}
              onChange={(e) => setResultado(e.target.value)}
            />
          </div>

          <div className="form-grid-2">
            <div className="field">
              <label htmlFor="evo-evolucion">Evolución</label>
              <textarea
                id="evo-evolucion"
                rows={3}
                className="input textarea-field"
                value={evolucion}
                onChange={(e) => setEvolucion(e.target.value)}
              />
            </div>

            <div className="field">
              <label htmlFor="evo-dificultades">Dificultades</label>
              <textarea
                id="evo-dificultades"
                rows={3}
                className="input textarea-field"
                value={dificultades}
                onChange={(e) => setDificultades(e.target.value)}
              />
            </div>
          </div>

          <div className="modal-checks-row">
            <label className="checkbox-row" htmlFor="evo-check-entrevistas">
              <input
                id="evo-check-entrevistas"
                type="checkbox"
                checked={entrevistasVerificado}
                onChange={(e) => setEntrevistasVerificado(e.target.checked)}
              />
              <span>Entrevistas verificadas</span>
            </label>

            <label className="checkbox-row" htmlFor="evo-check-intervencion">
              <input
                id="evo-check-intervencion"
                type="checkbox"
                checked={intervencionVerificada}
                onChange={(e) => setIntervencionVerificada(e.target.checked)}
              />
              <span>Intervención verificada</span>
            </label>

            <label className="checkbox-row" htmlFor="evo-check-resultado">
              <input
                id="evo-check-resultado"
                type="checkbox"
                checked={resultadoVerificado}
                onChange={(e) => setResultadoVerificado(e.target.checked)}
              />
              <span>Resultado verificado</span>
            </label>
          </div>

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
              {guardando ? 'Guardando...' : 'Guardar registro'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}

function ResumenCheckCard({ titulo, activo, hayRegistros }) {
  return (
    <div className={`panel-card summary-card ${activo ? 'summary-card-ok' : ''}`}>
      <span className="summary-label">{titulo}</span>
      {hayRegistros ? (
        <span className={`status-badge ${activo ? 'badge-synced' : 'badge-local'}`}>
          {activo ? 'Todo verificado' : 'Pendiente'}
        </span>
      ) : (
        <span className="status-badge badge-local">Sin registros</span>
      )}
    </div>
  );
}

function CampoVerificable({
  titulo,
  texto,
  verificado,
  puedeEditar,
  deshabilitado,
  onToggle,
}) {
  return (
    <div className="detail-block evolucion-check-block">
      <div className="detail-block-header">
        <h3>{titulo}</h3>
        {puedeEditar ? (
          <label className="check-toggle">
            <input
              type="checkbox"
              checked={verificado}
              disabled={deshabilitado}
              onChange={onToggle}
            />
            <span>{verificado ? 'Verificado' : 'Pendiente'}</span>
          </label>
        ) : (
          <span className={`status-badge ${verificado ? 'badge-synced' : 'badge-local'}`}>
            {verificado ? 'Verificado' : 'Pendiente'}
          </span>
        )}
      </div>
      <p className={texto ? 'detail-block-text' : 'note-meta'}>
        {texto || 'Sin registrar.'}
      </p>
    </div>
  );
}

export function EvolucionPage() {
  const auth = useAuth();
  const { logout } = auth;
  const esPsicologa =
    typeof auth.esPsicologa === 'boolean'
      ? auth.esPsicologa
      : String(auth.usuario?.rol ?? auth.user?.rol ?? '')
          .toUpperCase()
          .includes('PSICOLOGA');

  const [searchParams, setSearchParams] = useSearchParams();
  const competidorFiltro = searchParams.get('competidorId') || '';

  const [resumen, setResumen] = useState({
    totalRegistros: 0,
    todasEntrevistasVerificadas: false,
    todasIntervencionesVerificadas: false,
    todosResultadosVerificados: false,
    evoluciones: [],
  });
  const [competidores, setCompetidores] = useState([]);
  const [intervenciones, setIntervenciones] = useState([]);

  const [cargandoCatalogos, setCargandoCatalogos] = useState(true);
  const [cargandoRegistros, setCargandoRegistros] = useState(true);
  const [actualizandoCheck, setActualizandoCheck] = useState('');
  const [error, setError] = useState('');
  const [aviso, setAviso] = useState('');

  const [modalAbierto, setModalAbierto] = useState(false);
  const [editando, setEditando] = useState(null);
  const [pendienteEliminar, setPendienteEliminar] = useState(null);
  const [eliminando, setEliminando] = useState(false);
  const [toast, setToast] = useState(null);

  useEffect(() => {
    let activo = true;

    async function cargarCatalogos() {
      try {
        if (esPsicologa) {
          const [listaComp, listaInt] = await Promise.all([
            apiRequest('/competidores'),
            apiRequest('/intervenciones'),
          ]);
          if (!activo) return;
          setCompetidores(listaComp);
          setIntervenciones(listaInt);
        } else {
          const listaComp = await apiRequest('/competidores');
          if (!activo) return;
          setCompetidores(listaComp);
        }
      } catch (err) {
        if (err.status === 401) {
          logout();
          return;
        }
        if (activo) {
          setError(err.message || 'No se pudieron cargar los listados auxiliares.');
        }
      } finally {
        if (activo) {
          setCargandoCatalogos(false);
        }
      }
    }

    cargarCatalogos();

    return () => {
      activo = false;
    };
  }, [esPsicologa, logout]);

  useEffect(() => {
    let activo = true;
    setCargandoRegistros(true);
    setError('');

    async function cargarEvoluciones() {
      const ruta = competidorFiltro
        ? `/evoluciones/competidor/${encodeURIComponent(competidorFiltro)}`
        : '/evoluciones';
      try {
        const data = await apiRequest(ruta);
        if (!activo) return;
        const normalizado = normalizarResumen(data);
        setResumen({
          ...normalizado,
          evoluciones: ordenarEvoluciones(normalizado.evoluciones),
        });
      } catch (err) {
        if (err.status === 401) {
          logout();
          return;
        }
        if (activo) {
          setResumen(calcularResumen([]));
          setError(err.message || 'No se pudo cargar la evolución de la planificación.');
        }
      } finally {
        if (activo) {
          setCargandoRegistros(false);
        }
      }
    }

    cargarEvoluciones();

    return () => {
      activo = false;
    };
  }, [competidorFiltro, logout]);

  function cambiarFiltroCompetidor(nuevoId) {
    setAviso('');
    if (nuevoId) {
      setSearchParams({ competidorId: nuevoId }, { replace: true });
    } else {
      setSearchParams({}, { replace: true });
    }
  }

  async function alternarVerificacion(item, campo) {
    const clave = `${item.id}-${campo}`;
    setActualizandoCheck(clave);
    setError('');

    const payload = {
      entrevistasVerificado: Boolean(item.entrevistasVerificado),
      intervencionVerificada: Boolean(item.intervencionVerificada),
      resultadoVerificado: Boolean(item.resultadoVerificado),
      [campo]: !item[campo],
    };

    try {
      const actualizado = await apiRequest(`/evoluciones/${item.id}/verificacion`, {
        method: 'PATCH',
        body: payload,
      });
      setResumen((prev) =>
        calcularResumen(
          ordenarEvoluciones(
            prev.evoluciones.map((registro) =>
              registro.id === actualizado.id ? actualizado : registro
            )
          )
        )
      );
    } catch (err) {
      if (err.status === 401) {
        logout();
        return;
      }
      setError(err.message || 'No se pudo actualizar la verificación.');
    } finally {
      setActualizandoCheck('');
    }
  }

  async function guardarRegistro(datos) {
    setAviso('');
    if (editando) {
      const actualizado = await apiRequest(`/evoluciones/${editando.id}`, {
        method: 'PUT',
        body: datos,
      });
      setResumen((prev) => {
        const sigueEnFiltro =
          !competidorFiltro ||
          String(actualizado.competidorId) === String(competidorFiltro);
        const lista = sigueEnFiltro
          ? prev.evoluciones.map((item) =>
              item.id === actualizado.id ? actualizado : item
            )
          : prev.evoluciones.filter((item) => item.id !== actualizado.id);
        return calcularResumen(ordenarEvoluciones(lista));
      });
    } else {
      const creado = await apiRequest('/evoluciones', {
        method: 'POST',
        body: datos,
      });
      const coincideFiltro =
        !competidorFiltro ||
        String(creado.competidorId) === String(competidorFiltro);
      if (coincideFiltro) {
        setResumen((prev) =>
          calcularResumen(ordenarEvoluciones([creado, ...prev.evoluciones]))
        );
      } else {
        setAviso(
          `Registro creado para ${creado.competidorNombre}. Cambia el filtro para visualizarlo.`
        );
      }
    }

    setToast({
      tipo: 'ok',
      texto: editando ? 'Cambios guardados.' : 'Creado correctamente.',
    });
    setModalAbierto(false);
    setEditando(null);
  }

  function eliminarRegistro(item) {
    setPendienteEliminar(item);
  }

  async function confirmarEliminacion() {
    if (!pendienteEliminar) return;

    setError('');
    setAviso('');
    setEliminando(true);
    try {
      await apiRequest(`/evoluciones/${pendienteEliminar.id}`, { method: 'DELETE' });
      setResumen((prev) =>
        calcularResumen(
          prev.evoluciones.filter((registro) => registro.id !== pendienteEliminar.id)
        )
      );
      setPendienteEliminar(null);
      setToast({ tipo: 'ok', texto: 'Registro eliminado correctamente.' });
    } catch (err) {
      if (err.status === 401) {
        logout();
        return;
      }
      setPendienteEliminar(null);
      setError(err.message || 'No se pudo eliminar el registro.');
    } finally {
      setEliminando(false);
    }
  }

  const hayRegistros = resumen.totalRegistros > 0;
  const cargando = cargandoCatalogos || cargandoRegistros;

  return (
    <section>
      <Link to="/" className="back-link no-print">
        ← Volver al menú principal
      </Link>

      <div className="page-header page-header-wrap">
        <div>
          <h1 className="page-title">Evolución de la planificación</h1>
          <p className="page-subtitle">
            {esPsicologa
              ? 'Seguimiento de entrevistas, intervenciones y resultados con verificación automática.'
              : 'Consulta el estado y la evolución registrada para cada competidor.'}
          </p>
        </div>

        <div className="inline-actions no-print">
          <button
            type="button"
            className="btn btn-outline"
            onClick={() => window.print()}
          >
            Imprimir / PDF
          </button>

          {esPsicologa && (
            <button
              type="button"
              className="btn btn-primary"
              onClick={() => {
                setEditando(null);
                setModalAbierto(true);
              }}
            >
              + Nuevo registro
            </button>
          )}
        </div>
      </div>

      {error && <div className="alert alert-error notice-bar no-print">{error}</div>}
      {aviso && <div className="alert alert-info notice-bar no-print">{aviso}</div>}

      <div className="filter-row no-print">
        <div className="field filter-field filter-field-wide">
          <label htmlFor="filtro-competidor">Filtrar por competidor</label>
          <select
            id="filtro-competidor"
            className="input"
            value={competidorFiltro}
            onChange={(e) => cambiarFiltroCompetidor(e.target.value)}
          >
            <option value="">Todos los competidores (vista global)</option>
            {competidores.map((comp) => (
              <option key={comp.id} value={comp.id}>
                {comp.nombre}
              </option>
            ))}
          </select>
        </div>

        {competidorFiltro && (
          <button
            type="button"
            className="btn btn-outline btn-sm"
            onClick={() => cambiarFiltroCompetidor('')}
          >
            Ver todos
          </button>
        )}
      </div>

      <div className="resumen-checks-grid">
        <div className="panel-card summary-card">
          <span className="summary-label">Registros</span>
          <strong className="summary-value">{resumen.totalRegistros}</strong>
        </div>

        <ResumenCheckCard
          titulo="Entrevistas"
          activo={resumen.todasEntrevistasVerificadas}
          hayRegistros={hayRegistros}
        />
        <ResumenCheckCard
          titulo="Intervenciones"
          activo={resumen.todasIntervencionesVerificadas}
          hayRegistros={hayRegistros}
        />
        <ResumenCheckCard
          titulo="Resultados"
          activo={resumen.todosResultadosVerificados}
          hayRegistros={hayRegistros}
        />
      </div>

      {cargando ? (
        <div className="loading-state">
          <div className="spinner" />
          <span>Cargando registros de evolución...</span>
        </div>
      ) : resumen.evoluciones.length === 0 ? (
        <div className="empty-state">
          {competidorFiltro
            ? 'Este competidor todavía no tiene registros de evolución.'
            : 'Todavía no hay registros de evolución en la planificación.'}
        </div>
      ) : (
        <div className="evoluciones-stack">
          {resumen.evoluciones.map((item) => (
            <article key={item.id} className="panel-card evolucion-card">
              <div className="evolucion-card-header">
                <div>
                  <div className="gcal-title-row">
                    <h2 className="evolucion-card-title">{item.competidorNombre}</h2>
                    <span className="status-badge badge-local">
                      {formatearFechaCorta(item.fecha)}
                    </span>
                  </div>
                  <p className="note-meta">
                    {item.intervencionNombre
                      ? `Intervención: ${item.intervencionNombre}`
                      : 'Sin intervención visible vinculada'}
                    {item.autorNombre ? ` · Autor: ${item.autorNombre}` : ''}
                  </p>
                </div>

                {esPsicologa && (
                  <div className="inline-actions no-print">
                    <button
                      type="button"
                      className="btn btn-outline btn-sm"
                      onClick={() => {
                        setEditando(item);
                        setModalAbierto(true);
                      }}
                    >
                      Editar
                    </button>
                    <button
                      type="button"
                      className="btn btn-danger-ghost btn-sm"
                      onClick={() => eliminarRegistro(item)}
                    >
                      Eliminar
                    </button>
                  </div>
                )}
              </div>

              <div className="evolucion-checks-grid">
                <CampoVerificable
                  titulo="Entrevistas"
                  texto={item.entrevistas}
                  verificado={Boolean(item.entrevistasVerificado)}
                  puedeEditar={esPsicologa}
                  deshabilitado={actualizandoCheck === `${item.id}-entrevistasVerificado`}
                  onToggle={() => alternarVerificacion(item, 'entrevistasVerificado')}
                />
                <CampoVerificable
                  titulo="Intervención realizada"
                  texto={item.intervencionRealizada}
                  verificado={Boolean(item.intervencionVerificada)}
                  puedeEditar={esPsicologa}
                  deshabilitado={actualizandoCheck === `${item.id}-intervencionVerificada`}
                  onToggle={() => alternarVerificacion(item, 'intervencionVerificada')}
                />
                <CampoVerificable
                  titulo="Resultado"
                  texto={item.resultado}
                  verificado={Boolean(item.resultadoVerificado)}
                  puedeEditar={esPsicologa}
                  deshabilitado={actualizandoCheck === `${item.id}-resultadoVerificado`}
                  onToggle={() => alternarVerificacion(item, 'resultadoVerificado')}
                />
              </div>

              <div className="evolucion-text-grid">
                <div className="detail-block">
                  <div className="detail-block-header">
                    <h3>Evolución</h3>
                  </div>
                  <p className={item.evolucion ? 'detail-block-text' : 'note-meta'}>
                    {item.evolucion || 'Sin registrar.'}
                  </p>
                </div>

                <div className="detail-block">
                  <div className="detail-block-header">
                    <h3>Dificultades</h3>
                  </div>
                  <p className={item.dificultades ? 'detail-block-text' : 'note-meta'}>
                    {item.dificultades || 'Sin registrar.'}
                  </p>
                </div>
              </div>
            </article>
          ))}
        </div>
      )}

      {modalAbierto && (
        <EvolucionModal
          evolucionInicial={editando}
          competidorPorDefecto={competidorFiltro}
          competidores={competidores}
          intervenciones={intervenciones}
          onGuardar={guardarRegistro}
          onCerrar={() => {
            setModalAbierto(false);
            setEditando(null);
          }}
        />
      )}

      <ConfirmModal
        abierto={Boolean(pendienteEliminar)}
        titulo="Eliminar registro"
        mensaje={`¿Eliminar el registro de ${pendienteEliminar?.competidorNombre || ''} del ${formatearFechaCorta(pendienteEliminar?.fecha)}?`}
        cargando={eliminando}
        onConfirmar={confirmarEliminacion}
        onCerrar={() => setPendienteEliminar(null)}
      />

      <Toast aviso={toast} onCerrar={() => setToast(null)} />
    </section>
  );
}