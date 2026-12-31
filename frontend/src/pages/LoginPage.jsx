import { useState } from 'react';
import { Navigate, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/useAuth.js';

export function LoginPage() {
    const { autenticado, usuario, cargandoSesion, login } = useAuth();
    const navigate = useNavigate();

    const [dni, setDni] = useState('');
    const [password, setPassword] = useState('');
    const [mostrarPassword, setMostrarPassword] = useState(false);
    const [error, setError] = useState('');
    const [enviando, setEnviando] = useState(false);

    if (!cargandoSesion && autenticado) {
        return (
            <Navigate to={usuario?.debeCambiarPassword ? '/cambiar-password' : '/'} replace />
        );
    }

    async function manejarSubmit(event) {
        event.preventDefault();
        setError('');

        const dniLimpio = dni.trim().toUpperCase();
        if (!dniLimpio || !password) {
            setError('Introduce tu DNI y contraseña.');
            return;
        }

        setEnviando(true);
        try {
            const perfil = await login(dniLimpio, password);
            navigate(perfil?.debeCambiarPassword ? '/cambiar-password' : '/', { replace: true });
        } catch (err) {
            setError(err.message || 'No se pudo iniciar sesión.');
        } finally {
            setEnviando(false);
        }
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
                            <div className="brand-subtitle">Acceso interno del club</div>
                        </div>
                    </div>

                    <h1 className="auth-heading">Iniciar sesión</h1>
                    <p className="auth-description">
                        Accede con tu DNI y contraseña personal.
                    </p>

                    <form className="form-stack" onSubmit={manejarSubmit}>
                        {error && <div className="alert alert-error">{error}</div>}

                        <div className="field">
                            <label htmlFor="dni">DNI</label>
                            <input
                                id="dni"
                                type="text"
                                className="input"
                                placeholder="Ej. 22334455D"
                                autoComplete="username"
                                value={dni}
                                onChange={(e) => setDni(e.target.value)}
                                maxLength={9}
                            />
                        </div>

                        <div className="field">
                            <label htmlFor="password">Contraseña</label>
                            <div className="password-wrapper">
                                <input
                                    id="password"
                                    type={mostrarPassword ? 'text' : 'password'}
                                    className="input"
                                    placeholder="Tu contraseña"
                                    autoComplete="current-password"
                                    value={password}
                                    onChange={(e) => setPassword(e.target.value)}
                                />
                                <button
                                    type="button"
                                    className="toggle-password"
                                    onClick={() => setMostrarPassword((prev) => !prev)}
                                >
                                    {mostrarPassword ? 'Ocultar' : 'Ver'}
                                </button>
                            </div>
                        </div>

                        <button type="submit" className="btn btn-primary btn-block" disabled={enviando}>
                            {enviando ? 'Entrando...' : 'Entrar'}
                        </button>
                    </form>
                </div>
            </section>
        </div>
    );
}