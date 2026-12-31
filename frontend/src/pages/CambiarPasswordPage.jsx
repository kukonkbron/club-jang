import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/useAuth.js';

export function CambiarPasswordPage() {
    const { usuario, cambiarPassword, logout } = useAuth();
    const navigate = useNavigate();

    const [passwordActual, setPasswordActual] = useState('');
    const [passwordNueva, setPasswordNueva] = useState('');
    const [confirmacion, setConfirmacion] = useState('');
    const [error, setError] = useState('');
    const [enviando, setEnviando] = useState(false);

    async function manejarSubmit(event) {
        event.preventDefault();
        setError('');

        if (!passwordActual || !passwordNueva || !confirmacion) {
            setError('Completa todos los campos.');
            return;
        }

        if (passwordNueva !== confirmacion) {
            setError('La nueva contraseña y su confirmación no coinciden.');
            return;
        }

        if (passwordNueva === passwordActual) {
            setError('La nueva contraseña debe ser distinta de la temporal.');
            return;
        }

        setEnviando(true);
        try {
            await cambiarPassword(passwordActual, passwordNueva);
            navigate('/', { replace: true });
        } catch (err) {
            setError(err.message || 'No se pudo actualizar la contraseña.');
        } finally {
            setEnviando(false);
        }
    }

    function manejarSalida() {
        logout();
        navigate('/login', { replace: true });
    }

    return (
        <div className="center-screen">
            <section className="auth-card">
                <div className="club-stripe" />
                <div className="auth-body">
                    <div className="brand-row">
                        <div className="brand-mark">TK</div>
                        <div>
                            <div className="brand-title">Taekwondo</div>
                            <div className="brand-subtitle">{usuario?.nombre || usuario?.dni}</div>
                        </div>
                    </div>

                    <h1 className="auth-heading">Cambia tu contraseña</h1>
                    <p className="auth-description">
                        Por seguridad, debes sustituir la contraseña inicial antes de acceder al panel.
                    </p>

                    <form className="form-stack" onSubmit={manejarSubmit}>
                        {error && <div className="alert alert-error">{error}</div>}

                        <div className="field">
                            <label htmlFor="passwordActual">Contraseña actual (temporal)</label>
                            <input
                                id="passwordActual"
                                type="password"
                                className="input"
                                autoComplete="current-password"
                                value={passwordActual}
                                onChange={(e) => setPasswordActual(e.target.value)}
                            />
                        </div>

                        <div className="field">
                            <label htmlFor="passwordNueva">Nueva contraseña</label>
                            <input
                                id="passwordNueva"
                                type="password"
                                className="input"
                                autoComplete="new-password"
                                value={passwordNueva}
                                onChange={(e) => setPasswordNueva(e.target.value)}
                            />
                        </div>

                        <div className="field">
                            <label htmlFor="confirmacion">Repite la nueva contraseña</label>
                            <input
                                id="confirmacion"
                                type="password"
                                className="input"
                                autoComplete="new-password"
                                value={confirmacion}
                                onChange={(e) => setConfirmacion(e.target.value)}
                            />
                        </div>

                        <button type="submit" className="btn btn-primary btn-block" disabled={enviando}>
                            {enviando ? 'Guardando...' : 'Guardar nueva contraseña'}
                        </button>
                    </form>

                    <div className="auth-footer-action">
                        <button
                            type="button"
                            className="btn btn-outline btn-block"
                            onClick={manejarSalida}
                        >
                            Cerrar sesión
                        </button>
                    </div>
                </div>
            </section>
        </div>
    );
}