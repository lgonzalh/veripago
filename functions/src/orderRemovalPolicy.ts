export type OrderRemovalDenial = 'INVALID_ROLE' | 'NOT_OWNER' | 'NOT_PENDING'

export function getOrderRemovalDenial(
  role: string,
  uid: string,
  merchantId: string,
  paymentStatus: string,
): OrderRemovalDenial | null {
  if (role === 'ADMINISTRADOR') return null
  if (role !== 'COMERCIANTE') return 'INVALID_ROLE'
  if (uid !== merchantId) return 'NOT_OWNER'
  if (paymentStatus !== 'PENDING') return 'NOT_PENDING'
  return null
}
