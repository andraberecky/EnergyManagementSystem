import { request } from '../../shared/api/client.ts'
import type { AuthResponse, LoginRequest } from './types.ts'

const authErrors = {
    fields: ['username', 'password'],
    notFoundMessage: 'Authentication endpoint not found.',
}

export function login(credentials: LoginRequest): Promise<AuthResponse> {
    return request<AuthResponse>('/auth/login', authErrors, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(credentials),
    })
}
