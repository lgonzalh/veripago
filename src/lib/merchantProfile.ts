import { collection, doc, getDoc, getDocs, query, serverTimestamp, setDoc, where, writeBatch } from 'firebase/firestore'
import { db } from './firebase'
import type { PaymentProvider } from './types'

export type MerchantQrRecord = {
  provider: Exclude<PaymentProvider, 'OTHER'>
  contentType: 'image/png'
  imageBase64: string
  paymentKeyLabel: string
  beneficiaryName: string
}

export type MerchantProfileSettings = {
  whatsappNumber: string
  defaultQrProvider: Exclude<PaymentProvider, 'OTHER'> | ''
  wallets: Partial<Record<Exclude<PaymentProvider, 'OTHER'>, MerchantQrRecord>>
}

export const emptyMerchantProfileSettings: MerchantProfileSettings = {
  whatsappNumber: '',
  defaultQrProvider: '',
  wallets: {},
}

export function normalizeMerchantWhatsapp(raw: string): string | null {
  const digits = raw.replace(/\D/g, '')
  if (digits.length === 10 && digits.startsWith('3')) return `+57${digits}`
  if (digits.length === 12 && digits.startsWith('57') && digits[2] === '3') return `+${digits}`
  return null
}

export function formatMerchantWhatsapp(raw: string): string {
  const normalized = normalizeMerchantWhatsapp(raw)
  if (!normalized) return raw
  const digits = normalized.slice(3)
  return `${digits.slice(0, 3)} ${digits.slice(3, 6)} ${digits.slice(6, 8)} ${digits.slice(8, 10)}`
}

export async function getMerchantProfileSettings(uid: string): Promise<MerchantProfileSettings> {
  const firestore = db
  if (!firestore) throw new Error('No se pudieron cargar los ajustes del perfil.')
  const [contact, payment, ...wallets] = await Promise.all([
    getDoc(doc(firestore, 'users', uid, 'settings', 'contact')),
    getDoc(doc(firestore, 'users', uid, 'settings', 'payment')),
    ...(['NEQUI', 'DAVIPLATA', 'BRE_B'] as const).map((provider) => getDoc(doc(firestore, 'users', uid, 'wallet_qrs', provider))),
  ])
  const defaultProvider = payment.get('defaultQrProvider')
  const normalizedWallets: MerchantProfileSettings['wallets'] = {}
  ;(['NEQUI', 'DAVIPLATA', 'BRE_B'] as const).forEach((provider, index) => {
    const snapshot = wallets[index]
    if (!snapshot.exists()) return
    const data = snapshot.data()
    if (typeof data.imageBase64 !== 'string' || !data.imageBase64) return
    normalizedWallets[provider] = {
      provider,
      contentType: 'image/png',
      imageBase64: data.imageBase64,
      paymentKeyLabel: typeof data.paymentKeyLabel === 'string' ? data.paymentKeyLabel : 'QR para recaudos',
      beneficiaryName: typeof data.beneficiaryName === 'string' ? data.beneficiaryName : '',
    }
  })
  return {
    whatsappNumber: typeof contact.get('whatsappNumber') === 'string' ? contact.get('whatsappNumber') as string : '',
    defaultQrProvider: defaultProvider === 'NEQUI' || defaultProvider === 'DAVIPLATA' || defaultProvider === 'BRE_B' ? defaultProvider : '',
    wallets: normalizedWallets,
  }
}

export async function saveMerchantWhatsapp(uid: string, raw: string) {
  if (!db) throw new Error('No se pudo guardar el WhatsApp del comercio.')
  const number = normalizeMerchantWhatsapp(raw)
  if (!number) throw new Error('Escribe un celular colombiano de 10 dígitos, por ejemplo 300 000 00 00.')
  await setDoc(doc(db, 'users', uid, 'settings', 'contact'), { whatsappNumber: number, updatedAt: serverTimestamp() })
  return number
}

export async function saveDefaultMerchantQr(uid: string, provider: MerchantProfileSettings['defaultQrProvider'], wallets: MerchantProfileSettings['wallets']) {
  if (!db) throw new Error('No se pudo guardar el QR principal.')
  if (provider && !wallets[provider]) throw new Error('Carga el QR antes de elegirlo como principal.')
  await setDoc(doc(db, 'users', uid, 'settings', 'payment'), { defaultQrProvider: provider, updatedAt: serverTimestamp() })
}

async function convertToPngBase64(file: File): Promise<string> {
  if (!['image/png', 'image/jpeg', 'image/webp'].includes(file.type)) throw new Error('El QR debe ser PNG, JPEG o WebP.')
  if (file.size > 8 * 1024 * 1024) throw new Error('La imagen del QR debe pesar menos de 8 MB antes de procesarla.')
  const bitmap = await createImageBitmap(file)
  let width = Math.min(1400, bitmap.width)
  let height = Math.round(bitmap.height * width / bitmap.width)
  if (height > 1400) { width = Math.round(width * 1400 / height); height = 1400 }
  for (let attempt = 0; attempt < 8; attempt++) {
    const canvas = document.createElement('canvas')
    canvas.width = width; canvas.height = height
    const context = canvas.getContext('2d')
    if (!context) throw new Error('El navegador no pudo procesar la imagen del QR.')
    context.fillStyle = '#fff'; context.fillRect(0, 0, width, height)
    context.drawImage(bitmap, 0, 0, width, height)
    const blob = await new Promise<Blob>((resolve, reject) => canvas.toBlob((value) => value ? resolve(value) : reject(new Error('No se pudo procesar el QR.')), 'image/png'))
    const base64 = await new Promise<string>((resolve, reject) => {
      const reader = new FileReader()
      reader.onerror = () => reject(new Error('No se pudo leer la imagen del QR.'))
      reader.onload = () => resolve(String(reader.result).split(',')[1] ?? '')
      reader.readAsDataURL(blob)
    })
    if (base64.length > 0 && base64.length <= 740_000) { bitmap.close(); return base64 }
    width = Math.round(width * 0.82); height = Math.round(height * 0.82)
  }
  bitmap.close()
  throw new Error('No se pudo reducir el QR al tamaño permitido. Prueba una imagen más pequeña.')
}

export async function saveMerchantQr(uid: string, provider: Exclude<PaymentProvider, 'OTHER'>, file: File, beneficiaryName: string) {
  if (!db) throw new Error('No se pudo guardar el código QR.')
  const imageBase64 = await convertToPngBase64(file)
  const qr: MerchantQrRecord = { provider, contentType: 'image/png', imageBase64, paymentKeyLabel: 'QR para recaudos', beneficiaryName: beneficiaryName.slice(0, 100) }
  const qrData = { ...qr, updatedAt: serverTimestamp() }
  const activeLinks = await getDocs(query(collection(db, 'payment_links'), where('merchantId', '==', uid), where('defaultMode', '==', 'IN_SITU_QR'), where('isActive', '==', true)))
  const publicSnapshots = await Promise.all(activeLinks.docs.map((link) => getDoc(doc(db!, 'public_payment_links', String(link.get('slug'))))))
  const updates = activeLinks.docs.map((link) => {
    const data = link.data()
    const previousMethods = Array.isArray(data.paymentMethods) ? data.paymentMethods as Array<Record<string, unknown>> : []
    const methods = previousMethods.filter((method) => method.provider !== provider)
    methods.push({ provider, qrImageUrl: `veripagoqr://${uid}/${provider}`, paymentKeyLabel: qr.paymentKeyLabel, beneficiaryName: qr.beneficiaryName })
    const unique = [...new Map(methods.map((method) => [String(method.provider), method])).values()]
    if (unique.length > 3) throw new Error('Ya configuraste tres billeteras. Cambia uno de esos códigos QR para continuar.')
    return {
      ref: link.ref,
      slug: String(data.slug),
      linkId: link.id,
      patch: {
        paymentMethods: unique,
        paymentProvider: provider,
        qrImageUrl: `veripagoqr://${uid}/${provider}`,
        paymentKeyLabel: qr.paymentKeyLabel,
        beneficiaryName: qr.beneficiaryName,
        updatedAt: serverTimestamp(),
      },
      data,
    }
  })
  const batch = writeBatch(db)
  batch.set(doc(db, 'users', uid, 'wallet_qrs', provider), qrData)
  batch.set(doc(db, 'public_merchant_qrs', uid, 'wallets', provider), qrData)
  updates.forEach((update, index) => {
    batch.update(update.ref, update.patch)
    const publicRef = doc(db!, 'public_payment_links', update.slug)
    const publicData = publicSnapshots[index].exists() ? { linkId: update.linkId } : { ...update.data, linkId: update.linkId }
    batch.set(publicRef, { ...publicData, ...update.patch }, { merge: true })
  })
  await batch.commit()
  return qr
}
