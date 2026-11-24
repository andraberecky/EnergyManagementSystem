import { Navigate, Route, Routes } from 'react-router'
import LoginPage from '../features/auth/LoginPage.tsx'
import ClientDevicesPage from '../features/devices/ClientDevicesPage.tsx'
import UsersPage from '../features/users/UsersPage.tsx'
import ProtectedRoute from './ProtectedRoute.tsx'
import DevicePage from '../features/devices/DevicePage.tsx'
import DailyConsumptionPage from '../features/monitoring/DailyConsumptionPage.tsx'

export default function AppRoutes() {
    return (
        <Routes>
            <Route path="/login" element={<LoginPage />} />

            <Route path="/admin" element={<Navigate to="/client/devices" replace />} />
            <Route path="/admin/" element={<Navigate to="/client/devices" replace />} />

            <Route path="/client" element={<Navigate to="/client/devices" replace />} />
            <Route path="/client/" element={<Navigate to="/client/devices" replace />} />

            <Route element={<ProtectedRoute roles={['ADMIN']} />}>
                <Route path="/admin/users" element={<UsersPage />} />
                <Route path="/admin/devices" element={<DevicePage />} />
            </Route>

            <Route element={<ProtectedRoute roles={['CLIENT']} />}>
                <Route path="/client/devices" element={<ClientDevicesPage />} />
                <Route path="/client/consumption" element={<DailyConsumptionPage />} />
            </Route>

            <Route path="/" element={<Navigate to="/login" replace />} />
            <Route path="/dashboard" element={<Navigate to="/login" replace />} />
            <Route path="*" element={<Navigate to="/login" replace />} />
        </Routes>
    )
}
