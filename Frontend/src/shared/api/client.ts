import { networkError, toApiError } from './errors.ts'
import type { ResourceErrors } from './errors.ts'

const BASE_URL: string = (
    import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080'
).replace(/\/+$/, '')

export async function request<T>(
    path: string,
    resource: ResourceErrors,
    init?: RequestInit,
): Promise<T> {
  let response: Response

  const token = localStorage.getItem('token')
  const headers = new Headers(init?.headers)

  if (token) {
    headers.set('Authorization', `Bearer ${token}`)
  }

  try {
    response = await fetch(`${BASE_URL}${path}`, {
      ...init,
      headers,
    })
  } catch {
    throw networkError()
  }

  if (!response.ok) {
    throw await toApiError(response, resource)
  }

  if (response.status === 204) {
    return undefined as T
  }

  if (response.status === 200 && response.headers.get('content-length') === '0') {
    return undefined as T
  }

  return response.json()
}
