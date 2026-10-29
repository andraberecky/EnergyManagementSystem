export type UserRole = 'ADMIN' | 'CLIENT'

export interface LoginRequest {
    username: string
    password: string
}

export interface AuthResponse {
    token: string
    username: string
    role: UserRole
}

export interface AuthUser {
    username: string
    role: UserRole
}
