import { describe, expect, it } from 'vitest'
import { newlyVerifiedOrders } from './paymentAnnouncements'
import type { OrderRecord } from './types'

function order(id: string, paymentStatus: OrderRecord['paymentStatus']): OrderRecord {
  return {
    id,
    linkId: 'link-1',
    merchantId: 'merchant-1',
    orderCode: id.toUpperCase(),
    customerUid: null,
    customerName: 'Cliente',
    customerPhone: '',
    items: [{ name: 'Producto', qty: 1, unitPrice: 15000, subtotal: 15000 }],
    totalAmount: 15000,
    checkoutChannel: 'MOBILE_IN_SITU_QR',
    paymentStatus,
    deliveryStatus: 'PENDING_DELIVERY',
  }
}

describe('live verified payment announcements', () => {
  it('does not announce historic paid orders while establishing the server baseline', () => {
    expect(newlyVerifiedOrders([], [order('old-order', 'VERIFIED_AUTO')], false)).toEqual([])
  })

  it('announces a new payment once when it changes from pending to verified', () => {
    const pending = order('order-1', 'PENDING')
    const verified = order('order-1', 'VERIFIED_AUTO')
    expect(newlyVerifiedOrders([pending], [verified], true)).toEqual([verified])
    expect(newlyVerifiedOrders([verified], [verified], true)).toEqual([])
  })

  it('announces either real verification status but not cancelled orders', () => {
    const manual = order('manual', 'VERIFIED_MANUAL')
    const cancelled = order('cancelled', 'CANCELLED')
    expect(newlyVerifiedOrders([], [manual, cancelled], true)).toEqual([manual])
  })
})
