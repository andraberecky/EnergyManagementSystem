import { request } from '../../shared/api/client.ts'
import type { HourlyConsumption } from './types.ts'

const errors = {
    fields: [],
    notFoundMessage: 'Consumption data not found.'
}

export async function getDailyConsumption(
    deviceId: number,
    date: string
): Promise<HourlyConsumption[]> {
    return request<HourlyConsumption[]>(
        `/monitoring/consumption/daily?deviceId=${deviceId}&date=${date}`,
        errors
    )
}