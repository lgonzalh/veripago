import { describe, expect, it } from 'vitest'
import { newlyVerifiedOrders } from './paymentAnnouncements'
import type { OrderRecord } from './types'

const order = (id: string, paymentStatus: OrderRecord['paymentStatus']) => ({ id, paymentStatus } as OrderRecord)

describe('newlyVerifiedOrders', () => {
  it('only returns orders that changed from pending to verified', () => {
    const previous = [order('paid', 'PENDING'), order('still-pending', 'PENDING'), order('already-paid', 'VERIFIED_AUTO')]
    const current = [order('paid', 'VERIFIED_MANUAL'), order('still-pending', 'PENDING'), order('already-paid', 'VERIFIED_AUTO')]

    expect(newlyVerifiedOrders(previous, current).map(({ id }) => id)).toEqual(['paid'])
  })

  it('does not announce the first snapshot or historical verified orders', () => {
    const firstSnapshot = [order('historical', 'VERIFIED_AUTO')]
    expect(newlyVerifiedOrders([], firstSnapshot)).toEqual([])
  })
})
