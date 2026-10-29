import { Box, Button, Paper, Typography } from '@mui/material'
import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'
import type { RequestState } from '../../../shared/api/types.ts'
import ErrorMessage from '../../../shared/ui/ErrorMessage.tsx'
import LoadingIndicator from '../../../shared/ui/LoadingIndicator.tsx'
import { getPerson } from '../api.ts'
import type { Person } from '../types.ts'

export default function PersonDetailPage() {
  const { id = '' } = useParams()
  return <PersonDetails key={id} id={id} />
}

function PersonDetails({ id }: { id: string }) {
  const [state, setState] = useState<RequestState<Person>>({ status: 'loading' })

  useEffect(() => {
    let ignore = false
    getPerson(id)
      .then((data) => {
        if (!ignore) setState({ status: 'success', data })
      })
      .catch((error: Error) => {
        if (!ignore) setState({ status: 'error', message: error.message })
      })
    return () => {
      ignore = true
    }
  }, [id])

  return (
    <>
      <Typography variant="h1" sx={{ mb: 3 }}>
        Person details
      </Typography>
      {state.status === 'loading' && <LoadingIndicator />}
      {state.status === 'error' && <ErrorMessage>{state.message}</ErrorMessage>}
      {state.status === 'success' && (
        <Paper variant="outlined" sx={{ p: { xs: 2, sm: 3 } }}>
          <Box
            component="dl"
            sx={{ m: 0, display: 'grid', gridTemplateColumns: { xs: '1fr', sm: '9rem 1fr' }, columnGap: 3, rowGap: { sm: 1.5 } }}
          >
            <Typography component="dt" sx={{ color: 'text.secondary' }}>
              Identifier
            </Typography>
            <Typography component="dd" sx={{ m: 0, mb: { xs: 1.5, sm: 0 }, wordBreak: 'break-all' }}>
              {state.data.id}
            </Typography>
            <Typography component="dt" sx={{ color: 'text.secondary' }}>
              Name
            </Typography>
            <Typography component="dd" sx={{ m: 0, mb: { xs: 1.5, sm: 0 } }}>
              {state.data.name}
            </Typography>
            <Typography component="dt" sx={{ color: 'text.secondary' }}>
              Age
            </Typography>
            <Typography component="dd" sx={{ m: 0, mb: { xs: 1.5, sm: 0 } }}>
              {state.data.age}
            </Typography>
          </Box>
        </Paper>
      )}
      <Button variant="outlined" component={Link} to="/" sx={{ mt: 3 }}>
        Back to the list
      </Button>
    </>
  )
}
