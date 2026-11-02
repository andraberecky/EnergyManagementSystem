import { useEffect, useState } from 'react'
import {
    Button,
    Dialog,
    DialogActions,
    DialogContent,
    DialogTitle,
    MenuItem,
    TextField
} from '@mui/material'
import type { Device, User } from './types.ts'

interface Props {
    device: Device | null
    users: User[]
    onClose: () => void
    onAssign: (username: string) => Promise<boolean>
}

export default function AssignDeviceDialog({
                                               device,
                                               users,
                                               onClose,
                                               onAssign
                                           }: Props) {
    const [username, setUsername] = useState('')
    const [saving, setSaving] = useState(false)

    useEffect(() => {
        if (device) {
            setUsername(device.username ?? '')
        }
    }, [device])

    async function handleAssign() {
        if (!username) return

        setSaving(true)

        try {
            const success = await onAssign(username)

            if (success) {
                onClose()
            }
        } finally {
            setSaving(false)
        }
    }

    return (
        <Dialog
            open={!!device}
            onClose={onClose}
            fullWidth
        >
            <DialogTitle>Assign device</DialogTitle>

            <DialogContent>
                <TextField
                    select
                    fullWidth
                    label="Select user"
                    margin="normal"
                    value={username}
                    onChange={e => setUsername(e.target.value)}
                >
                    {users.map(user => (
                        <MenuItem
                            key={user.username}
                            value={user.username}
                        >
                            {user.username} - {user.name}
                        </MenuItem>
                    ))}
                </TextField>
            </DialogContent>

            <DialogActions>
                <Button onClick={onClose} disabled={saving}>
                    Cancel
                </Button>

                <Button
                    onClick={handleAssign}
                    variant="contained"
                    disabled={!username || saving}
                >
                    {saving ? 'Assigning...' : 'Assign'}
                </Button>
            </DialogActions>
        </Dialog>
    )
}