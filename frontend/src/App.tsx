import { BrowserRouter, Route, Routes } from 'react-router-dom';
import { AuthProvider } from './auth/AuthContext';
import ProtectedRoute from './auth/ProtectedRoute';
import Layout from './components/Layout';
import { ToastProvider } from './components/ui/ToastProvider';
import IntegrationsPage from './pages/IntegrationsPage';
import LoginPage from './pages/LoginPage';
import ScenarioDetailPage from './pages/ScenarioDetailPage';
import OrdersPage from './pages/OrdersPage';
import ScenariosPage from './pages/ScenariosPage';
import RunsPage from './pages/RunsPage';

export default function App() {
  return (
    <ToastProvider>
      <AuthProvider>
        <BrowserRouter>
          <Routes>
            <Route path="/login" element={<LoginPage />} />
            <Route
              element={
                <ProtectedRoute>
                  <Layout />
                </ProtectedRoute>
              }
            >
              <Route path="/" element={<ScenariosPage />} />
              <Route path="/scenarios/:id" element={<ScenarioDetailPage />} />
              <Route path="/runs" element={<RunsPage />} />
              <Route path="/orders" element={<OrdersPage />} />
              <Route path="/integrations" element={<IntegrationsPage />} />
            </Route>
          </Routes>
        </BrowserRouter>
      </AuthProvider>
    </ToastProvider>
  );
}
