import { describe, expect, it } from 'vitest'
import { roleChangeDisposition } from './adminRoleManagement'

describe('role change disposition', () => {
  it('routes an administrator to the merchant space after changing their own role', () => {
    expect(roleChangeDisposition('admin-1', 'admin-1', 'COMERCIANTE')).toEqual({
      refreshUsers: false,
      destination: '/comercio',
    })
  })

  it('refreshes the list after changing another account', () => {
    expect(roleChangeDisposition('admin-1', 'merchant-1', 'ADMINISTRADOR')).toEqual({
      refreshUsers: true,
      destination: null,
    })
  })
})
