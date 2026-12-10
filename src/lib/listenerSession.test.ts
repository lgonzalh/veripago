import { describe, expect, it } from 'vitest'
import {
  isWalletNotificationSource,
  newestUnseenWalletNotification,
  notificationReceivedAt,
  secondsRemaining,
  walletNotificationLabel,
} from './listenerSession'
import type { PaymentNotificationRecord } from './types'

const notification = (
  id: string,
  sourcePackage: string,
  receivedAt: number,
  extractedAmount: number | null = 1_000,
): PaymentNotificationRecord => ({
  id,
  merchantId: 'merchant-1',
  idempotencyHash: id,
  sourcePackage,
  rawTextMasked: 'Pago recibido',
  extractedAmount,
  extractedSender: '',
  status: extractedAmount === null ? 'NEEDS_REVIEW' : 'UNMATCHED',
  receivedAt,
})

describe('payment listener session', () => {
  it('counts down and stops at zero', () => {
    expect(secondsRemaining(40_000, 0)).toBe(40)
    expect(secondsRemaining(40_000, 39_100)).toBe(1)
    expect(secondsRemaining(40_000, 41_000)).toBe(0)
  })

  it('recognizes the supported wallet packages', () => {
    expect(isWalletNotificationSource('com.nequi.MobileApp')).toBe(true)
    expect(isWalletNotificationSource('com.davivienda.daviplataapp')).toBe(true)
    expect(isWalletNotificationSource('com.whatsapp')).toBe(false)
    expect(walletNotificationLabel('com.nequi.MobileApp')).toBe('Nequi')
    expect(walletNotificationLabel('com.davivienda.daviplataapp')).toBe('DaviPlata')
  })

  it('returns only a new wallet capture from the active session', () => {
    const startedAt = 10_000
    const notifications = [
      notification('old', 'com.nequi.MobileApp', 9_000),
      notification('seen', 'com.nequi.MobileApp', 11_000),
      notification('new', 'com.davivienda.daviplataapp', 12_000, null),
      notification('other-app', 'com.whatsapp', 13_000),
    ]
    expect(newestUnseenWalletNotification(notifications, startedAt, new Set(['seen']))?.id).toBe('new')
  })

  it('supports Firestore timestamp-like values', () => {
    const value = { ...notification('timestamp', 'com.nequi.MobileApp', 0), receivedAt: { seconds: 12 } as unknown as number }
    expect(notificationReceivedAt(value)).toBe(12_000)
  })
})
