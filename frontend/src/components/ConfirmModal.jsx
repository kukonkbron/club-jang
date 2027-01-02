export function ConfirmModal({
  abierto,
  titulo = 'Confirmar acción',
  mensaje,
  textoConfirmar = 'Eliminar',
  textoCancelar = 'Cancelar',
  cargando = false,
  onConfirmar,
  onCerrar,
}) {
  if (!abierto) return null;

  return (
    <div
      className="modal-backdrop"
      onClick={() => {
        if (!cargando) onCerrar();
      }}
    >
      <div className="modal-card modal-card-sm" onClick={(e) => e.stopPropagation()}>
        <h2 className="modal-title">{titulo}</h2>
        <p className="detail-block-text" style={{ marginBottom: 20 }}>
          {mensaje}
        </p>
        <div className="modal-actions">
          <button
            type="button"
            className="btn btn-outline"
            disabled={cargando}
            onClick={onCerrar}
          >
            {textoCancelar}
          </button>
          <button
            type="button"
            className="btn btn-danger"
            disabled={cargando}
            onClick={onConfirmar}
          >
            {cargando ? 'Procesando...' : textoConfirmar}
          </button>
        </div>
      </div>
    </div>
  );
}