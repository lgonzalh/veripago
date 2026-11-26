import type { Role } from './types'

export function roleBadgeClass(role: Role): string {
  return role === 'ADMINISTRADOR' ? 'avatar-picture--administrator' : 'avatar-picture--merchant'
}
