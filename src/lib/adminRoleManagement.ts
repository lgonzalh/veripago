import type { Role } from './types'

export function roleChangeDisposition(adminUid: string, targetUid: string, nextRole: Role) {
  if (adminUid !== targetUid) return { refreshUsers: true, destination: null as string | null }
  return {
    refreshUsers: false,
    destination: nextRole === 'COMERCIANTE' ? '/comercio' : '/admin',
  }
}
