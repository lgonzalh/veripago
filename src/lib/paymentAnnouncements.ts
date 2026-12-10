import type { OrderRecord } from './types'

const verifiedStatuses = new Set(['VERIFIED_AUTO', 'VERIFIED_MANUAL'])

export function newlyVerifiedOrders(previous: readonly OrderRecord[], current: readonly OrderRecord[], hasServerBaseline: boolean): OrderRecord[] {
  if (!hasServerBaseline) return []
  const previousVerifiedIds = new Set(previous.filter((order) => verifiedStatuses.has(order.paymentStatus)).map((order) => order.id))
  return current.filter((order) => verifiedStatuses.has(order.paymentStatus) && !previousVerifiedIds.has(order.id))
}
