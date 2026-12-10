import { describe, expect, it } from 'vitest'
import { getOrderRemovalDenial } from '../../functions/src/orderRemovalPolicy'

describe('order removal role policy', () => {
  it('lets a merchant remove their own pending order', () => {
    expect(getOrderRemovalDenial('COMERCIANTE', 'merchant-1', 'merchant-1', 'PENDING')).toBeNull()
  })

  it('denies a merchant from removing another merchant order', () => {
    expect(getOrderRemovalDenial('COMERCIANTE', 'merchant-1', 'merchant-2', 'PENDING')).toBe('NOT_OWNER')
  })

  it('denies a merchant from removing an order after payment', () => {
    expect(getOrderRemovalDenial('COMERCIANTE', 'merchant-1', 'merchant-1', 'VERIFIED_AUTO')).toBe('NOT_PENDING')
  })

  it('lets an administrator remove any order status', () => {
    expect(getOrderRemovalDenial('ADMINISTRADOR', 'admin-1', 'merchant-2', 'VERIFIED_MANUAL')).toBeNull()
  })

  it('denies profiles without a merchant or administrator role', () => {
    expect(getOrderRemovalDenial('CLIENTE', 'client-1', 'merchant-1', 'PENDING')).toBe('INVALID_ROLE')
  })
})
