
import { useState } from 'react'
import {
    Button,
    MenuItem,
    Stack,
    TextField,
} from '@mui/material'
import type { FormEvent } from 'react'
import type { NewUser, User, UserRole } from './types.ts'

interface UserFormProps {
    initialUser?: User
    onSubmit: (user: NewUser & { password?: string }) => Promise<void>
    onCancel: () => void
}

export default function UserForm({
                                     initialUser,
                                     onSubmit,
                                     onCancel,
                                 }: UserFormProps) {
    const [username, setUsername] = useState(initialUser?.username ?? '')
    const [name, setName] = useState(initialUser?.name ?? '')
    const [email, setEmail] = useState(initialUser?.email ?? '')
    const [role, setRole] = useState<UserRole>(initialUser?.role ?? 'CLIENT')
    const [city, setCity] = useState(initialUser?.city ?? '')
    const [password, setPassword] = useState('')
    const [loading, setLoading] = useState(false)
    const [error, setError] = useState('')

    async function handleSubmit(event: FormEvent<HTMLFormElement>) {
        event.preventDefault()
        setError('')
        setLoading(true)

        try {
            await onSubmit({
                username: username.trim(),
                name: name.trim(),
                email: email.trim(),
                role,
                city: city.trim(),
                ...(!initialUser ? { password } : {}),
            })
        } catch (err) {
            setError(err instanceof Error ? err.message : 'Something went wrong.')
        } finally {
            setLoading(false)
        }
    }

    return (
        <Stack
            component="form"
            spacing={2}
            onSubmit={handleSubmit}
            sx={{ maxWidth: 500 }}
        >
            <TextField
                label="Username"
                value={username}
                onChange={(event) => setUsername(event.target.value)}
                required
                disabled={Boolean(initialUser)}
            />

            {!initialUser && (
                <TextField
                    label="Password"
                    type="password"
                    value={password}
                    onChange={(event) => setPassword(event.target.value)}
                    required
                    slotProps={{
                        htmlInput: {
                            minLength: 6,
                        },
                    }}
                />
            )}

            <TextField
                label="Full name"
                value={name}
                onChange={(event) => setName(event.target.value)}
                required
            />

            <TextField
                label="Email"
                type="email"
                value={email}
                onChange={(event) => setEmail(event.target.value)}
                required
            />

            <TextField
                select
                label="Role"
                value={role}
                onChange={(event) => setRole(event.target.value as UserRole)}
                required
            >
                <MenuItem value="CLIENT">CLIENT</MenuItem>
                <MenuItem value="ADMIN">ADMIN</MenuItem>
            </TextField>

            <TextField
                label="City"
                value={city}
                onChange={(event) => setCity(event.target.value)}
                required
            />

            {error && (
                <div role="alert" style={{ color: 'red' }}>
                    {error}
                </div>
            )}

            <Stack direction="row" spacing={2}>
                <Button type="submit" variant="contained" disabled={loading}>
                    {loading ? 'Saving...' : initialUser ? 'Update user' : 'Create user'}
                </Button>

                <Button type="button" onClick={onCancel} disabled={loading}>
                    Cancel
                </Button>
            </Stack>
        </Stack>
    )
}
