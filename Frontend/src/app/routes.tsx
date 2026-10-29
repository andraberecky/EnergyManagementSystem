import { Navigate, Route, Routes } from 'react-router'
import LoginPage from '../features/auth/LoginPage.tsx'
import ClientDevicesPage from '../features/devices/ClientDevicesPage.tsx'
import ProtectedRoute from './ProtectedRoute.tsx'

export default function AppRoutes() {
    return (
        <Routes>
            <Route path="/login" element={<LoginPage />} />

            <Route element={<ProtectedRoute roles={['ADMIN']} />}>
                <Route
                    path="/admin/users"
                />
                <Route
                    path="/admin/devices"
                />
            </Route>

            <Route element={<ProtectedRoute roles={['CLIENT']} />}>
                <Route
                    path="/client/devices"
                    element={<ClientDevicesPage />}
                />
            </Route>

            <Route path="/" element={<Navigate to="/login" replace />} />
            <Route path="/dashboard" element={<Navigate to="/login" replace />} />
            <Route path="*" element={<Navigate to="/login" replace />} />
        </Routes>
    )
}