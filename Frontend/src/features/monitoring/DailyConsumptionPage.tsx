import { useEffect, useState } from 'react'
import {
    Alert,
    Box,
    CircularProgress,
    FormControl,
    InputLabel,
    MenuItem,
    Paper,
    Select,
    TextField,
    Typography
} from '@mui/material'
import {
    CartesianGrid,
    Line,
    LineChart,
    ResponsiveContainer,
    Tooltip,
    XAxis,
    YAxis
} from 'recharts'

import { useAuth } from '../auth/AuthContext.tsx'
import { getDevicesByUser } from '../devices/api.ts'
import type { Device } from '../devices/types.ts'
import { getDailyConsumption } from './api.ts'
import type { HourlyConsumption } from './types.ts'

export default function DailyConsumptionPage() {
    const { user } = useAuth()
    const username = user?.username

    const [devices, setDevices] = useState<Device[]>([])
    const [selectedDevice, setSelectedDevice] = useState<number | ''>('')
    const [date, setDate] = useState('2026-11-17')
    const [consumption, setConsumption] = useState<HourlyConsumption[]>([])

    const [devicesLoading, setDevicesLoading] = useState(true)
    const [dataLoading, setDataLoading] = useState(false)
    const [error, setError] = useState('')

    useEffect(() => {
        let cancelled = false

        async function loadDevices() {
            if (!username) {
                setError('Unable to identify the authenticated user.')
                setDevicesLoading(false)
                return
            }

            try {
                setDevicesLoading(true)
                setError('')

                const result = await getDevicesByUser(username)

                if (!cancelled) {
                    setDevices(result)

                    if (result.length > 0) {
                        setSelectedDevice(result[0].id)
                    }
                }
            } catch (err) {
                if (!cancelled) {
                    setError(
                        err instanceof Error
                            ? err.message
                            : 'Failed to load devices.'
                    )
                }
            } finally {
                if (!cancelled) {
                    setDevicesLoading(false)
                }
            }
        }

        loadDevices()

        return () => {
            cancelled = true
        }
    }, [username])

    useEffect(() => {
        let cancelled = false

        async function loadConsumption() {
            if (selectedDevice === '' || !date) {
                setConsumption([])
                setDataLoading(false)
                return
            }

            try {
                setDataLoading(true)
                setError('')

                const result = await getDailyConsumption(
                    selectedDevice,
                    date
                )

                console.log('Selected device ID:', selectedDevice)
                console.log('Selected date:', date)
                console.log('Consumption API response:', result)

                if (!cancelled) {
                    setConsumption(result)
                }
            } catch (err) {
                if (!cancelled) {
                    setConsumption([])
                    setError(
                        err instanceof Error
                            ? err.message
                            : 'Failed to load consumption data.'
                    )
                }
            } finally {
                if (!cancelled) {
                    setDataLoading(false)
                }
            }
        }

        loadConsumption()

        return () => {
            cancelled = true
        }
    }, [selectedDevice, date])

    const totalConsumption = consumption.reduce(
        (total, item) => total + item.consumption,
        0
    )

    return (
        <Box sx={{ maxWidth: 1100, mx: 'auto', p: { xs: 2, md: 4 } }}>
            <Typography variant="h4" sx={{ mb: 1 }}>
                Daily Consumption
            </Typography>

            <Typography color="text.secondary" sx={{ mb: 3 }}>
                View the hourly energy consumption of your devices.
            </Typography>

            {devicesLoading && (
                <Box sx={{ display: 'flex', alignItems: 'center', gap: 2 }}>
                    <CircularProgress size={24} />
                    <Typography>Loading devices...</Typography>
                </Box>
            )}

            {!devicesLoading && devices.length === 0 && !error && (
                <Alert severity="info">
                    No devices are assigned to your account.
                </Alert>
            )}

            {!devicesLoading && devices.length > 0 && (
                <>
                    <Box
                        sx={{
                            display: 'flex',
                            flexDirection: { xs: 'column', sm: 'row' },
                            gap: 2,
                            mb: 3
                        }}
                    >
                        <FormControl fullWidth>
                            <InputLabel id="device-select-label">
                                Device
                            </InputLabel>

                            <Select
                                labelId="device-select-label"
                                value={selectedDevice}
                                label="Device"
                                onChange={(event) =>
                                    setSelectedDevice(Number(event.target.value))
                                }
                            >
                                {devices.map(device => (
                                    <MenuItem
                                        key={device.id}
                                        value={device.id}
                                    >
                                        {device.name}
                                    </MenuItem>
                                ))}
                            </Select>
                        </FormControl>

                        <TextField
                            fullWidth
                            type="date"
                            label="Date"
                            value={date}
                            onChange={(event) => setDate(event.target.value)}
                            slotProps={{
                                inputLabel: { shrink: true }
                            }}
                        />
                    </Box>

                    {error && (
                        <Alert severity="error" sx={{ mb: 3 }}>
                            {error}
                        </Alert>
                    )}

                    <Paper variant="outlined" sx={{ p: 3, borderRadius: 2 }}>
                        <Typography variant="h6" sx={{ mb: 1 }}>
                            Hourly consumption
                        </Typography>

                        <Typography color="text.secondary" sx={{ mb: 3 }}>
                            Total daily consumption: {totalConsumption.toFixed(2)}
                        </Typography>

                        {dataLoading ? (
                            <Box sx={{ display: 'flex', justifyContent: 'center', p: 5 }}>
                                <CircularProgress />
                            </Box>
                        ) : (
                            <Box sx={{ width: '100%', height: 350 }}>
                                <ResponsiveContainer width="100%" height="100%">
                                    <LineChart
                                        data={consumption}
                                        margin={{
                                            top: 10,
                                            right: 20,
                                            left: 10,
                                            bottom: 10
                                        }}
                                    >
                                        <CartesianGrid strokeDasharray="3 3" />
                                        <XAxis dataKey="hour" />
                                        <YAxis />
                                        <Tooltip />
                                        <Line
                                            type="monotone"
                                            dataKey="consumption"
                                            name="Consumption"
                                            stroke="#1976d2"
                                            strokeWidth={2}
                                            dot={true}
                                        />
                                    </LineChart>
                                </ResponsiveContainer>
                            </Box>
                        )}
                    </Paper>
                </>
            )}
        </Box>
    )
}