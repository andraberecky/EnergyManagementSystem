import { render, screen, within } from '@testing-library/react'
import userEvent from '@testing-library/user-event'
import { MemoryRouter } from 'react-router'
import { describe, expect, it } from 'vitest'
import PersonTable from './PersonTable.tsx'

const persons = Array.from({ length: 12 }, (_, i) => ({
  id: `id-${i}`,
  name: `Person ${String(i + 1).padStart(2, '0')}`,
  age: 20 + i,
}))

function renderTable(list = persons) {
  render(
    <MemoryRouter>
      <PersonTable persons={list} />
    </MemoryRouter>,
  )
}

function bodyNames() {
  return screen
    .getAllByRole('row')
    .slice(1)
    .map((row) => within(row).getAllByRole('cell')[0].textContent)
}

describe('PersonTable', () => {
  it('shows five rows per page and moves between pages', async () => {
    const user = userEvent.setup()
    renderTable()
    expect(bodyNames()).toEqual(['Person 01', 'Person 02', 'Person 03', 'Person 04', 'Person 05'])
    expect(screen.getByText('1–5 of 12')).toBeInTheDocument()
    await user.click(screen.getByRole('button', { name: 'Go to next page' }))
    expect(bodyNames()[0]).toBe('Person 06')
    expect(screen.getByText('6–10 of 12')).toBeInTheDocument()
  })

  it('reverses the order when the name header is clicked again', async () => {
    const user = userEvent.setup()
    renderTable()
    await user.click(screen.getByRole('button', { name: 'Name' }))
    expect(bodyNames()[0]).toBe('Person 12')
  })

  it('sorts by age', async () => {
    const user = userEvent.setup()
    renderTable()
    await user.click(screen.getByRole('button', { name: 'Age' }))
    await user.click(screen.getByRole('button', { name: 'Age' }))
    expect(screen.getAllByRole('row')[1]).toHaveTextContent('Person 12')
  })

  it('filters by name and returns to the first page', async () => {
    const user = userEvent.setup()
    renderTable()
    await user.click(screen.getByRole('button', { name: 'Go to next page' }))
    await user.type(screen.getByLabelText('Search by name'), '11')
    expect(bodyNames()).toEqual(['Person 11'])
    expect(screen.getByText('1–1 of 1')).toBeInTheDocument()
  })

  it('says so when nothing matches', async () => {
    const user = userEvent.setup()
    renderTable()
    await user.type(screen.getByLabelText('Search by name'), 'zzz')
    expect(screen.getByText('No person matches “zzz”.')).toBeInTheDocument()
  })

  it('shows an invitation to create a person when the list is empty', () => {
    renderTable([])
    expect(screen.getByText('No persons yet')).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'New person' })).toHaveAttribute('href', '/new')
  })
})
