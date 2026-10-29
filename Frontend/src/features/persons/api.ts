import { request } from '../../shared/api/client.ts'
import type { NewPerson, Person } from './types.ts'

const personErrors = {
  fields: ['name', 'address', 'age'],
  notFoundMessage: 'The requested person does not exist.',
}

export function listPersons(): Promise<Person[]> {
  return request<Person[]>('/person', personErrors)
}

export function getPerson(id: string): Promise<Person> {
  return request<Person>(`/person/${encodeURIComponent(id)}`, personErrors)
}

export function createPerson(person: NewPerson): Promise<string> {
  return request<string>('/person', personErrors, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(person),
  })
}
