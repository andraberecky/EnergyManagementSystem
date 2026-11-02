import { useEffect, useState } from 'react'
import {
    Button,
    Dialog,
    DialogActions,
    DialogContent,
    DialogTitle,
    TextField
} from '@mui/material'
import type { Device, DeviceData } from './types.ts'

interface Props {
    open: boolean
    editing: Device | null
    onClose: () => void
    onSave: (data: DeviceData) => Promise<boolean>
}

export default function DeviceForm({
                                       open,
                                       editing,
                                       onClose,
                                       onSave
                                   }: Props) {
    const [name, setName] = useState('')
    const [consumption, setConsumption] = useState('')
    const [location, setLocation] = useState('')
    const [error, setError] = useState('')
    const [saving, setSaving] = useState(false)

    useEffect(() => {
        if (open) {
            setName(editing?.name ?? '')
            setConsumption(
                editing ? String(editing.maximumConsumption) : ''
            )
            setLocation(editing?.location ?? '')
            setError('')
        }
    }, [open, editing])

    async function handleSubmit() {
        const value = Number(consumption)

        if (!name.trim() || !consumption || !Number.isFinite(value) || value <= 0) {
            setError('Enter a valid name and consumption.')
            return
        }

        const data: DeviceData = {
            name: name.trim(),
            maximumConsumption: value,
            location: location.trim() || null
        }

        setSaving(true)
        setError('')

        try {
            const success = await onSave(data)

            if (success) {
                onClose()
            }
        } finally {
            setSaving(false)
        }
    }

    return (
        <Dialog open={open} onClose={onClose} fullWidth>
            <DialogTitle>
                {editing ? 'Edit device' : 'Add device'}
            </DialogTitle>

            <DialogContent>
                <TextField
                    fullWidth
                    label="Name"
                    margin="normal"
                    value={name}
                    onChange={e => setName(e.target.value)}
                />

                <TextField
                    fullWidth
                    label="Maximum consumption"
                    type="number"
                    margin="normal"
                    value={consumption}
                    onChange={e => setConsumption(e.target.value)}
                />

                <TextField
                    fullWidth
                    label="Location"
                    margin="normal"
                    value={location}
                    onChange={e => setLocation(e.target.value)}
                />

                {error && (
                    <div style={{ color: 'red', marginTop: 10 }}>
                        {error}
                    </div>
                )}
            </DialogContent>

            <DialogActions>
                <Button onClick={onClose} disabled={saving}>
                    Cancel
                </Button>

                <Button
                    onClick={handleSubmit}
                    variant="contained"
                    disabled={saving}
                >
                    {saving ? 'Saving...' : 'Save'}
                </Button>
            </DialogActions>
        </Dialog>
    )
}