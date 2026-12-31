import { Link } from 'react-router-dom';

export function ModuloPendientePage({ titulo }) {
  return (
    <section>
      <Link to="/" className="back-link">
        ← Volver al menú principal
      </Link>
      <div className="panel-card empty-state">
        <h1 className="page-title" style={{ marginBottom: 8 }}>
          {titulo}
        </h1>
        <p className="page-subtitle">
          Esta pantalla se conectará en el siguiente bloque.
        </p>
      </div>
    </section>
  );
}