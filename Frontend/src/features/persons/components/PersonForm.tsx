import { Box, Button, CircularProgress, Stack, TextField } from '@mui/material'
import { useState } from 'react'
import type { FormEvent } from 'react'
import { Link } from 'react-router'
import { ApiError } from '../../../shared/api/errors.ts'
import type { FieldErrors } from '../../../shared/api/types.ts'
import type { FormField, NewPerson } from '../types.ts'
import { toNewPerson, validate } from '../validation.ts'
import type { FormValues } from '../validation.ts'
import ErrorMessage from '../../../shared/ui/ErrorMessage.tsx'

interface PersonFormProps {
  onSubmit: (person: NewPerson) => Promise<void>
}

const EMPTY: FormValues = { name: '', address: '', age: '' }
const LABELS: Record<FormField, string> = { name: 'Name', address: 'Address', age: 'Age' }
const HINTS: Partial<Record<FormField, string>> = { age: 'Must be greater than 18.' }

export default function PersonForm({ onSubmit }: PersonFormProps) {
  const [values, setValues] = useState<FormValues>(EMPTY)
  const [errors, setErrors] = useState<FieldErrors>({})
  const [formError, setFormError] = useState<string | null>(null)
  const [submitting, setSubmitting] = useState(false)

  function handleChange(field: keyof FormValues, value: string) {
    setValues({ ...values, [field]: value })
  }

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setFormError(null)

    const found = validate(values)
    setErrors(found)
    if (Object.keys(found).length > 0) return

    setSubmitting(true)
    try {
      await onSubmit(toNewPerson(values))
    } catch (error) {
      if (error instanceof ApiError) {
        setErrors(error.fieldErrors)
        setFormError(error.message)
      } else {
        setFormError('An unexpected error occurred.')
      }
      setSubmitting(false)
    }
  }

  return (
    <Box component="form" onSubmit={handleSubmit} noValidate>
      <Stack spacing={2.5}>
        {(['name', 'address', 'age'] as const).map((field) => (
          <TextField
            key={field}
            id={field}
            label={LABELS[field]}
            type={field === 'age' ? 'number' : 'text'}
            value={values[field]}
            onChange={(event) => handleChange(field, event.target.value)}
            error={errors[field] !== undefined}
            helperText={errors[field] ?? HINTS[field]}
          />
        ))}
        {formError && <ErrorMessage>{formError}</ErrorMessage>}
        <Stack direction="row" spacing={1.5}>
          <Button
            type="submit"
            variant="contained"
            disabled={submitting}
            startIcon={submitting ? <CircularProgress size={16} color="inherit" /> : undefined}
          >
            {submitting ? 'Saving…' : 'Create person'}
          </Button>
          <Button component={Link} to="/">
            Cancel
          </Button>
        </Stack>
      </Stack>
    </Box>
  )
}
