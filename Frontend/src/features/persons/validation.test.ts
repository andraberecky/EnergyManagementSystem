import { describe, expect, it } from 'vitest'
import { toNewPerson, validate } from './validation.ts'

const valid = { name: 'John', address: 'Somewhere Else street', age: '22' }

describe('validate', () => {
  it('accepts valid values', () => {
    expect(validate(valid)).toEqual({})
  })

  it('requires name and address after trimming', () => {
    const errors = validate({ ...valid, name: '  ', address: '' })
    expect(errors.name).toBeDefined()
    expect(errors.address).toBeDefined()
  })

  it('limits name and address to 255 characters', () => {
    expect(validate({ ...valid, name: 'a'.repeat(256) }).name).toBeDefined()
    expect(validate({ ...valid, name: 'a'.repeat(255) }).name).toBeUndefined()
  })

  it('requires a whole number greater than 18', () => {
    expect(validate({ ...valid, age: '' }).age).toBeDefined()
    expect(validate({ ...valid, age: '22.5' }).age).toBeDefined()
    expect(validate({ ...valid, age: '18' }).age).toBeDefined()
    expect(validate({ ...valid, age: '19' }).age).toBeUndefined()
  })
})

describe('toNewPerson', () => {
  it('trims text and converts the age to a number', () => {
    expect(toNewPerson({ name: ' John ', address: ' X ', age: ' 22 ' })).toEqual({
      name: 'John',
      address: 'X',
      age: 22,
    })
  })
})
