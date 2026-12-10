import { describe, expect, it } from 'vitest'
import { normalizeEditableProfile, validateEditableProfile } from './profileEditing'

describe('profile editing', () => {
  it('normalizes whitespace before saving', () => {
    expect(normalizeEditableProfile({ displayName: '  Luis   Gonzalez  ', photoUrl: '  ' })).toEqual({
      displayName: 'Luis Gonzalez',
      photoUrl: '',
    })
  })

  it('accepts a complete admin profile and an empty photo', () => {
    expect(validateEditableProfile({ displayName: 'Luis Gonzalez', photoUrl: '' })).toBe('')
    expect(validateEditableProfile({ displayName: 'Luis Gonzalez', photoUrl: 'https://example.test/photo.png' })).toBe('')
  })

  it('rejects unsafe or incomplete profile values', () => {
    expect(validateEditableProfile({ displayName: ' L ', photoUrl: '' })).toContain('al menos 2')
    expect(validateEditableProfile({ displayName: 'Luis Gonzalez', photoUrl: 'javascript:alert(1)' })).toContain('HTTPS')
  })
})
