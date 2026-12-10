import { useEffect, useState } from 'react'
import { Check, Upload } from 'lucide-react'
import daviplataLogo from '../assets/logo_daviplata.png'
import nequiLogo from '../assets/logo_nequi.png'
import breBLogo from '../assets/logo_breb.png'
import AccountProfileEditor from './AccountProfileEditor'
import { formatMerchantWhatsapp, saveDefaultMerchantQr, saveMerchantQr, saveMerchantWhatsapp } from './lib/merchantProfile'
import type { MerchantProfileSettings } from './lib/merchantProfile'
import type { PaymentProvider, UserProfile } from './lib/types'

const providers: Array<{ id: 'NEQUI' | 'DAVIPLATA' | 'BRE_B'; name: string; logo: string }> = [
  { id: 'NEQUI', name: 'Nequi', logo: nequiLogo },
  { id: 'DAVIPLATA', name: 'DaviPlata', logo: daviplataLogo },
  { id: 'BRE_B', name: 'Bre-B', logo: breBLogo },
]

export default function MerchantProfilePanel({ user, value, onChange, onUserChange }: { user: UserProfile; value: MerchantProfileSettings; onChange: (settings: MerchantProfileSettings) => void; onUserChange: (user: UserProfile) => void }) {
  const [phone, setPhone] = useState(formatMerchantWhatsapp(value.whatsappNumber))
  const [savingPhone, setSavingPhone] = useState(false)
  const [savingDefault, setSavingDefault] = useState(false)
  const [uploading, setUploading] = useState<PaymentProvider | ''>('')
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')
  useEffect(() => setPhone(formatMerchantWhatsapp(value.whatsappNumber)), [value.whatsappNumber])
  const savePhone = async () => {
    setSavingPhone(true); setMessage(''); setError('')
    try {
      const whatsappNumber = await saveMerchantWhatsapp(user.uid, phone)
      setPhone(formatMerchantWhatsapp(whatsappNumber))
      onChange({ ...value, whatsappNumber })
      setMessage('WhatsApp del comercio guardado.')
    } catch (reason) { setError(reason instanceof Error ? reason.message : 'No se pudo guardar el número.') }
    finally { setSavingPhone(false) }
  }
  const selectDefault = async (provider: MerchantProfileSettings['defaultQrProvider']) => {
    if (provider && !value.wallets[provider]) return
    setSavingDefault(true); setMessage(''); setError('')
    try {
      await saveDefaultMerchantQr(user.uid, provider, value.wallets)
      onChange({ ...value, defaultQrProvider: provider })
      setMessage(provider ? 'QR principal actualizado.' : 'QR principal desactivado.')
    } catch (reason) { setError(reason instanceof Error ? reason.message : 'No se pudo guardar el QR principal.') }
    finally { setSavingDefault(false) }
  }
  const upload = async (provider: 'NEQUI' | 'DAVIPLATA' | 'BRE_B', file?: File) => {
    if (!file) return
    setUploading(provider); setMessage(''); setError('')
    try {
      const qr = await saveMerchantQr(user.uid, provider, file, user.displayName)
      const wallets = { ...value.wallets, [provider]: qr }
      const defaultQrProvider = value.defaultQrProvider || provider
      if (!value.defaultQrProvider) await saveDefaultMerchantQr(user.uid, provider, wallets)
      onChange({ ...value, wallets, defaultQrProvider })
      setMessage(`${providers.find((item) => item.id === provider)?.name} guardado.`)
    } catch (reason) { setError(reason instanceof Error ? reason.message : 'No se pudo guardar este QR.') }
    finally { setUploading('') }
  }
  return <div className="merchant-profile-layout">
    <section className="panel merchant-profile-card">
      <div className="merchant-profile-identity"><img src={user.photoUrl || '/favicon.ico'} alt="" /><div><b>{user.displayName}</b><small>{user.email}</small><span>{user.role === 'ADMINISTRADOR' ? 'Administrador' : 'Comerciante'} · Google</span></div></div>
      <AccountProfileEditor user={user} onUserChange={onUserChange} />
    </section>
    <section className="panel merchant-profile-card">
      <div className="panel-heading"><span className="panel-heading-icon"><span className="wa-mark">◉</span></span><div><h2>WhatsApp del comercio</h2><p>Este número se comparte con tus clientes como contacto.</p></div></div>
      <div className="profile-phone-row"><label className="field-label">Número del comercio<input inputMode="tel" value={phone} onChange={(event) => setPhone(event.target.value.replace(/[^\d+ ]/g, '').slice(0, 20))} placeholder="300 000 00 00" /></label><button className="button button-primary" disabled={savingPhone || phone === formatMerchantWhatsapp(value.whatsappNumber)} onClick={savePhone}>{savingPhone ? 'Guardando…' : 'Guardar'}</button></div>
    </section>
    <section className="panel merchant-profile-card merchant-qrs-card">
      <div className="panel-heading"><span className="panel-heading-icon"><Check size={19} /></span><div><h2>Códigos QR</h2><p>Elige un solo QR principal para recaudos.</p></div></div>
      <div className="profile-qr-grid">{providers.map((provider) => {
        const qr = value.wallets[provider.id]
        return <article className={`profile-qr-tile${value.defaultQrProvider === provider.id ? ' is-default' : ''}`} key={provider.id}>
          <img className="profile-wallet-logo" src={provider.logo} alt={provider.name} />
          <div className="profile-qr-preview">{qr ? <img src={`data:image/png;base64,${qr.imageBase64}`} alt={`Vista previa del QR ${provider.name}`} /> : <span>Sin QR</span>}</div>
          <label className="profile-qr-upload"><Upload size={14} /> {uploading === provider.id ? 'Guardando…' : qr ? 'Cambiar QR' : 'Cargar QR'}<input type="file" accept="image/png,image/jpeg,image/webp" onChange={(event) => void upload(provider.id, event.target.files?.[0])} disabled={uploading !== ''} /></label>
          <label className="profile-default-choice"><input type="radio" name="defaultQr" checked={value.defaultQrProvider === provider.id} disabled={!qr || savingDefault || uploading !== ''} onChange={() => void selectDefault(provider.id)} /> Principal</label>
        </article>
      })}</div>
      <button className="text-action profile-clear-default" disabled={savingDefault || value.defaultQrProvider === ''} onClick={() => void selectDefault('')}>Quitar selección principal</button>
      <p className="profile-supporting">Los clientes ven el QR elegido al pagar. Tu QR permanece vinculado a esta cuenta.</p>
    </section>
    {(message || error) && <p className={`profile-feedback${error ? ' error' : ''}`} role="status">{error || message}</p>}
  </div>
}
