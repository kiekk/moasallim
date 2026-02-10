import { Routes, Route, Navigate } from 'react-router-dom';
import LoginPage from '@/pages/LoginPage';
import OAuthCallbackPage from '@/pages/OAuthCallbackPage';
import BudgetBookSelectPage from '@/pages/BudgetBookSelectPage';
import DashboardPage from '@/pages/DashboardPage';
import ProtectedRoute from '@/components/common/ProtectedRoute';

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route path="/oauth2/redirect" element={<OAuthCallbackPage />} />
      <Route
        path="/books"
        element={
          <ProtectedRoute>
            <BudgetBookSelectPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/"
        element={
          <ProtectedRoute>
            <DashboardPage />
          </ProtectedRoute>
        }
      />
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
