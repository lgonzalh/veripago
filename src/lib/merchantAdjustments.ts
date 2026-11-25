import { httpsCallable } from 'firebase/functions'
import { doc, getDoc } from 'firebase/firestore'
import { db, functions } from './firebase'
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

export async function saveMerchantAdjustments(adjustments: MerchantAdjustments) {
  if (!db || !functions) throw new Error('No se pudieron guardar los ajustes del comercio.')
  const save = httpsCallable(functions, 'saveMerchantAdjustments')
  await save({ perProduct: adjustments.perProduct, perOrder: adjustments.perOrder })
}
