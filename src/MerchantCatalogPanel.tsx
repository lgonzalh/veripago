import { useState } from 'react'
import { Check, Pencil, Store, Trash2 } from 'lucide-react'
import { calculateProductPricing, formatCOP } from './lib/money'
import { deleteMerchantProduct, saveMerchantProduct } from './lib/merchantCatalog'
import type { MerchantProduct, UserProfile } from './lib/types'

type Props = {
  user: UserProfile
  products: MerchantProduct[]
  onProductsChanged: (products: MerchantProduct[]) => void
}

export default function MerchantCatalogPanel({ user, products, onProductsChanged }: Props) {
  const [name, setName] = useState('')
  const [enteredPrice, setEnteredPrice] = useState('')
  const [vatRate, setVatRate] = useState('')
  const [priceIncludesVat, setPriceIncludesVat] = useState(false)
  const [editingId, setEditingId] = useState('')
  const [working, setWorking] = useState(false)
  const [message, setMessage] = useState('')
  const price = Number(enteredPrice)
  const vat = vatRate.trim() ? Number(vatRate.replace(',', '.')) : 0
  let pricing = { priceWithoutVat: 0, vatAmount: 0, priceWithVat: 0 }
  let pricingError = ''
  try {
    pricing = calculateProductPricing(Number.isSafeInteger(price) ? price : 0, vat, priceIncludesVat)
    if (enteredPrice.trim() && price <= 0) pricingError = 'Ingresa un precio mayor que cero.'
    if (!Number.isFinite(vat) || vat < 0 || vat > 100) pricingError = 'El IVA debe estar entre 0 y 100%.'
  } catch (error) { pricingError = error instanceof Error ? error.message : 'Revisa el precio y el IVA.' }

  const clearForm = () => { setName(''); setEnteredPrice(''); setVatRate(''); setPriceIncludesVat(false); setEditingId('') }
  const saveProduct = async () => {
    const safeName = name.trim()
    if (!safeName || safeName.length > 100) { setMessage('Escribe un nombre de hasta 100 caracteres.'); return }
    if (!Number.isSafeInteger(price) || price <= 0) { setMessage('Ingresa un precio entero mayor que cero.'); return }
    if (!Number.isFinite(vat) || vat < 0 || vat > 100) { setMessage('El IVA debe estar entre 0 y 100%.'); return }
    setWorking(true); setMessage('')
    try {
      const breakdown = calculateProductPricing(price, vat, priceIncludesVat)
      const record = { name: safeName, enteredPrice: price, vatRate: vat, priceIncludesVat, ...breakdown }
      const id = await saveMerchantProduct(user.uid, record, editingId || undefined)
      onProductsChanged([...products.filter((item) => item.id !== id), { id, ...record }].sort((a, b) => a.name.localeCompare(b.name, 'es')))
      setMessage(editingId ? 'Producto actualizado.' : 'Producto guardado en tu catálogo privado.')
      clearForm()
    } catch (error) { setMessage(error instanceof Error ? error.message : 'No se pudo guardar el producto.') }
    finally { setWorking(false) }
  }
  const removeProduct = async (product: MerchantProduct) => {
    if (!window.confirm(`¿Eliminar “${product.name}” del catálogo?`)) return
    setWorking(true); setMessage('')
    try {
      await deleteMerchantProduct(user.uid, product.id)
      onProductsChanged(products.filter((item) => item.id !== product.id))
      setMessage('Producto eliminado.')
    } catch (error) { setMessage(error instanceof Error ? error.message : 'No se pudo eliminar el producto.') }
    finally { setWorking(false) }
  }
  const startEdit = (product: MerchantProduct) => {
    setEditingId(product.id); setName(product.name); setEnteredPrice(String(product.enteredPrice)); setVatRate(product.vatRate ? String(product.vatRate) : ''); setPriceIncludesVat(product.priceIncludesVat); setMessage('')
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  return <div className="catalog-layout">
    <section className="panel catalog-editor">
      <div className="panel-heading"><span className="panel-heading-icon"><Store size={19} /></span><div><h2>{editingId ? 'Editar producto' : 'Crear producto'}</h2><p>Los precios y el IVA solo los ve tu comercio.</p></div></div>
      <label className="field-label">Nombre del producto<input value={name} onChange={(event) => setName(event.target.value)} maxLength={100} placeholder="Ej. Vaso de jugo" /></label>
      <div className="form-row"><label className="field-label">Precio ingresado ($)<input type="number" min="1" step="1" value={enteredPrice} onChange={(event) => setEnteredPrice(event.target.value)} placeholder="25.000" /></label><label className="field-label">IVA (%)<input type="number" min="0" max="100" step="0.01" value={vatRate} onChange={(event) => setVatRate(event.target.value)} placeholder="0" /></label></div>
      <label className="catalog-checkbox"><input type="checkbox" checked={priceIncludesVat} onChange={(event) => setPriceIncludesVat(event.target.checked)} /> El precio ingresado ya incluye IVA</label>
      <div className="catalog-price-preview"><span><small>Sin IVA</small><b>{formatCOP(pricing.priceWithoutVat)}</b></span><span><small>IVA</small><b>{formatCOP(pricing.vatAmount)}</b></span><span><small>Con IVA</small><b>{formatCOP(pricing.priceWithVat)}</b></span></div>
      {pricingError && <p className="catalog-message error">{pricingError}</p>}
      <div className="catalog-actions"><button className="button button-primary" onClick={saveProduct} disabled={working}><Check size={15} /> {working ? 'Guardando…' : editingId ? 'Guardar cambios' : 'Guardar producto'}</button>{editingId && <button className="button button-outline" onClick={clearForm}>Cancelar</button>}</div>
      {message && <p className={`catalog-message${message.startsWith('No ') || message.includes('escribe') || message.includes('debe') || message.includes('usa ') ? ' error' : ''}`} role="status">{message}</p>}
    </section>
    <section className="panel catalog-list-panel">
      <div className="panel-heading"><span className="panel-heading-icon"><Store size={19} /></span><div><h2>Mi catálogo ({products.length})</h2><p>Disponible al preparar un cobro.</p></div></div>
      {products.length ? <div className="catalog-list">{products.map((product) => <article className="catalog-product-row" key={product.id}>
        <div className="catalog-product-copy"><b>{product.name}</b><small>IVA {product.vatRate}% · {formatCOP(product.priceWithoutVat)} sin IVA · {formatCOP(product.priceWithVat)} total</small></div>
        <button className="icon-button" aria-label={`Editar ${product.name}`} onClick={() => startEdit(product)}><Pencil size={15} /></button><button className="icon-button catalog-delete" aria-label={`Eliminar ${product.name}`} disabled={working} onClick={() => void removeProduct(product)}><Trash2 size={15} /></button>
      </article>)}</div> : <div className="catalog-empty">Todavía no hay productos. Créa uno para comenzar a cobrar.</div>}
    </section>
  </div>
}
