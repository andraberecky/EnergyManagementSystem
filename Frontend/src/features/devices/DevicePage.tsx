import { useEffect, useState } from 'react'
import {
    Alert,
    Box,
    Button,
    CircularProgress,
    Typography
} from '@mui/material'

import DeviceTable from './DeviceTable.tsx'
import DeviceForm from './DeviceForm.tsx'
import AssignDeviceDialog from './AssignDeviceDialog.tsx'

import {
    getDevices,
    getUsers,
    createDevice,
    updateDevice,
    deleteDevice,
    assignDevice,
    unassignDevice
} from './api.ts'

import type { Device, DeviceData, User } from './types.ts'

export default function DevicePage() {
    const [devices, setDevices] = useState<Device[]>([])
    const [users, setUsers] = useState<User[]>([])

    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')
    const [success, setSuccess] = useState('')

    const [open, setOpen] = useState(false)
    const [editing, setEditing] = useState<Device | null>(null)
    const [assigning, setAssigning] = useState<Device | null>(null)

    async function loadData() {
        try {
            setLoading(true)

            const [devicesResult, usersResult] = await Promise.all([
                getDevices(),
                getUsers()
            ])

            setDevices(devicesResult)
            setUsers(usersResult)
            setError('')
        } catch (e) {
            setError(
                e instanceof Error ? e.message : 'Loading failed.'
            )
        } finally {
            setLoading(false)
        }
    }

    useEffect(() => {
        loadData()
    }, [])

    function openForm(device?: Device) {
        setEditing(device ?? null)
        setOpen(true)
        setError('')
        setSuccess('')
    }

    async function handleSave(data: DeviceData): Promise<boolean> {
        try {
            if (editing) {
                await updateDevice(editing.id, data)
                setSuccess('Device updated.')
            } else {
                await createDevice(data)
                setSuccess('Device created.')
            }

            setError('')
            await loadData()

            return true
        } catch (e) {
            setError(
                e instanceof Error ? e.message : 'Save failed.'
            )

            return false
        }
    }

    async function handleDelete(id: number) {
        if (!window.confirm('Are you sure you want to delete this device?')) {
            return
        }

        try {
            await deleteDevice(id)

            setSuccess('Device deleted.')
            setError('')

            await loadData()
        } catch (e) {
            setError(
                e instanceof Error ? e.message : 'Delete failed.'
            )
        }
    }

    async function handleAssign(username: string): Promise<boolean> {
        if (!assigning) return false

        try {
            await assignDevice(assigning.id, username)

            setSuccess('Device assigned.')
            setError('')

            await loadData()

            return true
        } catch (e) {
            setError(
                e instanceof Error ? e.message : 'Assignment failed.'
            )

            return false
        }
    }

    async function handleUnassign(id: number) {
        try {
            await unassignDevice(id)

            setSuccess('Device unassigned.')
            setError('')

            await loadData()
        } catch (e) {
            setError(
                e instanceof Error ? e.message : 'Unassign failed.'
            )
        }
    }

    return (
        <Box sx={{ maxWidth: 1200, mx: 'auto', p: 3 }}>
            <Typography variant="h4">
                Device Management
            </Typography>

            <Typography color="text.secondary" sx={{ mb: 2 }}>
                Manage devices and assign them to users.
            </Typography>

            <Button
                variant="contained"
                onClick={() => openForm()}
            >
                Add device
            </Button>

            {error && (
                <Alert severity="error" sx={{ my: 2 }}>
                    {error}
                </Alert>
            )}

            {success && (
                <Alert severity="success" sx={{ my: 2 }}>
                    {success}
                </Alert>
            )}

            {loading ? (
                <CircularProgress sx={{ mt: 3 }} />
            ) : (
                <DeviceTable
                    devices={devices}
                    onEdit={openForm}
                    onAssign={setAssigning}
                    onUnassign={handleUnassign}
                    onDelete={handleDelete}
                />
            )}

            <DeviceForm
                open={open}
                editing={editing}
                onClose={() => setOpen(false)}
                onSave={handleSave}
            />

            <AssignDeviceDialog
                device={assigning}
                users={users}
                onClose={() => setAssigning(null)}
                onAssign={handleAssign}
            />
        </Box>
    )
}