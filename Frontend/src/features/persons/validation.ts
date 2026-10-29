import type { FieldErrors } from '../../shared/api/types.ts'
import type { NewPerson } from './types.ts'

export interface FormValues {
  name: string
  address: string
  age: string
}

const MAX_LENGTH = 255
const MINIMUM_AGE = 18

export function validate(values: FormValues): FieldErrors {
  const errors: FieldErrors = {}

  for (const field of ['name', 'address'] as const) {
    const value = values[field].trim()
    if (value === '') {
      errors[field] = 'This field is required.'
    } else if (value.length > MAX_LENGTH) {
      errors[field] = `At most ${MAX_LENGTH} characters are allowed.`
    }
  }

  const age = values.age.trim()
  if (!/^\d+$/.test(age)) {
    errors.age = 'Enter a whole number.'
  } else if (Number(age) <= MINIMUM_AGE) {
    errors.age = `The age must be greater than ${MINIMUM_AGE}.`
  }

  return errors
}

export function toNewPerson(values: FormValues): NewPerson {
  return {
    name: values.name.trim(),
    address: values.address.trim(),
    age: Number(values.age.trim()),
  }
}
