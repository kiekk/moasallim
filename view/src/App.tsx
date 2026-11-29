import { Routes, Route, Navigate } from 'react-router-dom';
import LoginPage from '@/pages/LoginPage';
import OAuthCallbackPage from '@/pages/OAuthCallbackPage';
import BudgetBookSelectPage from '@/pages/BudgetBookSelectPage';
import DashboardPage from '@/pages/DashboardPage';
import MaintenanceFeePage from '@/pages/MaintenanceFeePage';
import FoodWastePage from '@/pages/FoodWastePage';
import SettingsPage from '@/pages/SettingsPage';
import CategoryPage from '@/pages/CategoryPage';
import BudgetPage from '@/pages/BudgetPage';
import ProtectedRoute from '@/components/common/ProtectedRoute';
import InviteJoinPage from '@/pages/InviteJoinPage';
import MembersPage from '@/pages/MembersPage';
import RecurringPage from '@/pages/RecurringPage';
import GoalsPage from '@/pages/GoalsPage';
import AnnualDashboardPage from '@/pages/AnnualDashboardPage';
import AssetsPage from '@/pages/AssetsPage';
import AnalysisPage from '@/pages/AnalysisPage';
import MorePage from '@/pages/MorePage';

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
      <Route
        path="/maintenance"
        element={
          <ProtectedRoute>
            <MaintenanceFeePage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/food-waste"
        element={
          <ProtectedRoute>
            <FoodWastePage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/settings"
        element={
          <ProtectedRoute>
            <SettingsPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/categories"
        element={
          <ProtectedRoute>
            <CategoryPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/budgets"
        element={
          <ProtectedRoute>
            <BudgetPage />
          </ProtectedRoute>
        }
      />
      <Route path="/invite/:inviteCode" element={<InviteJoinPage />} />
      <Route
        path="/members"
        element={
          <ProtectedRoute>
            <MembersPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/recurring"
        element={
          <ProtectedRoute>
            <RecurringPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/goals"
        element={
          <ProtectedRoute>
            <GoalsPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/annual"
        element={
          <ProtectedRoute>
            <AnnualDashboardPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/assets"
        element={
          <ProtectedRoute>
            <AssetsPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/analysis"
        element={
          <ProtectedRoute>
            <AnalysisPage />
          </ProtectedRoute>
        }
      />
      <Route
        path="/more"
        element={
          <ProtectedRoute>
            <MorePage />
          </ProtectedRoute>
        }
      />
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
