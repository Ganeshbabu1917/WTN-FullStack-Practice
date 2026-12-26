import AdminManagementPage from './pages/admin/AdminManagementPage'
import AdminDashboard from './pages/admin/AdminDashboard'
import NotificationsPage from './pages/customer/NotificationsPage'
import TransactionsPage from './pages/customer/TransactionsPage'
import BeneficiariesPage from './pages/customer/BeneficiariesPage'
import MoneyPage from './pages/customer/MoneyPage'
import AccountsPage from './pages/customer/AccountsPage'
import {
  BrowserRouter,
  Routes,
  Route,
  Navigate
} from 'react-router-dom'

import { Toaster } from 'react-hot-toast'

import { AuthProvider } from './context/AuthContext'
import ProtectedRoute from './routes/ProtectedRoute'
import CustomerProfileGuard from './routes/CustomerProfileGuard'
import AppLayout from './components/layout/AppLayout'
import PlaceholderPage from './components/common/PlaceholderPage'
import LoginPage from './pages/auth/LoginPage'
import RegisterPage from './pages/auth/RegisterPage'
import ProfilePage from './pages/customer/ProfilePage'
import CustomerDashboard from './pages/customer/CustomerDashboard'

import {
  customerNavigation,
  adminNavigation
} from './utils/navigation'

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>

        <Toaster position="top-right" />

        <Routes>
          <Route path="/" element={<Navigate to="/login" replace />} />

          <Route path="/login" element={<LoginPage />} />

          <Route path="/register" element={<RegisterPage />} />

          <Route element={<ProtectedRoute role="CUSTOMER" />}>

            <Route path="/customer" element={<AppLayout />}>

              <Route element={<CustomerProfileGuard />}>

                <Route index element={<Navigate to="dashboard" replace />} />

                <Route
                  path="dashboard"
                  element={<CustomerDashboard />}
                />

                <Route
                  path="profile"
                  element={<ProfilePage />}
                />

                                <Route
                  path="accounts"
                  element={<AccountsPage />}
                />

                                <Route
                  path="deposit"
                  element={<MoneyPage key="deposit" mode="deposit" />}
                />

                <Route
                  path="withdraw"
                  element={<MoneyPage key="withdraw" mode="withdraw" />}
                />

                <Route
                  path="transfer"
                  element={<MoneyPage key="transfer" mode="transfer" />}
                />

                                <Route
                  path="beneficiaries"
                  element={<BeneficiariesPage />}
                />

                <Route
                  path="transactions"
                  element={<TransactionsPage />}
                />

                <Route
                  path="notifications"
                  element={<NotificationsPage />}
                />

                {customerNavigation
                  .filter(item =>
                    !['dashboard', 'profile', 'accounts', 'deposit', 'withdraw', 'transfer', 'beneficiaries', 'transactions', 'notifications'].includes(item.path)
                  )
                  .map(item => (
                    <Route
                      key={item.path}
                      path={item.path}
                      element={<PlaceholderPage title={item.label} />}
                    />
                  ))
                }

              </Route>

            </Route>
          </Route>

          <Route element={<ProtectedRoute role="ADMIN" />}>

            <Route path="/admin" element={<AppLayout />}>

              <Route index element={<Navigate to="dashboard" replace />} />

              <Route path="dashboard"
                element={<AdminDashboard />} />

              <Route path="customers"
                element={<AdminManagementPage key="customers" mode="customers" />} />

              <Route path="accounts"
                element={<AdminManagementPage key="accounts" mode="accounts" />} />

              <Route path="transactions"
                element={<AdminManagementPage key="transactions" mode="transactions" />} />

              <Route path="transfers"
                element={<AdminManagementPage key="transfers" mode="transfers" />} />

              <Route path="notifications"
                element={<AdminManagementPage key="notifications" mode="notifications" />} />

              <Route path="reports"
                element={<AdminDashboard key="reports" reportsOnly />} />

            </Route>
          </Route>

          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>

      </AuthProvider>
    </BrowserRouter>
  )
}




