import { useEffect, useState } from 'react'
import {
    Alert,
    Box,
    CircularProgress,
    Paper,
    Stack,
    Typography,
} from '@mui/material'
import { request } from '../../shared/api/client.ts'
import { useAuth } from '../auth/AuthContext.tsx'

interface Device {
    id: number
    name: string
    maximumConsumption: number
    location: string | null
    username: string | null
}

export default function ClientDevicesPage() {
    const { user } = useAuth()
    const username = user?.username

    const [devices, setDevices] = useState<Device[]>([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')

    useEffect(() => {
        let cancelled = false

        async function loadDevices() {
            if (!username) {
                setError('Unable to identify the authenticated user.')
                setLoading(false)
                return
            }

            try {
                setLoading(true)
                setError('')

                const result = await request<Device[]>(
                    `/devices/user/${encodeURIComponent(username)}`,
                    {
                        fields: [],
                        notFoundMessage:
                            'The devices endpoint could not be found.',
                    },
                )

                if (!cancelled) {
                    setDevices(result)
                }
            } catch (err) {
                if (!cancelled) {
                    setError(
                        err instanceof Error
                            ? err.message
                            : 'Failed to load devices.',
                    )
                }
            } finally {
                if (!cancelled) {
                    setLoading(false)
                }
            }
        }

        loadDevices()

        return () => {
            cancelled = true
        }
    }, [username])

    return (
        <Box sx={{ maxWidth: 1000, mx: 'auto', p: { xs: 2, md: 4 } }}>
            <Typography variant="h4" sx={{ mb: 1 }}>
                My Devices
            </Typography>

            <Typography color="text.secondary" sx={{ mb: 3 }}>
                These are the devices assigned to your account.
            </Typography>

            {loading && (
                <Box
                    sx={{
                        display: 'flex',
                        flexDirection: 'row',
                        alignItems: 'center',
                        gap: 2,
                    }}
                >
                    <CircularProgress size={24} />
                    <Typography>Loading devices...</Typography>
                </Box>
            )}

            {!loading && error && (
                <Alert severity="error">{error}</Alert>
            )}

            {!loading && !error && devices.length === 0 && (
                <Alert severity="info">
                    No devices are assigned to your account.
                </Alert>
            )}

            {!loading && !error && devices.length > 0 && (
                <Stack spacing={2}>
                    {devices.map((device) => (
                        <Paper
                            key={device.id}
                            variant="outlined"
                            sx={{ p: 3, borderRadius: 2 }}
                        >
                            <Typography variant="h6" sx={{ mb: 2 }}>
                                {device.name}
                            </Typography>

                            <Stack spacing={1}>
                                <Typography>
                                    <strong>ID:</strong> {device.id}
                                </Typography>

                                <Typography>
                                    <strong>Maximum consumption:</strong>{' '}
                                    {device.maximumConsumption}
                                </Typography>

                                <Typography>
                                    <strong>Location:</strong>{' '}
                                    {device.location || 'Not specified'}
                                </Typography>
                            </Stack>
                        </Paper>
                    ))}
                </Stack>
            )}
        </Box>
    )
}