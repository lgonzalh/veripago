import { describe, expect, it } from 'vitest'
import { formatMerchantWhatsapp, normalizeMerchantWhatsapp } from './merchantProfile'

describe('merchant WhatsApp number', () => {
  it('normalizes a Colombian mobile number to international format', () => {
    expect(normalizeMerchantWhatsapp('324 686 49 91')).toBe('+573246864991')
    expect(normalizeMerchantWhatsapp('+57 324 686 49 91')).toBe('+573246864991')
  })

  it('rejects numbers that cannot be opened as a Colombian WhatsApp contact', () => {
    expect(normalizeMerchantWhatsapp('300 000 00 0')).toBeNull()
    expect(normalizeMerchantWhatsapp('601 234 5678')).toBeNull()
  })

  it('formats numbers without visual separators', () => {
    expect(formatMerchantWhatsapp('+573246864991')).toBe('3246864991')
    expect(formatMerchantWhatsapp('320 918 50 11')).toBe('3209185011')
    expect(formatMerchantWhatsapp('+57 (320) 918-50-11')).toBe('3209185011')
    expect(formatMerchantWhatsapp('300 000 00')).toBe('30000000')
    expect(formatMerchantWhatsapp('3000000000')).not.toContain(' ')
    expect(formatMerchantWhatsapp('320918501199')).toBe('3209185011')
  })
})
