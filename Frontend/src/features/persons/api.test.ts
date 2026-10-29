import { afterEach, describe, expect, it, vi } from 'vitest'
import { ApiError } from '../../shared/api/errors.ts'
import { createPerson, getPerson, listPersons } from './api.ts'

const BASE = 'http://localhost:8080/spring-demo'

function stubFetch(response: Response | Error) {
  const fetchMock = vi.fn(() =>
    response instanceof Error ? Promise.reject(response) : Promise.resolve(response),
  )
  vi.stubGlobal('fetch', fetchMock)
  return fetchMock
}

afterEach(() => vi.unstubAllGlobals())

describe('persons API', () => {
  it('lists persons', async () => {
    const people = [{ id: '19e0cd8c-573e-436c-8f3b-90154459148e', name: 'John', age: 22 }]
    const fetchMock = stubFetch(new Response(JSON.stringify(people), { status: 200 }))
    await expect(listPersons()).resolves.toEqual(people)
    expect(fetchMock).toHaveBeenCalledWith(`${BASE}/person`, undefined)
  })

  it('gets one person by identifier', async () => {
    const person = { id: '19e0cd8c-573e-436c-8f3b-90154459148e', name: 'John', age: 22 }
    const fetchMock = stubFetch(new Response(JSON.stringify(person), { status: 200 }))
    await expect(getPerson(person.id)).resolves.toEqual(person)
    expect(fetchMock).toHaveBeenCalledWith(`${BASE}/person/${person.id}`, undefined)
  })

  it('creates a person and returns the identifier', async () => {
    const fetchMock = stubFetch(new Response('"19e0cd8c-573e-436c-8f3b-90154459148e"', { status: 201 }))
    const input = { name: 'John', address: 'Somewhere Else street', age: 22 }
    await expect(createPerson(input)).resolves.toBe('19e0cd8c-573e-436c-8f3b-90154459148e')
    expect(fetchMock).toHaveBeenCalledWith(`${BASE}/person`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(input),
    })
  })

  it('throws an ApiError with field errors when the server rejects the data', async () => {
    stubFetch(
      new Response(JSON.stringify({ status: 400, details: ['age:Age  does not match the required adult limit'] }), {
        status: 400,
      }),
    )
    const error = await createPerson({ name: 'A', address: 'B', age: 18 }).catch((e: unknown) => e)
    expect(error).toBeInstanceOf(ApiError)
    expect((error as ApiError).fieldErrors.age).toBe('Age does not match the required adult limit')
  })

  it('reports a missing person', async () => {
    stubFetch(new Response(JSON.stringify({ details: [] }), { status: 404 }))
    const error = await getPerson('00000000-0000-0000-0000-000000000000').catch((e: unknown) => e)
    expect(error).toBeInstanceOf(ApiError)
    expect((error as ApiError).status).toBe(404)
    expect((error as ApiError).message).toBe('The requested person does not exist.')
  })

  it('throws an ApiError without status when the server is unreachable', async () => {
    stubFetch(new TypeError('Failed to fetch'))
    const error = await listPersons().catch((e: unknown) => e)
    expect(error).toBeInstanceOf(ApiError)
    expect((error as ApiError).status).toBeNull()
  })
})
