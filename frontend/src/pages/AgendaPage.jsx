import { useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { useAuth } from '../context/useAuth.js';
import { apiRequest } from '../services/api.js';
import { formatearFechaHora } from '../utils/format.js';
import { ConfirmModal } from '../components/ConfirmModal.jsx';
import { Toast } from '../components/Toast.jsx';

const TIPOS_SUGERIDOS = [
  'Entrevista',
  'Seguimiento',
  'Intervención',
  'Evaluación',
  'Reunión club',
];

function aInputDateTime(valor) {
  if (!valor) return '';
  return String(valor).slice(0, 16);
}

function normalizarDateTimeApi(valor) {
  if (!valor) return null;
  return valor.length === 16 ? `${valor}:00` : valor;
}

function sumarUnaHora(valorInput) {
  if (!valorInput) return '';
  const fecha = new Date(valorInput);
  if (Number.isNaN(fecha.getTime())) return '';
  fecha.setHours(fecha.getHours() + 1);
  const anio = fecha.getFullYear();
  const mes = String(fecha.getMonth() + 1).padStart(2, '0');
  const dia = String(fecha.getDate()).padStart(2, '0');
  const hora = String(fecha.getHours()).padStart(2, '0');
  const min = String(fecha.getMinutes()).padStart(2, '0');
  return `${anio}-${mes}-${dia}T${hora}:${min}`;
}

function CitaModal({ citaInicial, competidores, onGuardar, onCerrar }) {
  const [competidorId, setCompetidorId] = useState(
    citaInicial?.competidorId ? String(citaInicial.competidorId) : ''
  );
  const [fechaInicio, setFechaInicio] = useState(aInputDateTime(citaInicial?.fechaInicio));
  const [fechaFin, setFechaFin] = useState(aInputDateTime(citaInicial?.fechaFin));
  const [tipoCita, setTipoCita] = useState(citaInicial?.tipoCita || '');
  const [error, setError] = useState('');
  const [guardando, setGuardando] = useState(false);

  function manejarCambioInicio(valor) {
    setFechaInicio(valor);
    if (!fechaFin || fechaFin <= valor) {
      setFechaFin(sumarUnaHora(valor));
    }
  }

  async function manejarSubmit(event) {
    event.preventDefault();
    setError('');

    if (!fechaInicio || !fechaFin) {
      setError('Indica la fecha y hora de inicio y fin.');
      return;
    }

    if (fechaFin <= fechaInicio) {
      setError('La hora de fin debe ser posterior a la de inicio.');
      return;
    }

    if (tipoCita.trim().length > 50) {
      setError('El tipo de cita no puede superar los 50 caracteres.');
      return;
    }

    setGuardando(true);
    try {
      await onGuardar({
        competidorId: competidorId ? Number(competidorId) : null,
        fechaInicio: normalizarDateTimeApi(fechaInicio),
        fechaFin: normalizarDateTimeApi(fechaFin),
        tipoCita: tipoCita.trim() || null,
      });
    } catch (err) {
      setError(err.message || 'No se pudo guardar la cita.');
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
      <div className="modal-card" onClick={(e) => e.stopPropagation()}>
        <h2 className="modal-title">{citaInicial ? 'Editar cita' : 'Nueva cita'}</h2>

        <form className="form-stack" onSubmit={manejarSubmit}>
          {error && <div className="alert alert-error">{error}</div>}

          <div className="field">
            <label htmlFor="cita-tipo">Tipo de cita</label>
            <input
              id="cita-tipo"
              type="text"
              list="lista-tipos-cita"
              className="input"
              placeholder="Ej. Entrevista inicial"
              maxLength={50}
              value={tipoCita}
              onChange={(e) => setTipoCita(e.target.value)}
              autoFocus
            />
            <datalist id="lista-tipos-cita">
              {TIPOS_SUGERIDOS.map((item) => (
                <option key={item} value={item} />
              ))}
            </datalist>
          </div>

          <div className="field">
            <label htmlFor="cita-competidor">Competidor (opcional)</label>
            <select
              id="cita-competidor"
              className="input"
              value={competidorId}
              onChange={(e) => setCompetidorId(e.target.value)}
            >
              <option value="">Sin competidor (reunión general)</option>
              {competidores.map((comp) => (
                <option key={comp.id} value={comp.id}>
                  {comp.nombre}
                </option>
              ))}
            </select>
          </div>

          <div className="form-grid-2">
            <div className="field">
              <label htmlFor="cita-inicio">Inicio</label>
              <input
                id="cita-inicio"
                type="datetime-local"
                className="input"
                value={fechaInicio}
                onChange={(e) => manejarCambioInicio(e.target.value)}
              />
            </div>

            <div className="field">
              <label htmlFor="cita-fin">Fin</label>
              <input
                id="cita-fin"
                type="datetime-local"
                className="input"
                value={fechaFin}
                onChange={(e) => setFechaFin(e.target.value)}
              />
            </div>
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
              {guardando ? 'Guardando...' : 'Guardar cita'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}

export function AgendaPage() {
  const { logout } = useAuth();
  const [searchParams, setSearchParams] = useSearchParams();

  const [citas, setCitas] = useState([]);
  const [competidores, setCompetidores] = useState([]);
  const [estadoGoogle, setEstadoGoogle] = useState({
    configurado: false,
    conectado: false,
    ultimaActualizacion: null,
  });

  const [filtroDesde, setFiltroDesde] = useState('');
  const [filtroHasta, setFiltroHasta] = useState('');
  const [cargando, setCargando] = useState(true);
  const [sincronizando, setSincronizando] = useState(false);
  const [procesandoGoogle, setProcesandoGoogle] = useState(false);
  const [error, setError] = useState('');

  const [mensajeInicial] = useState(() => {
    const resultado = new URLSearchParams(window.location.search).get('google');
    if (resultado === 'ok') {
      return { tipo: 'info', texto: 'Cuenta de Google Calendar conectada correctamente.' };
    }
    if (resultado === 'cancelado') {
      return { tipo: 'error', texto: 'Se canceló la conexión con Google Calendar.' };
    }
    if (resultado === 'error') {
      return {
        tipo: 'error',
        texto: 'No se pudo completar la conexión con Google Calendar. Revisa las credenciales e inténtalo de nuevo.',
      };
    }
    return null;
  });
  const [aviso, setAviso] = useState(mensajeInicial);

  const [modalAbierto, setModalAbierto] = useState(false);
  const [editando, setEditando] = useState(null);
  const [pendienteEliminar, setPendienteEliminar] = useState(null);
  const [eliminando, setEliminando] = useState(false);
  const [toast, setToast] = useState(null);

  useEffect(() => {
    if (searchParams.has('google')) {
      setSearchParams({}, { replace: true });
    }
  }, [searchParams, setSearchParams]);

  useEffect(() => {
    let activo = true;

    async function cargarDatos() {
      try {
        const [listaCitas, listaComp, estado] = await Promise.all([
          apiRequest('/citas'),
          apiRequest('/competidores'),
          apiRequest('/google-calendar/status'),
        ]);
        if (!activo) return;
        setCitas(listaCitas);
        setCompetidores(listaComp);
        setEstadoGoogle(estado);
      } catch (err) {
        if (err.status === 401) {
          logout();
          return;
        }
        if (activo) {
          setError(err.message || 'No se pudo cargar la agenda.');
        }
      } finally {
        if (activo) {
          setCargando(false);
        }
      }
    }

    cargarDatos();

    return () => {
      activo = false;
    };
  }, [logout]);

  async function cargarCitasFiltradas(desde, hasta) {
    setError('');
    if ((desde && !hasta) || (!desde && hasta)) {
      setError('Indica tanto la fecha "Desde" como "Hasta" para filtrar.');
      return;
    }

    const query =
      desde && hasta
        ? `?inicio=${encodeURIComponent(`${desde}T00:00:00`)}&fin=${encodeURIComponent(`${hasta}T23:59:59`)}`
        : '';

    try {
      const lista = await apiRequest(`/citas${query}`);
      setCitas(lista);
    } catch (err) {
      if (err.status === 401) {
        logout();
        return;
      }
      setError(err.message || 'No se pudieron filtrar las citas.');
    }
  }

  async function conectarGoogle() {
    setError('');
    setProcesandoGoogle(true);
    try {
      const data = await apiRequest('/google-calendar/auth-url');
      window.location.href = data.url;
    } catch (err) {
      if (err.status === 401) {
        logout();
        return;
      }
      setError(err.message || 'No se pudo iniciar la conexión con Google.');
      setProcesandoGoogle(false);
    }
  }

  function verProximasCitas() {
  const hoy = new Date();
  const en30Dias = new Date();
  en30Dias.setDate(hoy.getDate() + 30);

  const formatear = (f) => {
    const a = f.getFullYear();
    const m = String(f.getMonth() + 1).padStart(2, '0');
    const d = String(f.getDate()).padStart(2, '0');
    return `${a}-${m}-${d}`;
  };

  const desde = formatear(hoy);
  const hasta = formatear(en30Dias);
  setFiltroDesde(desde);
  setFiltroHasta(hasta);
  cargarCitasFiltradas(desde, hasta);
}

  async function desconectarGoogle() {
    const confirmar = window.confirm(
      '¿Desconectar Google Calendar? Las citas locales no se borrarán, pero dejarán de sincronizarse automáticamente.'
    );
    if (!confirmar) return;

    setError('');
    setProcesandoGoogle(true);
    try {
      await apiRequest('/google-calendar/disconnect', { method: 'DELETE' });
      setEstadoGoogle((prev) => ({ ...prev, conectado: false, ultimaActualizacion: null }));
      setAviso({ tipo: 'info', texto: 'Google Calendar desconectado.' });
    } catch (err) {
      if (err.status === 401) {
        logout();
        return;
      }
      setError(err.message || 'No se pudo desconectar Google Calendar.');
    } finally {
      setProcesandoGoogle(false);
    }
  }

  async function sincronizarPendientes() {
    setError('');
    setSincronizando(true);
    try {
      const resumen = await apiRequest('/citas/sincronizar-google', { method: 'POST' });
      await cargarCitasFiltradas(filtroDesde, filtroHasta);
      setAviso({
        tipo: 'info',
        texto: `Sincronización completada: ${resumen.sincronizadas} subidas${
          resumen.errores ? `, ${resumen.errores} con error` : ''
        }.`,
      });
    } catch (err) {
      if (err.status === 401) {
        logout();
        return;
      }
      setError(err.message || 'No se pudieron sincronizar las citas.');
    } finally {
      setSincronizando(false);
    }
  }

  async function guardarCita(datos) {
    if (editando) {
      const actualizada = await apiRequest(`/citas/${editando.id}`, {
        method: 'PUT',
        body: datos,
      });
      setCitas((prev) =>
        prev
          .map((item) => (item.id === actualizada.id ? actualizada : item))
          .sort((a, b) => String(a.fechaInicio).localeCompare(String(b.fechaInicio)))
      );
    } else {
      const creada = await apiRequest('/citas', {
        method: 'POST',
        body: datos,
      });
      setCitas((prev) =>
        [...prev, creada].sort((a, b) => String(a.fechaInicio).localeCompare(String(b.fechaInicio)))
      );
    }
    setModalAbierto(false);
    setEditando(null);
  }

  function eliminarCita(cita) {
  setPendienteEliminar(cita);
}

async function confirmarEliminacion() {
  if (!pendienteEliminar) return;

  setError('');
  setEliminando(true);
  try {
    await apiRequest(`/citas/${pendienteEliminar.id}`, { method: 'DELETE' });
    setCitas((prev) => prev.filter((item) => item.id !== pendienteEliminar.id));
    setPendienteEliminar(null);
    setToast({ tipo: 'ok', texto: 'Cita eliminada correctamente.' });
  } catch (err) {
    if (err.status === 401) {
      logout();
      return;
    }
    setPendienteEliminar(null);
    setError(err.message || 'No se pudo eliminar la cita.');
  } finally {
    setEliminando(false);
  }
}

  const hayPendientes = citas.some((cita) => !cita.googleEventId);

  return (
    <section>
      <Link to="/" className="back-link">
        ← Volver al menú principal
      </Link>

      <div className="page-header page-header-wrap">
        <div>
          <h1 className="page-title">Agenda</h1>
          <p className="page-subtitle">
            Gestiona las citas del club y sincronízalas con tu Google Calendar.
          </p>
        </div>

        <button
          type="button"
          className="btn btn-primary"
          onClick={() => {
            setEditando(null);
            setModalAbierto(true);
          }}
        >
          + Nueva cita
        </button>
      </div>

      {error && <div className="alert alert-error notice-bar">{error}</div>}
      {aviso && (
        <div
          className={`alert ${aviso.tipo === 'error' ? 'alert-error' : 'alert-info'} notice-bar`}
        >
          {aviso.texto}
        </div>
      )}

      <div className="panel-card gcal-bar">
        <div className="gcal-info">
          <div className="gcal-title-row">
            <strong>Google Calendar</strong>
            {estadoGoogle.conectado ? (
              <span className="status-badge badge-synced">Conectado</span>
            ) : estadoGoogle.configurado ? (
              <span className="status-badge badge-local">Desconectado</span>
            ) : (
              <span className="status-badge badge-local">Sin configurar</span>
            )}
          </div>
          <p className="note-meta">
            {estadoGoogle.conectado
              ? 'Las nuevas citas, cambios y borrados se envían automáticamente a tu calendario principal.'
              : estadoGoogle.configurado
                ? 'Conecta tu cuenta para sincronizar tus citas automáticamente.'
                : 'Añade google.calendar.client-id y google.calendar.client-secret en application-local.properties para activar la conexión.'}
          </p>
        </div>

        <div className="inline-actions">
          {estadoGoogle.conectado ? (
            <>
              {hayPendientes && (
                <button
                  type="button"
                  className="btn btn-outline btn-sm"
                  disabled={sincronizando}
                  onClick={sincronizarPendientes}
                >
                  {sincronizando ? 'Sincronizando...' : 'Sincronizar pendientes'}
                </button>
              )}
              <button
                type="button"
                className="btn btn-danger-ghost btn-sm"
                disabled={procesandoGoogle}
                onClick={desconectarGoogle}
              >
                Desconectar
              </button>
            </>
          ) : (
            estadoGoogle.configurado && (
              <button
                type="button"
                className="btn btn-primary btn-sm"
                disabled={procesandoGoogle}
                onClick={conectarGoogle}
              >
                {procesandoGoogle ? 'Redirigiendo...' : 'Conectar Google Calendar'}
              </button>
            )
          )}
        </div>
      </div>

      <div className="filter-row">
        <div className="field filter-field">
          <label htmlFor="filtro-desde">Desde</label>
          <input
            id="filtro-desde"
            type="date"
            className="input"
            value={filtroDesde}
            onChange={(e) => setFiltroDesde(e.target.value)}
          />
        </div>
        <div className="field filter-field">
          <label htmlFor="filtro-hasta">Hasta</label>
          <input
            id="filtro-hasta"
            type="date"
            className="input"
            value={filtroHasta}
            onChange={(e) => setFiltroHasta(e.target.value)}
          />
        </div>
        <div className="inline-actions">
          <button
            type="button"
            className="btn btn-outline btn-sm"
            onClick={() => cargarCitasFiltradas(filtroDesde, filtroHasta)}
          >
            Filtrar
         </button>
          <button
            type="button"
            className="btn btn-outline btn-sm"
            onClick={verProximasCitas}
          >
            Próximos 30 días
          </button>
          {(filtroDesde || filtroHasta) && (
            <button
              type="button"
              className="btn btn-outline btn-sm"
              onClick={() => {
                setFiltroDesde('');
                setFiltroHasta('');
                cargarCitasFiltradas('', '');
              }}
            >
              Ver todas
            </button>
          )}
        </div>
      </div>

      {cargando ? (
        <div className="loading-state">
          <div className="spinner" />
          <span>Cargando agenda...</span>
        </div>
      ) : citas.length === 0 ? (
        <div className="empty-state">No hay citas registradas en este rango.</div>
      ) : (
        <div className="panel-card table-wrapper">
          <table className="data-table">
            <thead>
              <tr>
                <th>Inicio</th>
                <th>Fin</th>
                <th>Tipo</th>
                <th>Competidor</th>
                <th>Google Calendar</th>
                <th className="col-actions">Acciones</th>
              </tr>
            </thead>
            <tbody>
              {citas.map((cita) => (
                <tr key={cita.id}>
                  <td className="cell-strong">{formatearFechaHora(cita.fechaInicio)}</td>
                  <td>{formatearFechaHora(cita.fechaFin)}</td>
                  <td>{cita.tipoCita || '—'}</td>
                  <td>{cita.competidorNombre || 'Reunión general'}</td>
                  <td>
                    {cita.googleEventId ? (
                      <span className="status-badge badge-synced">Sincronizada</span>
                    ) : (
                      <span className="status-badge badge-local">Solo local</span>
                    )}
                  </td>
                  <td className="col-actions">
                    <div className="inline-actions">
                      <button
                        type="button"
                        className="btn btn-outline btn-sm"
                        onClick={() => {
                          setEditando(cita);
                          setModalAbierto(true);
                        }}
                      >
                        Editar
                      </button>
                      <button
                        type="button"
                        className="btn btn-danger-ghost btn-sm"
                        onClick={() => eliminarCita(cita)}
                      >
                        Eliminar
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {modalAbierto && (
        <CitaModal
          citaInicial={editando}
          competidores={competidores}
          onGuardar={guardarCita}
          onCerrar={() => {
            setModalAbierto(false);
            setEditando(null);
          }}
        />
      )}
      <ConfirmModal
        abierto={Boolean(pendienteEliminar)}
        titulo="Eliminar cita"
        mensaje={
          pendienteEliminar?.googleEventId
            ? `¿Eliminar "${pendienteEliminar.tipoCita || 'esta cita'}"? También se eliminará de Google Calendar.`
            : `¿Eliminar "${pendienteEliminar?.tipoCita || 'esta cita'}"?`
        }
        cargando={eliminando}
        onConfirmar={confirmarEliminacion}
        onCerrar={() => setPendienteEliminar(null)}
      />

      <Toast aviso={toast} onCerrar={() => setToast(null)} />
    </section>
  );
}