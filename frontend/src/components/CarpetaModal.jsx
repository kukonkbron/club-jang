import { useState } from 'react';

export function CarpetaModal({ carpetaInicial, onGuardar, onCerrar }) {
  const [nombre, setNombre] = useState(carpetaInicial?.nombre || '');
  const [visibleMaestro, setVisibleMaestro] = useState(
    Boolean(carpetaInicial?.visibleMaestro)
  );
  const [error, setError] = useState('');
  const [guardando, setGuardando] = useState(false);

  async function manejarSubmit(event) {
    event.preventDefault();
    setError('');

    const nombreLimpio = nombre.trim();
    if (!nombreLimpio) {
      setError('El nombre de la carpeta es obligatorio.');
      return;
    }

    setGuardando(true);
    try {
      await onGuardar({ nombre: nombreLimpio, visibleMaestro });
    } catch (err) {
      setError(err.message || 'No se pudo guardar la carpeta.');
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
        <h2 className="modal-title">
          {carpetaInicial ? 'Editar carpeta' : 'Nueva carpeta'}
        </h2>

        <form className="form-stack" onSubmit={manejarSubmit}>
          {error && <div className="alert alert-error">{error}</div>}

          <div className="field">
            <label htmlFor="carpeta-nombre">Nombre de la carpeta</label>
            <input
              id="carpeta-nombre"
              type="text"
              className="input"
              placeholder="Ej. Consentimientos firmados"
              value={nombre}
              onChange={(e) => setNombre(e.target.value)}
              autoFocus
            />
          </div>

          <label className="checkbox-row">
            <input
              type="checkbox"
              checked={visibleMaestro}
              onChange={(e) => setVisibleMaestro(e.target.checked)}
            />
            <span>Visible para maestros (solo lectura)</span>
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
              {guardando ? 'Guardando...' : 'Guardar'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}