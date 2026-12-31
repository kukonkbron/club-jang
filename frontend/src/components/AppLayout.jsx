import { Link, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/useAuth.js';

export function AppLayout() {
    const { usuario, esPsicologa, logout } = useAuth();
    const navigate = useNavigate();

    function manejarSalida() {
        logout();
        navigate('/login', { replace: true });
    }

    const nombreCompleto = `${usuario?.nombre || ''} ${usuario?.apellidos || ''}`.trim();

    return (
        <div className="app-shell">
            <header className="topbar">
                <div className="club-stripe" />
                <div className="topbar-inner">
                    <Link to="/" className="topbar-brand">
                        <div className="brand-mark brand-mark-sm">TK</div>
                        <div>
                            <div className="brand-title">Taekwondo</div>
                            <div className="brand-subtitle">Gestión del club</div>
                        </div>
                    </Link>

                    <div className="topbar-user">
                        <div className="user-meta">
                            <span className="user-name">{nombreCompleto || usuario?.dni}</span>
                            <span
                                className={`role-badge ${esPsicologa ? 'role-psicologa' : 'role-maestro'}`}
                            >
                                {esPsicologa ? 'Psicóloga' : 'Maestro'}
                            </span>
                        </div>
                        <button type="button" className="btn btn-danger-ghost" onClick={manejarSalida}>
                            Cerrar sesión
                        </button>
                    </div>
                </div>
            </header>

            <main className="main-container">
                <Outlet />
            </main>
        </div>
    );
}