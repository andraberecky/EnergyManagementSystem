export interface Device {
    id: number
    name: string
    maximumConsumption: number
    location: string | null
    username: string | null
}

export interface User {
    username: string
    name: string
}

export interface DeviceData {
    name: string
    maximumConsumption: number
    location: string | null
}