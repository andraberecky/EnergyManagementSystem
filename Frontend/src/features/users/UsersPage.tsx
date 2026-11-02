
import { useEffect, useState } from 'react'
import {
    Alert,
    Box,
    Button,
    CircularProgress,
    Dialog,
    DialogContent,
    DialogTitle,
    Typography,
} from '@mui/material'
import UserTable from './UserTable.tsx'
import UserForm from './UserForm.tsx'
import {
    registerUser,
    deleteUser,
    listUsers,
    updateUser,
} from './api.ts'
import type { NewUser, User } from './types.ts'

export default function UsersPage() {
    const [users, setUsers] = useState<User[]>([])
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState('')
    const [selectedUser, setSelectedUser] = useState<User | null>(null)
    const [formOpen, setFormOpen] = useState(false)

    async function loadUsers() {
        setLoading(true)
        setError('')

        try {
            const data = await listUsers()
            setUsers(data)
        } catch (err) {
            setError(err instanceof Error ? err.message : 'Could not load users.')
        } finally {
            setLoading(false)
        }
    }

    useEffect(() => {
        void loadUsers()
    }, [])

    function openCreateForm() {
        setSelectedUser(null)
        setFormOpen(true)
    }

    function openEditForm(user: User) {
        setSelectedUser(user)
        setFormOpen(true)
    }

    async function handleSubmit(
        user: NewUser & { password?: string }
    ) {
        if (selectedUser) {
            await updateUser(selectedUser.username, user)
        } else {
            if (!user.password) {
                throw new Error('Password is required.')
            }

            await registerUser({
                username: user.username,
                password: user.password,
                name: user.name,
                email: user.email,
                city: user.city,
                role: user.role,
            })
        }

        setFormOpen(false)
        setSelectedUser(null)
        await loadUsers()
    }

    async function handleDelete(user: User) {
        const confirmed = window.confirm(
            `Are you sure you want to delete user "${user.username}"?`
        )

        if (!confirmed) return

        try {
            await deleteUser(user.username)
            await loadUsers()
        } catch (err) {
            setError(err instanceof Error ? err.message : 'Could not delete user.')
        }
    }

    return (
        <Box sx={{ display: 'flex', flexDirection: 'column', gap: 3 }}>
            <Box
                sx={{
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'space-between',
                }}
            >
                <Typography component="h1" variant="h4" sx={{ fontWeight: 700 }}>
                    User Management
                </Typography>

                <Button variant="contained" onClick={openCreateForm}>
                    Add user
                </Button>
            </Box>

            {error && <Alert severity="error">{error}</Alert>}

            {loading ? (
                <CircularProgress />
            ) : (
                <UserTable
                    users={users}
                    onEdit={openEditForm}
                    onDelete={handleDelete}
                />
            )}

            <Dialog
                open={formOpen}
                onClose={() => setFormOpen(false)}
                fullWidth
                maxWidth="sm"
            >
                <DialogTitle>
                    {selectedUser ? 'Edit user' : 'Add new user'}
                </DialogTitle>

                <DialogContent>
                    <UserForm
                        initialUser={selectedUser ?? undefined}
                        onSubmit={handleSubmit}
                        onCancel={() => setFormOpen(false)}
                    />
                </DialogContent>
            </Dialog>
        </Box>
    )
}
