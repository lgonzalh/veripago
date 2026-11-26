import { describe, expect, it } from 'vitest'
import { roleBadgeClass } from './roleBadge'

describe('role badge class', () => {
  it('uses the administrator blue badge', () => {
    expect(roleBadgeClass('ADMINISTRADOR')).toBe('avatar-picture--administrator')
  })

  it('uses the merchant green badge', () => {
    expect(roleBadgeClass('COMERCIANTE')).toBe('avatar-picture--merchant')
  })
})
