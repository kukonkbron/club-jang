import { Navigate, Route, Routes } from 'react-router-dom';
import { AppLayout } from './components/AppLayout.jsx';
import { RutaCambioPassword, RutaProtegida } from './components/RutaProtegida.jsx';
import { CambiarPasswordPage } from './pages/CambiarPasswordPage.jsx';
import { CarpetaDetallePage } from './pages/CarpetaDetallePage.jsx';
import { CompetidorDetallePage } from './pages/CompetidorDetallePage.jsx';
import { CompetidoresPage } from './pages/CompetidoresPage.jsx';
import { InicioPage } from './pages/InicioPage.jsx';
import { LoginPage } from './pages/LoginPage.jsx';
import { ModuloPendientePage } from './pages/ModuloPendientePage.jsx';
import { AgendaPage } from './pages/AgendaPage.jsx';

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />

      <Route
        path="/cambiar-password"
        element={
          <RutaCambioPassword>
            <CambiarPasswordPage />
          </RutaCambioPassword>
        }
      />

      <Route
        element={
          <RutaProtegida>
            <AppLayout />
          </RutaProtegida>
        }
      >
        <Route path="/" element={<InicioPage />} />
        <Route path="/competidores" element={<CompetidoresPage />} />
        <Route path="/competidores/:competidorId" element={<CompetidorDetallePage />} />
        <Route
          path="/competidores/:competidorId/carpetas/:carpetaId"
          element={<CarpetaDetallePage />}
        />
        <Route path="/carpetas/:carpetaId" element={<CarpetaDetallePage />} />
        <Route
          path="/intervenciones"
          element={<ModuloPendientePage titulo="Intervenciones" />}
        />
        <Route
          path="/evolucion"
          element={<ModuloPendientePage titulo="Evolución de la planificación" />}
        />
        <Route
          path="/agenda"
          element={
            <RutaProtegida soloPsicologa>
              <AgendaPage />
            </RutaProtegida>
          }
        />
      </Route>

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}