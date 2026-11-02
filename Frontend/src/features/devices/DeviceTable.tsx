import {
    Button,
    Paper,
    Table,
    TableBody,
    TableCell,
    TableHead,
    TableRow
} from '@mui/material'
import type { Device } from './types.ts'

interface Props {
    devices: Device[]
    onEdit: (device: Device) => void
    onAssign: (device: Device) => void
    onUnassign: (id: number) => void
    onDelete: (id: number) => void
}

export default function DeviceTable({
                                        devices,
                                        onEdit,
                                        onAssign,
                                        onUnassign,
                                        onDelete
                                    }: Props) {
    return (
        <Paper sx={{ mt: 3, overflowX: 'auto' }}>
            <Table>
                <TableHead>
                    <TableRow>
                        <TableCell>ID</TableCell>
                        <TableCell>Name</TableCell>
                        <TableCell>Consumption</TableCell>
                        <TableCell>Location</TableCell>
                        <TableCell>User</TableCell>
                        <TableCell>Actions</TableCell>
                    </TableRow>
                </TableHead>

                <TableBody>
                    {devices.map(device => (
                        <TableRow key={device.id}>
                            <TableCell>{device.id}</TableCell>
                            <TableCell>{device.name}</TableCell>
                            <TableCell>
                                {device.maximumConsumption}
                            </TableCell>
                            <TableCell>
                                {device.location || '-'}
                            </TableCell>
                            <TableCell>
                                {device.username || 'Not assigned'}
                            </TableCell>
                            <TableCell>
                                <Button
                                    size="small"
                                    onClick={() => onEdit(device)}
                                >
                                    Edit
                                </Button>

                                <Button
                                    size="small"
                                    onClick={() => onAssign(device)}
                                >
                                    Assign
                                </Button>

                                {device.username && (
                                    <Button
                                        size="small"
                                        color="warning"
                                        onClick={() => onUnassign(device.id)}
                                    >
                                        Unassign
                                    </Button>
                                )}

                                <Button
                                    size="small"
                                    color="error"
                                    onClick={() => onDelete(device.id)}
                                >
                                    Delete
                                </Button>
                            </TableCell>
                        </TableRow>
                    ))}
                </TableBody>
            </Table>
        </Paper>
    )
}