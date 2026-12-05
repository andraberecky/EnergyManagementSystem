import {
    AppBar,
    Badge,
    Button,
    Container,
    Toolbar,
    Typography,
    Menu,
    MenuItem,
    Dialog,
    DialogTitle,
    DialogContent,
    DialogActions,
    TextField,
    IconButton,
    Box,
    Paper,
    List,
    ListItemButton,
    ListItemText,
    Divider
} from '@mui/material'

import { useEffect, useRef, useState } from 'react'
import type { MouseEvent } from 'react'
import { Client } from '@stomp/stompjs'
import { Link, NavLink } from 'react-router'
import AppRoutes from './routes.tsx'
import { AuthProvider, useAuth } from '../features/auth/AuthContext'

type Notification = {
    username: string
    deviceName: string
    message: string
}

type ChatMessage = {
    username: string
    message: string
    sender: string
}

function AppContent() {
    const { user, logout } = useAuth()

    const [notifications, setNotifications] = useState<Notification[]>([])
    const [notificationAnchor, setNotificationAnchor] =
        useState<null | HTMLElement>(null)

    const [chatOpen, setChatOpen] = useState(false)
    const [chatInput, setChatInput] = useState('')
    const [chatMessages, setChatMessages] = useState<ChatMessage[]>([])
    const [adminMessages, setAdminMessages] = useState<ChatMessage[]>([])
    const [chatMode, setChatMode] = useState<'BOT' | 'ADMIN' | null>(null)
    const [isConnected, setIsConnected] = useState(false)

    const [adminConversations, setAdminConversations] =
        useState<Record<string, ChatMessage[]>>({})

    const [selectedChatUser, setSelectedChatUser] = useState<string | null>(null)

    const clientRef = useRef<Client | null>(null)

    useEffect(() => {
        const token = localStorage.getItem('token')

        if (!user || !token) {
            setNotifications([])
            setChatMessages([])
            setAdminMessages([])
            setAdminConversations({})
            setSelectedChatUser(null)
            setChatMode(null)
            setIsConnected(false)
            return
        }

        const client = new Client({
            brokerURL: 'ws://localhost:8080/ws',
            connectHeaders: {
                Authorization: `Bearer ${token}`
            },
            reconnectDelay: 5000,

            onConnect: () => {
                console.log('Connected to WebSocket')
                setIsConnected(true)

                client.subscribe('/user/queue/notifications', (message) => {
                    const notification: Notification =
                        JSON.parse(message.body)

                    setNotifications(previous => [
                        notification,
                        ...previous
                    ])
                })

                client.subscribe('/user/queue/chat', (message) => {
                    const response: ChatMessage =
                        JSON.parse(message.body)

                    if (user.role === 'CLIENT') {
                        if (response.sender === 'BOT') {
                            setChatMessages(previous => [
                                ...previous,
                                response
                            ])
                        }

                        if (response.sender === 'ADMIN') {
                            setAdminMessages(previous => [
                                ...previous,
                                response
                            ])
                        }
                    }
                })

                if (user.role === 'ADMIN') {
                    client.subscribe('/topic/admin/messages', (message) => {
                        console.log('ADMIN RECEIVED:', message.body)

                        const incomingMessage: ChatMessage =
                            JSON.parse(message.body)

                        setAdminConversations(previous => ({
                            ...previous,
                            [incomingMessage.username]: [
                                ...(previous[incomingMessage.username] || []),
                                incomingMessage
                            ]
                        }))

                        setSelectedChatUser(current =>
                            current ?? incomingMessage.username
                        )
                    })
                }
            },

            onDisconnect: () => {
                setIsConnected(false)
            },

            onWebSocketClose: () => {
                setIsConnected(false)
            },

            onStompError: (frame) => {
                console.error('STOMP error:', frame.headers['message'])
            },

            onWebSocketError: (error) => {
                console.error('WebSocket error:', error)
            }
        })

        clientRef.current = client
        client.activate()

        return () => {
            clientRef.current = null
            client.deactivate()
        }
    }, [user])

    const openNotifications = (event: MouseEvent<HTMLElement>) => {
        setNotificationAnchor(event.currentTarget)
    }

    const closeNotifications = () => {
        setNotificationAnchor(null)
    }

    const clearNotifications = () => {
        setNotifications([])
        closeNotifications()
    }

    const openChat = (event: MouseEvent<HTMLButtonElement>) => {
        event.currentTarget.blur()
        setChatMode(null)
        setChatInput('')
        setChatOpen(true)
    }

    const closeChat = () => {
        setChatOpen(false)
        setChatMode(null)
        setChatInput('')
    }

    const sendMessage = () => {
        const message = chatInput.trim()

        if (!message || !clientRef.current?.connected || !user) {
            return
        }

        if (user.role === 'CLIENT') {
            if (!chatMode) {
                return
            }

            const userMessage: ChatMessage = {
                username: user.username,
                message,
                sender: 'USER'
            }

            if (chatMode === 'BOT') {
                setChatMessages(previous => [
                    ...previous,
                    userMessage
                ])

                clientRef.current.publish({
                    destination: '/app/chat',
                    body: JSON.stringify({
                        message
                    })
                })
            }

            if (chatMode === 'ADMIN') {
                setAdminMessages(previous => [
                    ...previous,
                    userMessage
                ])

                clientRef.current.publish({
                    destination: '/app/admin/chat',
                    body: JSON.stringify({
                        message
                    })
                })
            }
        }

        if (user.role === 'ADMIN') {
            if (!selectedChatUser) {
                return
            }

            const adminMessage: ChatMessage = {
                username: selectedChatUser,
                message,
                sender: 'ADMIN'
            }

            setAdminConversations(previous => ({
                ...previous,
                [selectedChatUser]: [
                    ...(previous[selectedChatUser] || []),
                    adminMessage
                ]
            }))

            clientRef.current.publish({
                destination: '/app/admin/reply',
                body: JSON.stringify({
                    username: selectedChatUser,
                    message
                })
            })
        }

        setChatInput('')
    }

    const displayedMessages =
        user?.role === 'ADMIN'
            ? selectedChatUser
                ? adminConversations[selectedChatUser] || []
                : []
            : chatMode === 'ADMIN'
                ? adminMessages
                : chatMode === 'BOT'
                    ? chatMessages
                    : []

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
                                fontWeight: 700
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

                        {user && (
                            <>
                                <Button
                                    color="inherit"
                                    onClick={openChat}
                                >
                                    {user.role === 'ADMIN'
                                        ? 'Customer Messages'
                                        : 'Support Chat'}
                                </Button>

                                <Button
                                    color="inherit"
                                    onClick={openNotifications}
                                >
                                    Notifications
                                    <Badge
                                        badgeContent={notifications.length}
                                        color="error"
                                        sx={{ ml: 2 }}
                                    />
                                </Button>
                            </>
                        )}

                        <Menu
                            anchorEl={notificationAnchor}
                            open={Boolean(notificationAnchor)}
                            onClose={closeNotifications}
                        >
                            {notifications.length === 0 ? (
                                <MenuItem disabled>
                                    No notifications
                                </MenuItem>
                            ) : (
                                <>
                                    {notifications.map((notification, index) => (
                                        <MenuItem
                                            key={index}
                                            sx={{
                                                display: 'block',
                                                whiteSpace: 'normal',
                                                maxWidth: 350,
                                                py: 1.5
                                            }}
                                        >
                                            <Typography sx={{ fontWeight: 'bold' }}>
                                                {notification.deviceName}
                                            </Typography>

                                            <Typography variant="body2">
                                                {notification.message}
                                            </Typography>
                                        </MenuItem>
                                    ))}

                                    <MenuItem
                                        onClick={clearNotifications}
                                        sx={{
                                            justifyContent: 'center',
                                            color: 'primary.main'
                                        }}
                                    >
                                        Clear notifications
                                    </MenuItem>
                                </>
                            )}
                        </Menu>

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

            <Dialog
                open={chatOpen}
                onClose={closeChat}
                disableRestoreFocus
                fullWidth
                maxWidth={user?.role === 'ADMIN' ? 'md' : 'sm'}
            >
                <DialogTitle>
                    {user?.role === 'ADMIN'
                        ? 'Customer Support Messages'
                        : 'Support Chat'}

                    <Typography
                        variant="caption"
                        sx={{
                            display: 'block',
                            color: isConnected ? 'success.main' : 'error.main'
                        }}
                    >
                        {isConnected ? 'Connected' : 'Connecting...'}
                    </Typography>
                </DialogTitle>

                <DialogContent
                    dividers
                    sx={{
                        height: 400,
                        display: 'flex',
                        flexDirection: 'column',
                        p: 0
                    }}
                >
                    {user?.role === 'ADMIN' ? (
                        <Box sx={{ display: 'flex', height: '100%' }}>
                            <Box
                                sx={{
                                    width: '35%',
                                    borderRight: 1,
                                    borderColor: 'divider',
                                    overflowY: 'auto'
                                }}
                            >
                                <Typography
                                    sx={{ p: 2, fontWeight: 'bold' }}
                                >
                                    Clients
                                </Typography>

                                <Divider />

                                {Object.keys(adminConversations).length === 0 ? (
                                    <Typography
                                        color="text.secondary"
                                        sx={{ p: 2 }}
                                    >
                                        No messages received yet.
                                    </Typography>
                                ) : (
                                    <List>
                                        {Object.keys(adminConversations).map(username => (
                                            <ListItemButton
                                                key={username}
                                                selected={selectedChatUser === username}
                                                onClick={() => setSelectedChatUser(username)}
                                            >
                                                <ListItemText
                                                    primary={username}
                                                    secondary={
                                                        adminConversations[username].slice(-1)[0]?.message
                                                    }
                                                    slotProps={{
                                                        secondary: {
                                                            noWrap: true
                                                        }
                                                    }}
                                                />
                                            </ListItemButton>
                                        ))}
                                    </List>
                                )}
                            </Box>

                            <Box
                                sx={{
                                    width: '65%',
                                    display: 'flex',
                                    flexDirection: 'column',
                                    p: 2,
                                    gap: 2,
                                    overflowY: 'auto'
                                }}
                            >
                                {selectedChatUser ? (
                                    <>
                                        <Typography sx={{ fontWeight: 'bold' }}>
                                            Conversation with {selectedChatUser}
                                        </Typography>

                                        {displayedMessages.map((message, index) => (
                                            <Box
                                                key={index}
                                                sx={{
                                                    display: 'flex',
                                                    justifyContent:
                                                        message.sender === 'ADMIN'
                                                            ? 'flex-end'
                                                            : 'flex-start'
                                                }}
                                            >
                                                <Paper
                                                    elevation={1}
                                                    sx={{
                                                        p: 1.5,
                                                        maxWidth: '85%',
                                                        backgroundColor:
                                                            message.sender === 'ADMIN'
                                                                ? 'primary.main'
                                                                : 'grey.100',
                                                        color:
                                                            message.sender === 'ADMIN'
                                                                ? 'white'
                                                                : 'text.primary',
                                                        borderRadius: 2
                                                    }}
                                                >
                                                    <Typography
                                                        variant="caption"
                                                        sx={{ fontWeight: 'bold' }}
                                                    >
                                                        {message.sender === 'ADMIN'
                                                            ? 'You'
                                                            : 'Client'}
                                                    </Typography>

                                                    <Typography variant="body2">
                                                        {message.message}
                                                    </Typography>
                                                </Paper>
                                            </Box>
                                        ))}
                                    </>
                                ) : (
                                    <Typography
                                        color="text.secondary"
                                        sx={{ m: 'auto' }}
                                    >
                                        Select a client to view the conversation.
                                    </Typography>
                                )}
                            </Box>
                        </Box>
                    ) : (
                        <>
                            <Box sx={{ display: 'flex', gap: 2, p: 2 }}>
                                <Button
                                    fullWidth
                                    variant={chatMode === 'BOT' ? 'contained' : 'outlined'}
                                    onClick={() => setChatMode('BOT')}
                                >
                                    🤖 Chatbot
                                </Button>

                                <Button
                                    fullWidth
                                    variant={chatMode === 'ADMIN' ? 'contained' : 'outlined'}
                                    onClick={() => setChatMode('ADMIN')}
                                >
                                    👤 Administrator
                                </Button>
                            </Box>

                            {!chatMode && (
                                <Typography
                                    color="text.secondary"
                                    sx={{
                                        mt: 4,
                                        textAlign: 'center'
                                    }}
                                >
                                    Choose who you want to talk to.
                                </Typography>
                            )}

                            {chatMode === 'BOT' && displayedMessages.length === 0 && (
                                <Typography
                                    color="text.secondary"
                                    sx={{
                                        mt: 2,
                                        textAlign: 'center'
                                    }}
                                >
                                    Hi! How can I help you today?
                                </Typography>
                            )}

                            {chatMode === 'ADMIN' && displayedMessages.length === 0 && (
                                <Typography
                                    color="text.secondary"
                                    sx={{
                                        mt: 2,
                                        textAlign: 'center'
                                    }}
                                >
                                    Send a message to contact the administrator.
                                </Typography>
                            )}

                            {displayedMessages.map((message, index) => (
                                <Box
                                    key={index}
                                    sx={{
                                        display: 'flex',
                                        justifyContent:
                                            message.sender === 'USER'
                                                ? 'flex-end'
                                                : 'flex-start',
                                        px: 2,
                                        py: 1
                                    }}
                                >
                                    <Paper
                                        elevation={1}
                                        sx={{
                                            p: 1.5,
                                            maxWidth: '80%',
                                            backgroundColor:
                                                message.sender === 'USER'
                                                    ? 'primary.main'
                                                    : 'white',
                                            color:
                                                message.sender === 'USER'
                                                    ? 'white'
                                                    : 'text.primary',
                                            borderRadius: 2
                                        }}
                                    >
                                        <Typography
                                            variant="caption"
                                            sx={{ fontWeight: 'bold' }}
                                        >
                                            {message.sender === 'USER'
                                                ? 'You'
                                                : message.sender === 'ADMIN'
                                                    ? 'Administrator'
                                                    : 'Support Bot'}
                                        </Typography>

                                        <Typography variant="body2">
                                            {message.message}
                                        </Typography>
                                    </Paper>
                                </Box>
                            ))}
                        </>
                    )}
                </DialogContent>

                <DialogActions sx={{ p: 2 }}>
                    <TextField
                        fullWidth
                        size="small"
                        placeholder={
                            user?.role === 'ADMIN'
                                ? 'Write a reply...'
                                : 'Write your message...'
                        }
                        value={chatInput}
                        disabled={
                            !isConnected ||
                            (user?.role === 'CLIENT' && !chatMode) ||
                            (user?.role === 'ADMIN' && !selectedChatUser)
                        }
                        onChange={(event) => setChatInput(event.target.value)}
                        onKeyDown={(event) => {
                            if (event.key === 'Enter' && !event.shiftKey) {
                                event.preventDefault()
                                sendMessage()
                            }
                        }}
                    />

                    <IconButton
                        color="primary"
                        onClick={sendMessage}
                        disabled={
                            !isConnected ||
                            !chatInput.trim() ||
                            (user?.role === 'CLIENT' && !chatMode) ||
                            (user?.role === 'ADMIN' && !selectedChatUser)
                        }
                    >
                        <span>➤</span>
                    </IconButton>
                </DialogActions>
            </Dialog>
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
