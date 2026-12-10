import { signInWithPopup } from 'firebase/auth'
import {
  arrayUnion, collection, doc, getDoc, getDocs, onSnapshot, orderBy, query, serverTimestamp,
  runTransaction, updateDoc, where, type Unsubscribe,
} from 'firebase/firestore'
import { httpsCallable } from 'firebase/functions'
import { getDownloadURL, ref, uploadBytes } from 'firebase/storage'
import { auth, db, functions, googleProvider, storage } from './firebase'
import type { OrderRecord, PaymentLink, PaymentProvider, PaymentMethod, PaymentNotificationRecord, Role, UserProfile } from './types'
import { normalizeEditableProfile, validateEditableProfile, type EditableProfile } from './profileEditing'
import { userProfileFromData } from './userProfile'

function requireServices() {
  if (!auth || !db || !functions || !storage) throw new Error('Firebase no está configurado. Copia .env.example a .env.local y agrega las credenciales del proyecto.')
  return { auth, db, functions, storage }
}

export async function signInWithGoogle() {
  const { auth, db } = requireServices()
  const credential = await signInWithPopup(auth, googleProvider)
  const firebaseUser = credential.user
  const email = firebaseUser.email?.trim()
  if (!email || !firebaseUser.emailVerified) {
    await auth.signOut()
    throw new Error('Inicia sesión con una cuenta de Google verificada.')
  }
  const profileRef = doc(db, 'users', firebaseUser.uid)
  try {
    return await runTransaction(db, async (transaction) => {
      const snapshot = await transaction.get(profileRef)
      if (snapshot.exists()) {
        const existing = snapshot.data() as UserProfile
        if (existing.isActive === false) throw new Error('Tu cuenta VeriPago está desactivada.')
        if (existing.role !== 'COMERCIANTE' && existing.role !== 'ADMINISTRADOR') {
          throw new Error('Esta cuenta no tiene un perfil habilitado en VeriPago.')
        }
        transaction.update(profileRef, {
          lastLoginAt: serverTimestamp(),
        })
        return { ...existing, isActive: true }
      }

      const profile: UserProfile = {
        uid: firebaseUser.uid,
        email,
        displayName: firebaseUser.displayName?.trim() || 'Comerciante VeriPago',
        photoUrl: firebaseUser.photoURL || '',
        role: 'COMERCIANTE',
        isActive: true,
        quotaMaxLinks: 10,
        loyaltyPoints: 0,
      }
      transaction.set(profileRef, { ...profile, createdAt: serverTimestamp(), lastLoginAt: serverTimestamp() })
      return profile
    })
  } catch (error) {
    await auth.signOut()
    throw error
  }
}

export async function getProfile(uid: string) {
  const { db } = requireServices()
  const snap = await getDoc(doc(db, 'users', uid))
  return userProfileFromData(snap.exists() ? snap.data() : undefined)
}

export async function updateOwnProfile(uid: string, profile: EditableProfile): Promise<EditableProfile> {
  const { db } = requireServices()
  const normalized = normalizeEditableProfile(profile)
  const validationError = validateEditableProfile(normalized)
  if (validationError) throw new Error(validationError)
  await updateDoc(doc(db, 'users', uid), normalized)
  return normalized
}

export function watchUserProfile(uid: string, onChange: (profile: UserProfile | null, fromCache: boolean) => void, onError: (error: Error) => void) {
  if (!db) throw new Error('No se pudo sincronizar el perfil con VeriPago.')
  return onSnapshot(doc(db, 'users', uid), (snapshot) => {
    onChange(userProfileFromData(snapshot.exists() ? snapshot.data() : undefined), snapshot.metadata.fromCache)
  }, onError)
}

export async function getPaymentLinkBySlug(slug: string) {
  const { db } = requireServices()
  const result = await getDoc(doc(db, 'public_payment_links', slug))
  if (!result.exists() || result.get('isActive') !== true) return null
  return { ...result.data(), id: result.get('linkId') as string } as PaymentLink
}

export async function getPublicMerchantQr(merchantId: string, provider: PaymentProvider): Promise<string | null> {
  if (!db) throw new Error('No se pudo abrir el cobro.')
  const snapshot = await getDoc(doc(db, 'public_merchant_qrs', merchantId, 'wallets', provider))
  const imageBase64 = snapshot.exists() ? snapshot.get('imageBase64') : null
  return typeof imageBase64 === 'string' && imageBase64.length <= 750_000
    ? `data:image/png;base64,${imageBase64}`
    : null
}

export async function createPaymentLink(input: Omit<PaymentLink, 'id' | 'merchantId' | 'isActive' | 'checkoutSessionId' | 'orderCode'> & { customerPhone?: string }) {
  const { functions } = requireServices()
  const call = httpsCallable<typeof input, { id: string; slug: string; checkoutSessionId?: string; orderCode?: string }>(functions, 'createPaymentLink')
  return (await call(input)).data
}

export async function updatePaymentLink(input: {
  id: string
  schemaJson: PaymentLink['schemaJson']
  qrImageUrl?: string
  paymentKeyLabel?: string
  beneficiaryName?: string
  paymentProvider?: PaymentProvider
  paymentMethods?: PaymentMethod[]
}) {
  const { functions } = requireServices()
  const call = httpsCallable<typeof input, { id: string }>(functions, 'updatePaymentLink')
  return (await call(input)).data
}

export async function createCheckout(input: {
  linkId: string
  items: Array<{ productId: string; qty: number }>
  customerName: string
  customerPhone: string
  checkoutChannel?: string
  paymentProvider?: PaymentProvider
}) {
  const { functions } = requireServices()
  const call = httpsCallable<typeof input, { orderId: string; sessionId: string; orderCode: string; totalAmount: number }>(functions, 'createCheckoutOrder')
  return (await call(input)).data
}

export async function getOrders(uid: string, role: Role) {
  const { db } = requireServices()
  const key = role === 'COMERCIANTE' ? 'merchantId' : 'customerUid'
  const result = await getDocs(query(collection(db, 'orders'), where(key, '==', uid), orderBy('createdAt', 'desc')))
  return result.docs
    .filter((item) => item.get('isDeleted') !== true)
    .map((item) => ({ ...item.data(), id: item.id }) as OrderRecord)
}

export function watchOrders(uid: string, role: Role, onChange: (orders: OrderRecord[], fromCache: boolean) => void, onError: (error: Error) => void) {
  const { db } = requireServices()
  const key = role === 'COMERCIANTE' ? 'merchantId' : 'customerUid'
  const orderQuery = query(collection(db, 'orders'), where(key, '==', uid), orderBy('createdAt', 'desc'))
  return onSnapshot(orderQuery, { includeMetadataChanges: true }, (snapshot) => {
    const orders = snapshot.docs
      .filter((item) => item.get('isDeleted') !== true)
      .map((item) => ({ ...item.data(), id: item.id }) as OrderRecord)
    onChange(orders, snapshot.metadata.fromCache)
  }, (reason) => onError(reason))
}

export function watchPaymentNotifications(
  merchantId: string,
  onChange: (notifications: PaymentNotificationRecord[]) => void,
  onError: (error: Error) => void,
) {
  const { db } = requireServices()
  return onSnapshot(
    query(collection(db, 'payment_notifications'), where('merchantId', '==', merchantId)),
    (snapshot) => {
      const notifications = snapshot.docs
        .map((item) => ({ ...item.data(), id: item.id } as PaymentNotificationRecord))
        .sort((left, right) => Number(right.receivedAt ?? 0) - Number(left.receivedAt ?? 0))
      onChange(notifications)
    },
    (reason) => onError(reason),
  )
}

export function watchAllOrders(onChange: (orders: OrderRecord[]) => void, onError: (error: Error) => void) {
  const { db } = requireServices()
  return onSnapshot(query(collection(db, 'orders'), orderBy('createdAt', 'desc')), { includeMetadataChanges: true }, (snapshot) => {
    onChange(snapshot.docs
      .filter((item) => item.get('isDeleted') !== true)
      .map((item) => ({ ...item.data(), id: item.id }) as OrderRecord))
  }, (reason) => onError(reason))
}

export async function removeOrder(orderId: string) {
  const { functions } = requireServices()
  const call = httpsCallable<{ orderId: string }, { removed: boolean }>(functions, 'removeOrder')
  return (await call({ orderId })).data
}

export async function markOrderDelivered(orderId: string) {
  const { db } = requireServices()
  const orderRef = doc(db, 'orders', orderId)
  const order = await getDoc(orderRef)
  if (!order.exists()) throw new Error('No se encontró el pedido.')
  const data = order.data()
  if (!['VERIFIED_AUTO', 'VERIFIED_MANUAL'].includes(data.paymentStatus)) throw new Error('Solo puedes cerrar pedidos con pago verificado.')
  const items = Array.isArray(data.items) ? data.items : []
  const delivered = Array.isArray(data.deliveredItemIndexes) ? data.deliveredItemIndexes : []
  const allIndexesMarked = items.length > 0 && items.every((_, index) => delivered.includes(index))
  if (!allIndexesMarked || delivered.length !== items.length || new Set(delivered).size !== items.length) {
    throw new Error('Marca cada producto como entregado antes de cerrar el pedido.')
  }
  if (data.deliveryStatus === 'DELIVERED') return
  await updateDoc(orderRef, { deliveryStatus: 'DELIVERED', localUpdatedAt: Date.now(), serverUpdatedAt: serverTimestamp() })
}

export async function markOrderItemDelivered(orderId: string, itemIndex: number) {
  const { db } = requireServices()
  const orderRef = doc(db, 'orders', orderId)
  const order = await getDoc(orderRef)
  if (!order.exists()) throw new Error('No se encontró el pedido.')
  const data = order.data()
  if (!['VERIFIED_AUTO', 'VERIFIED_MANUAL'].includes(data.paymentStatus)) throw new Error('Solo puedes marcar productos de pedidos con pago verificado.')
  const items = Array.isArray(data.items) ? data.items : []
  if (!Number.isInteger(itemIndex) || itemIndex < 0 || itemIndex >= items.length) throw new Error('No se encontró el producto del pedido.')
  const delivered = Array.isArray(data.deliveredItemIndexes) ? data.deliveredItemIndexes : []
  if (delivered.includes(itemIndex)) return
  if (data.deliveryStatus === 'DELIVERED') return
  await updateDoc(orderRef, {
    deliveredItemIndexes: arrayUnion(itemIndex),
    localUpdatedAt: Date.now(),
    serverUpdatedAt: serverTimestamp(),
  })
}

export async function uploadQr(uid: string, file: File) {
  const { storage } = requireServices()
  if (!['image/png', 'image/jpeg', 'image/webp'].includes(file.type) || file.size >= 2 * 1024 * 1024) {
    throw new Error('El QR debe ser PNG, JPEG o WebP y pesar menos de 2 MB.')
  }
  const location = ref(storage, `qr_codes/${uid}/${crypto.randomUUID()}-${file.name.replace(/[^a-zA-Z0-9._-]/g, '')}`)
  await uploadBytes(location, file, { contentType: file.type })
  return getDownloadURL(location)
}

export async function getApkUrl() {
  const { storage } = requireServices()
  return getDownloadURL(ref(storage, 'releases/veripago-latest.apk'))
}

export async function getApkRelease() {
  const { db } = requireServices()
  const release = await getDoc(doc(db, 'platform_settings', 'global'))
  const publishedUrl = release.get('latestApkUrl') as string | undefined
  return {
    url: publishedUrl || '',
    version: release.get('latestApkVersion') as string || '',
  }
}

export function watchCheckoutSession(sessionId: string, callback: (value: Record<string, unknown> | null) => void): Unsubscribe {
  const { db } = requireServices()
  return onSnapshot(doc(db, 'checkout_sessions', sessionId), (snapshot) => callback(snapshot.exists() ? snapshot.data() : null))
}

export async function getPublishedAnnouncements() {
  const { db } = requireServices()
  const result = await getDocs(query(collection(db, 'announcements'), where('isPublished', '==', true)))
  return result.docs.map((item) => ({ ...item.data(), id: item.id }))
}
