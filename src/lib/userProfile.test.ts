import { describe, expect, it } from 'vitest'
import { userProfileFromData } from './userProfile'

describe('user profile data', () => {
  it('accepts the active role stored in Firestore', () => {
    const profile = {
      uid: 'user-1',
      email: 'merchant@example.test',
      displayName: 'Merchant',
      photoUrl: '',
      role: 'COMERCIANTE',
      isActive: true,
      quotaMaxLinks: 10,
      loyaltyPoints: 0,
    }
    expect(userProfileFromData(profile)?.role).toBe('COMERCIANTE')
  })

  it('rejects inactive profiles and roles outside the database role set', () => {
    expect(userProfileFromData({ uid: 'user-1', role: 'ADMINISTRADOR', isActive: false })).toBeNull()
    expect(userProfileFromData({ uid: 'user-1', role: 'USUARIO', isActive: true })).toBeNull()
  })
})
