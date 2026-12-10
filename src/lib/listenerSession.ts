import type { PaymentNotificationRecord } from './types'

export const LISTEN_DURATION_MS = 40_000

export type ListenPhase = 'idle' | 'listening' | 'captured' | 'finished' | 'error'
export type ListenMode = 'timed' | 'continuous'

export function secondsRemaining(deadline: number, now = Date.now()): number {
  return Math.max(0, Math.ceil((deadline - now) / 1000))
}

export function notificationReceivedAt(notification: PaymentNotificationRecord): number {
  const value = notification.receivedAt as number | { seconds?: number; toMillis?: () => number } | null | undefined
  if (typeof value === 'number') return value
  if (typeof value?.toMillis === 'function') return value.toMillis()
  if (typeof value?.seconds === 'number') return value.seconds * 1000
  return 0
}

export function isWalletNotificationSource(sourcePackage: string): boolean {
  return sourcePackage === 'com.nequi.MobileApp' || sourcePackage === 'com.davivienda.daviplataapp'
}

export function walletNotificationLabel(sourcePackage: string): string {
  if (sourcePackage === 'com.nequi.MobileApp') return 'Nequi'
  if (sourcePackage === 'com.davivienda.daviplataapp') return 'DaviPlata'
  return 'Billetera'
}

export function newestUnseenWalletNotification(
  notifications: PaymentNotificationRecord[],
  startedAt: number,
  seenIds: ReadonlySet<string>,
): PaymentNotificationRecord | null {
  return notifications
    .filter((notification) => isWalletNotificationSource(notification.sourcePackage))
    .filter((notification) => !seenIds.has(notification.id))
    .filter((notification) => notificationReceivedAt(notification) >= startedAt - 2_000)
    .sort((left, right) => notificationReceivedAt(right) - notificationReceivedAt(left))[0] ?? null
}
