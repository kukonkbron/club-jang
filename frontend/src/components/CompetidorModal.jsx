import { useState } from 'react';
import { hoyLocalISO } from '../utils/format.js';

const CINTURONES_SUGERIDOS = [
  'Blanco',
  'Blanco-Amarillo',
  'Amarillo',
  'Amarillo-Naranja',
  'Naranja',
  'Naranja-Verde',
  'Verde',
  'Verde-Azul',
  'Azul',
  'Azul-Rojo',
  'Rojo',
  'Rojo-Negro',
  'Negro',
];

export function CompetidorModal({ competidorInicial, onGuardar, onCerrar }) {
  const [nombre, setNombre] = useState(competidorInicial?.nombre || '');
  const [cinturon, setCinturon] = useState(competidorInicial?.cinturon || '');
  const [fechaNacimiento, setFechaNacimiento] = useState(
    competidorInicial?.fechaNacimiento || ''
  );
  const [categoria, setCategoria] = useState(competidorInicial?.categoria || '');
  const [error, setError] = useState('');
  const [guardando, setGuardando] = useState(false);

  async function manejarSubmit(event) {
    event.preventDefault();
    setError('');

    if (!nombre.trim()) {
      setError('El nombre del competidor es obligatorio.');
      return;
    }

    if (!fechaNacimiento) {
      setError('La fecha de nacimiento es obligatoria.');
      return;
    }

    setGuardando(true);
    try {
      await onGuardar({
        nombre: nombre.trim(),
        cinturon: cinturon.trim() || null,
        fechaNacimiento,
        categoria: categoria.trim() || null,
      });
    } catch (err) {
      setError(err.message || 'No se pudo guardar el competidor.');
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
          {competidorInicial ? 'Editar competidor' : 'Nuevo competidor'}
        </h2>

        <form className="form-stack" onSubmit={manejarSubmit}>
          {error && <div className="alert alert-error">{error}</div>}

          <div className="field">
            <label htmlFor="comp-nombre">Nombre completo</label>
            <input
              id="comp-nombre"
              type="text"
              className="input"
              placeholder="Ej. Marta Sánchez"
              value={nombre}
              onChange={(e) => setNombre(e.target.value)}
              autoFocus
            />
          </div>

          <div className="form-grid-2">
            <div className="field">
              <label htmlFor="comp-fecha">Fecha de nacimiento</label>
              <input
                id="comp-fecha"
                type="date"
                className="input"
                max={hoyLocalISO()}
                value={fechaNacimiento}
                onChange={(e) => setFechaNacimiento(e.target.value)}
              />
            </div>

            <div className="field">
              <label htmlFor="comp-cinturon">Cinturón</label>
              <input
                id="comp-cinturon"
                type="text"
                list="lista-cinturones"
                className="input"
                placeholder="Ej. Azul"
                value={cinturon}
                onChange={(e) => setCinturon(e.target.value)}
              />
              <datalist id="lista-cinturones">
                {CINTURONES_SUGERIDOS.map((item) => (
                  <option key={item} value={item} />
                ))}
              </datalist>
            </div>
          </div>

          <div className="field">
            <label htmlFor="comp-categoria">Categoría</label>
            <input
              id="comp-categoria"
              type="text"
              className="input"
              placeholder="Ej. Cadete, Junior, Senior..."
              value={categoria}
              onChange={(e) => setCategoria(e.target.value)}
            />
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
              {guardando ? 'Guardando...' : 'Guardar'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}