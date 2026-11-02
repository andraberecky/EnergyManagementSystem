export type UserRole = 'ADMIN' | 'CLIENT'

export interface User {
    username: string
    name: string
    email: string
    role: UserRole
    city: string
}

export type NewUser = User

export type UserFormField = keyof NewUser
