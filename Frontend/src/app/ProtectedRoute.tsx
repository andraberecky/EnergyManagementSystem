import { Navigate, Outlet, useLocation } from 'react-router'
import { useAuth } from '../features/auth/AuthContext'
import type { UserRole } from '../features/auth/types.ts'

export default function ProtectedRoute({
                                           roles,
                                       }: {
    roles?: UserRole[]
}) {
    const { user } = useAuth()
    const location = useLocation()

    if (!user) {
        return <Navigate to="/login" replace state={{ from: location }} />
    }

    if (roles && !roles.includes(user.role)) {
        return (
            <Navigate
                to={user.role === 'ADMIN' ? '/admin/users' : '/client/devices'}
                replace
            />
        )
    }

    return <Outlet />
}
