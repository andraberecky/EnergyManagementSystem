
import {
    AppBar,
    Button,
    Container,
    Toolbar,
    Typography
} from '@mui/material'

import { Link, NavLink } from 'react-router'
import AppRoutes from './routes.tsx'
import { AuthProvider, useAuth } from '../features/auth/AuthContext'

function AppContent() {
    const { user, logout } = useAuth()

    return (
        <>
            <AppBar position="static">
                <Container maxWidth="lg">
                    <Toolbar sx={{ gap: 1 }}>
                        <Typography
                            component={Link}
                            to="/"
                            variant="h6"
                            sx={{
                                flexGrow: 1,
                                color: 'inherit',
                                textDecoration: 'none',
                                fontWeight: 700,
                            }}
                        >
                            Energy Management
                        </Typography>

                        {user?.role === 'ADMIN' && (
                            <>
                                <Button
                                    color="inherit"
                                    component={NavLink}
                                    to="/admin/users"
                                >
                                    Users
                                </Button>

                                <Button
                                    color="inherit"
                                    component={NavLink}
                                    to="/admin/devices"
                                >
                                    Devices
                                </Button>
                            </>
                        )}

                        {user?.role === 'CLIENT' && (
                            <>
                                <Button
                                    color="inherit"
                                    component={NavLink}
                                    to="/client/devices"
                                >
                                    My devices
                                </Button>

                                <Button
                                    color="inherit"
                                    component={NavLink}
                                    to="/client/consumption"
                                >
                                    Consumption
                                </Button>
                            </>
                        )}

                        {user ? (
                            <Button color="inherit" onClick={logout}>
                                Logout
                            </Button>
                        ) : (
                            <Button
                                color="inherit"
                                component={NavLink}
                                to="/login"
                            >
                                Login
                            </Button>
                        )}
                    </Toolbar>
                </Container>
            </AppBar>

            <Container component="main" maxWidth="lg" sx={{ py: 4 }}>
                <AppRoutes />
            </Container>
        </>
    )
}

export default function App() {
    return (
        <AuthProvider>
            <AppContent />
        </AuthProvider>
    )
}
