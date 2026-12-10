import { describe, expect, it } from 'vitest'
import adminProfileSource from '../AdminProfilePanel.tsx?raw'
import merchantProfileSource from '../MerchantProfilePanel.tsx?raw'

describe('merchant profile permissions', () => {
  it('keeps account identity editing out of the merchant profile', () => {
    expect(merchantProfileSource).not.toContain('AccountProfileEditor')
    expect(merchantProfileSource).not.toContain('Nombre visible')
    expect(merchantProfileSource).not.toContain('Foto de perfil')
    expect(adminProfileSource).toContain('AccountProfileEditor')
  })
})
