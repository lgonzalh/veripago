import { doc, getDoc, serverTimestamp, setDoc } from 'firebase/firestore'
import { db } from './firebase'
import type { MerchantAdjustments, PriceAdjustment } from './types'

export const defaultMerchantAdjustments: MerchantAdjustments = {
  perProduct: { enabled: false, mode: 'FIXED', value: 0 },
  perOrder: { enabled: false, mode: 'FIXED', value: 0 },
}

function normalizeRule(value: unknown): PriceAdjustment {
  if (!value || typeof value !== 'object') return { ...defaultMerchantAdjustments.perProduct }
  const rule = value as Record<string, unknown>
  return {
    enabled: rule.enabled === true,
    mode: rule.mode === 'PERCENT' ? 'PERCENT' : 'FIXED',
    value: typeof rule.value === 'number' && Number.isFinite(rule.value) ? rule.value : 0,
  }
}

export async function getMerchantAdjustments(uid: string): Promise<MerchantAdjustments> {
  if (!db) throw new Error('No se pudieron cargar los ajustes.')
  const snapshot = await getDoc(doc(db, 'users', uid, 'settings', 'fees'))
  if (!snapshot.exists()) return defaultMerchantAdjustments
  const data = snapshot.data()
  return { perProduct: normalizeRule(data.perProduct), perOrder: normalizeRule(data.perOrder) }
}

export async function saveMerchantAdjustments(uid: string, adjustments: MerchantAdjustments) {
  if (!db) throw new Error('No se pudieron guardar los ajustes.')
  await setDoc(doc(db, 'users', uid, 'settings', 'fees'), { ...adjustments, updatedAt: serverTimestamp() })
}
