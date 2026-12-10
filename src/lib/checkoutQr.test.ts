import { describe, expect, it } from 'vitest'
import { checkoutQrPreview } from './checkoutQr'

describe('checkout QR preview', () => {
  it('uses the saved predefined QR before waiting for a server call', () => {
    expect(checkoutQrPreview('NEQUI', {
      provider: 'NEQUI',
      contentType: 'image/png',
      imageBase64: 'abc123',
      paymentKeyLabel: 'Cuenta Nequi',
      beneficiaryName: 'Comercio',
    }, 'https://example.test/old.png')).toBe('data:image/png;base64,abc123')
  })

  it('falls back to the current draft URL', () => {
    expect(checkoutQrPreview('DAVIPLATA', undefined, 'https://example.test/qr.png')).toBe('https://example.test/qr.png')
  })

  it('returns an empty value when no QR is configured', () => {
    expect(checkoutQrPreview('BRE_B', undefined, '')).toBe('')
  })
})
