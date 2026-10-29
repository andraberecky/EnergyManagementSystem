export interface Person {
  id: string
  name: string
  age: number
}

export interface NewPerson {
  name: string
  address: string
  age: number
}

export type FormField = keyof NewPerson
