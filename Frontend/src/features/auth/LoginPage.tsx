import { useState } from 'react'
import type { FormEvent } from 'react'
import {
    Alert,
    Box,
    Button,
    CircularProgress,
    Paper,
    Stack,
    TextField,
    Typography,
} from '@mui/material'
import { useLocation, useNavigate } from 'react-router'
import { useAuth } from './AuthContext'

export default function LoginPage() {
    const { login } = useAuth()
    const navigate = useNavigate()
    const location = useLocation()

    const [username, setUsername] = useState('')
    const [password, setPassword] = useState('')
    const [error, setError] = useState('')
    const [loading, setLoading] = useState(false)

    async function handleSubmit(event: FormEvent<HTMLFormElement>) {
        event.preventDefault()
        setError('')
        setLoading(true)

        try {
            await login({ username: username.trim(), password })

            const from = (
                location.state as { from?: { pathname?: string } } | null
            )?.from?.pathname

            const role = localStorage.getItem('role')

            const destination =
                from ??
                (role === 'ADMIN' ? '/admin/users' : '/client/devices')

            navigate(destination, { replace: true })
        } catch {
            setError('Login failed. Check your username and password.')
        } finally {
            setLoading(false)
        }
    }

    return (
        <Box sx={{ maxWidth: 420, mx: 'auto', mt: { xs: 3, sm: 8 } }}>
            <Paper variant="outlined" sx={{ p: { xs: 3, sm: 4 } }}>
                <Stack spacing={3} component="form" onSubmit={handleSubmit}>
                    <Box>
                        <Typography variant="h4" sx={{ fontWeight: 700 }}>
                            Energy Management
                        </Typography>
                        <Typography color="text.secondary" sx={{ mt: 1 }}>
                            Sign in to manage your energy devices.
                        </Typography>
                    </Box>

                    {error && <Alert severity="error">{error}</Alert>}

                    <TextField
                        label="Username"
                        value={username}
                        onChange={(event) => setUsername(event.target.value)}
                        autoComplete="username"
                        required
                        fullWidth
                    />

                    <TextField
                        label="Password"
                        type="password"
                        value={password}
                        onChange={(event) => setPassword(event.target.value)}
                        autoComplete="current-password"
                        required
                        fullWidth
                    />

                    <Button
                        type="submit"
                        variant="contained"
                        size="large"
                        disabled={loading}
                    >
                        {loading ? (
                            <CircularProgress size={24} color="inherit" />
                        ) : (
                            'Sign in'
                        )}
                    </Button>
                </Stack>
            </Paper>
        </Box>
    )
}
