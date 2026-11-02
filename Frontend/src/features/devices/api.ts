import { request } from '../../shared/api/client.ts'
import type { Device, DeviceData, User } from './types.ts'

const errors = {
    fields: [],
    notFoundMessage: 'Resource not found.'
}

export async function getDevices(): Promise<Device[]> {
    return request<Device[]>('/devices', errors)
}

export async function getUsers(): Promise<User[]> {
    return request<User[]>('/users', errors)
}

export async function getDevicesByUser(
    username: string
): Promise<Device[]> {
    return request<Device[]>(
        `/devices/user/${encodeURIComponent(username)}`,
        errors
    )
}

export async function createDevice(data: DeviceData): Promise<void> {
    await request(
        '/devices',
        errors,
        {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        }
    )
}

export async function updateDevice(
    id: number,
    data: DeviceData
): Promise<void> {
    await request(
        `/devices/${id}`,
        errors,
        {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        }
    )
}

export async function deleteDevice(id: number): Promise<void> {
    await request(
        `/devices/${id}`,
        errors,
        { method: 'DELETE' }
    )
}

export async function assignDevice(
    id: number,
    username: string
): Promise<void> {
    await request(
        `/devices/${id}/assign/${encodeURIComponent(username)}`,
        errors,
        { method: 'PUT' }
    )
}

export async function unassignDevice(id: number): Promise<void> {
    await request(
        `/devices/${id}/unassign`,
        errors,
        { method: 'PUT' }
    )
}