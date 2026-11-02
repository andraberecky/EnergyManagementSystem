
import { useMemo, useState } from 'react'
import {
    Button,
    Paper,
    Table,
    TableBody,
    TableCell,
    TableContainer,
    TableHead,
    TablePagination,
    TableRow,
    TextField,
    Typography,
} from '@mui/material'
import type { User } from './types.ts'

interface UserTableProps {
    users: User[]
    onEdit: (user: User) => void
    onDelete: (user: User) => void
}

export default function UserTable({
                                      users,
                                      onEdit,
                                      onDelete,
                                  }: UserTableProps) {
    const [search, setSearch] = useState('')
    const [page, setPage] = useState(0)
    const [rowsPerPage, setRowsPerPage] = useState(5)

    const filteredUsers = useMemo(() => {
        const value = search.toLowerCase()

        return users.filter((user) =>
            [
                user.username,
                user.name,
                user.email,
                user.role,
                user.city,
            ].some((field) => field.toLowerCase().includes(value))
        )
    }, [users, search])

    const visibleUsers = filteredUsers.slice(
        page * rowsPerPage,
        page * rowsPerPage + rowsPerPage
    )

    return (
        <Paper sx={{ p: 3 }}>
            <TextField
                fullWidth
                label="Search users"
                value={search}
                onChange={(event) => {
                    setSearch(event.target.value)
                    setPage(0)
                }}
                sx={{ mb: 3 }}
            />

            {filteredUsers.length === 0 ? (
                <Typography color="text.secondary">
                    No users found.
                </Typography>
            ) : (
                <>
                    <TableContainer>
                        <Table>
                            <TableHead>
                                <TableRow>
                                    <TableCell>Username</TableCell>
                                    <TableCell>Name</TableCell>
                                    <TableCell>Email</TableCell>
                                    <TableCell>Role</TableCell>
                                    <TableCell>City</TableCell>
                                    <TableCell align="right">Actions</TableCell>
                                </TableRow>
                            </TableHead>

                            <TableBody>
                                {visibleUsers.map((user) => (
                                    <TableRow key={user.username}>
                                        <TableCell>{user.username}</TableCell>
                                        <TableCell>{user.name}</TableCell>
                                        <TableCell>{user.email}</TableCell>
                                        <TableCell>{user.role}</TableCell>
                                        <TableCell>{user.city}</TableCell>
                                        <TableCell align="right">
                                            <Button
                                                size="small"
                                                onClick={() => onEdit(user)}
                                            >
                                                Edit
                                            </Button>

                                            <Button
                                                size="small"
                                                color="error"
                                                onClick={() => onDelete(user)}
                                            >
                                                Delete
                                            </Button>
                                        </TableCell>
                                    </TableRow>
                                ))}
                            </TableBody>
                        </Table>
                    </TableContainer>

                    <TablePagination
                        component="div"
                        count={filteredUsers.length}
                        page={page}
                        onPageChange={(_, newPage) => setPage(newPage)}
                        rowsPerPage={rowsPerPage}
                        onRowsPerPageChange={(event) => {
                            setRowsPerPage(Number(event.target.value))
                            setPage(0)
                        }}
                        rowsPerPageOptions={[5, 10, 25]}
                    />
                </>
            )}
        </Paper>
    )
}
