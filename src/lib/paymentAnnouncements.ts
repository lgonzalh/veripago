import type { OrderRecord } from './types'

const isVerified = (status: string) => status === 'VERIFIED_AUTO' || status === 'VERIFIED_MANUAL'

export function newlyVerifiedOrders(previousOrders: OrderRecord[], currentOrders: OrderRecord[]) {
  const previousById = new Map(previousOrders.map((order) => [order.id, order]))
  return currentOrders.filter((order) => {
    const previous = previousById.get(order.id)
    return previous?.paymentStatus === 'PENDING' && isVerified(order.paymentStatus)
  })
}
