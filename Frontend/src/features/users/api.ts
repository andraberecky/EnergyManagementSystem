import { request } from '../../shared/api/client.ts'
import type { NewUser, User, UserRole } from './types.ts'

const userErrors = {
    fields: ['username', 'name', 'email', 'role', 'city'],
    notFoundMessage: 'The requested user does not exist.',
}

export interface RegisterUserRequest {
    username: string
    password: string
    name: string
    email: string
    city: string
    role: UserRole
}

export function listUsers(): Promise<User[]> {
    return request<User[]>('/users', userErrors)
}

export function getUser(username: string): Promise<User> {
    return request<User>(
        `/users/${encodeURIComponent(username)}`,
        userErrors
    )
}

export function registerUser(user: RegisterUserRequest): Promise<unknown> {
    return request<unknown>('/auth/register', {
        fields: ['username', 'password', 'name', 'email', 'city', 'role'],
        notFoundMessage: 'The registration endpoint could not be found.',
    }, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(user),
    })
}

export function updateUser(
    username: string,
    user: NewUser
): Promise<User> {
    return request<User>(
        `/users/${encodeURIComponent(username)}`,
        userErrors,
        {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(user),
        }
    )
}

export function deleteUser(username: string): Promise<void> {
    return request<void>(
        `/users/${encodeURIComponent(username)}`,
        userErrors,
        { method: 'DELETE' }
    )
}