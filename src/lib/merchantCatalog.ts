import { collection, deleteDoc, doc, getDocs, setDoc } from 'firebase/firestore'
import { db } from './firebase'
import type { MerchantProduct } from './types'

export async function getMerchantProducts(uid: string): Promise<MerchantProduct[]> {
  if (!db) throw new Error('No se pudo cargar el catálogo.')
  const snapshot = await getDocs(collection(db, 'users', uid, 'products'))
  return snapshot.docs.map((item) => ({ id: item.id, ...item.data() }) as MerchantProduct)
    .sort((a, b) => a.name.localeCompare(b.name, 'es'))
}

export async function saveMerchantProduct(uid: string, product: Omit<MerchantProduct, 'id'>, id?: string) {
  if (!db) throw new Error('No se pudo guardar el producto.')
  const productRef = id ? doc(db, 'users', uid, 'products', id) : doc(collection(db, 'users', uid, 'products'))
  await setDoc(productRef, { merchantId: uid, ...product })
  return productRef.id
}

export async function deleteMerchantProduct(uid: string, productId: string) {
  if (!db) throw new Error('No se pudo eliminar el producto.')
  await deleteDoc(doc(db, 'users', uid, 'products', productId))
}
