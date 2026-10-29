import {
    createContext,
    useContext,
    useState,
} from 'react'
import type { ReactNode } from 'react'
import { login as loginApi } from './api.ts'
import type { AuthUser, LoginRequest } from './types.ts'

interface AuthContextValue {
    user: AuthUser | null
    login: (credentials: LoginRequest) => Promise<void>
    logout: () => void
}

const AuthContext = createContext<AuthContextValue | null>(null)

function getStoredUser(): AuthUser | null {
    const token = localStorage.getItem('token')
    const username = localStorage.getItem('username')
    const role = localStorage.getItem('role')

    if (
        !token ||
        !username ||
        (role !== 'ADMIN' && role !== 'CLIENT')
    ) {
        return null
    }

    return { username, role }
}

export function AuthProvider({ children }: { children: ReactNode }) {
    const [user, setUser] = useState<AuthUser | null>(getStoredUser)

    async function login(credentials: LoginRequest) {
        const response = await loginApi(credentials)

        if (
            !response.token ||
            !response.username ||
            (response.role !== 'ADMIN' && response.role !== 'CLIENT')
        ) {
            throw new Error('Invalid authentication response.')
        }

        localStorage.setItem('token', response.token)
        localStorage.setItem('username', response.username)
        localStorage.setItem('role', response.role)

        setUser({
            username: response.username,
            role: response.role,
        })
    }

    function logout() {
        localStorage.removeItem('token')
        localStorage.removeItem('username')
        localStorage.removeItem('role')
        setUser(null)
    }

    return (
        <AuthContext.Provider value={{ user, login, logout }}>
            {children}
        </AuthContext.Provider>
    )
}

export function useAuth() {
    const context = useContext(AuthContext)

    if (!context) {
        throw new Error('useAuth must be used inside AuthProvider.')
    }

    return context
}
