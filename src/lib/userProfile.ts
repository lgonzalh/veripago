import type { UserProfile } from './types'

export function userProfileFromData(data: Record<string, unknown> | undefined): UserProfile | null {
  if (!data || data.isActive !== true) return null
  if (data.role !== 'COMERCIANTE' && data.role !== 'ADMINISTRADOR') return null
  if (typeof data.uid !== 'string' || typeof data.email !== 'string' || typeof data.displayName !== 'string' || typeof data.photoUrl !== 'string') return null
  if (typeof data.quotaMaxLinks !== 'number' || typeof data.loyaltyPoints !== 'number') return null
  return data as unknown as UserProfile
}
