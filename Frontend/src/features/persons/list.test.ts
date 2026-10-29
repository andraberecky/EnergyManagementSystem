import { describe, expect, it } from 'vitest'
import { filterAndSort } from './list.ts'

const persons = [
  { id: '1', name: 'Maria', age: 41 },
  { id: '2', name: 'andrei', age: 25 },
  { id: '3', name: 'Ana', age: 33 },
]

const names = (list: { name: string }[]) => list.map((person) => person.name)

describe('filterAndSort', () => {
  it('sorts by name regardless of case', () => {
    expect(names(filterAndSort(persons, '', 'name', 'asc'))).toEqual(['Ana', 'andrei', 'Maria'])
    expect(names(filterAndSort(persons, '', 'name', 'desc'))).toEqual(['Maria', 'andrei', 'Ana'])
  })

  it('sorts by age numerically', () => {
    expect(filterAndSort(persons, '', 'age', 'asc').map((person) => person.age)).toEqual([25, 33, 41])
    expect(filterAndSort(persons, '', 'age', 'desc').map((person) => person.age)).toEqual([41, 33, 25])
  })

  it('filters by a case-insensitive part of the name', () => {
    expect(names(filterAndSort(persons, 'AN', 'name', 'asc'))).toEqual(['Ana', 'andrei'])
    expect(filterAndSort(persons, 'zzz', 'name', 'asc')).toEqual([])
  })

  it('does not modify the input', () => {
    const copy = [...persons]
    filterAndSort(persons, '', 'age', 'desc')
    expect(persons).toEqual(copy)
  })
})
