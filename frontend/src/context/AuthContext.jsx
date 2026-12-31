import { useCallback, useEffect, useState } from 'react';
import { apiRequest, clearToken, getToken, setToken } from '../services/api.js';
import { AuthContext } from './useAuth.js';

export function AuthProvider({ children }) {
    const [usuario, setUsuario] = useState(null);
    const [cargandoSesion, setCargandoSesion] = useState(true);

    useEffect(() => {
        let activo = true;

        async function validarSesion() {
            const token = getToken();
            if (!token) {
                if (activo) {
                    setUsuario(null);
                    setCargandoSesion(false);
                }
                return;
            }

            try {
                const perfil = await apiRequest('/usuarios/me');
                if (activo) {
                    setUsuario(perfil);
                }
            } catch (error) {
                if (error.status === 401 || error.status === 403) {
                    clearToken();
                }
                if (activo) {
                    setUsuario(null);
                }
            } finally {
                if (activo) {
                    setCargandoSesion(false);
                }
            }
        }

        validarSesion();

        return () => {
            activo = false;
        };
    }, []);

    const login = useCallback(async (dni, password) => {
        const data = await apiRequest('/usuarios/login', {
            method: 'POST',
            auth: false,
            body: { dni, password },
        });
        setToken(data.token);
        setUsuario(data.usuario);
        return data.usuario;
    }, []);

    const cambiarPassword = useCallback(async (passwordActual, passwordNueva) => {
        const data = await apiRequest('/usuarios/cambiar-password', {
            method: 'POST',
            body: { passwordActual, passwordNueva },
        });
        setToken(data.token);
        setUsuario(data.usuario);
        return data.usuario;
    }, []);

    const logout = useCallback(() => {
        clearToken();
        setUsuario(null);
    }, []);

    const valor = {
        usuario,
        cargandoSesion,
        autenticado: Boolean(usuario),
        esPsicologa: usuario?.rol === 'PSICOLOGA',
        login,
        cambiarPassword,
        logout,
    };

    return <AuthContext.Provider value={valor}>{children}</AuthContext.Provider>;
}