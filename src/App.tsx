import { useEffect, useRef, useState, type MouseEvent } from 'react'
import { Link, Navigate, Route, Routes, useLocation, useNavigate, useParams } from 'react-router-dom'
import {
  ArrowDownToLine, ArrowRight, BadgeCheck, Bell, Check, ChevronDown,
  CircleHelp, Clock3, FileDown, Info, Link2, LogOut, Menu, MessageCircle, PackageCheck, Plus, QrCode,
  ShieldCheck, Smartphone, Store, Trash2, Truck, UserRound, Wallet, X,
} from 'lucide-react'
import {
  collection, doc, getDocs, orderBy, query, serverTimestamp, setDoc, updateDoc, where,
} from 'firebase/firestore'
import { getDownloadURL, ref, uploadBytes } from 'firebase/storage'
import brand from '../assets/veripago-brand.webp'
import webDemo from '../assets/VeriPago_Webgif.gif'
import mobileDemo from '../assets/VeriPago_Movilgif.gif'
import MerchantAdjustmentsPanel from './MerchantAdjustmentsPanel'
import MerchantCatalogPanel from './MerchantCatalogPanel'
import MerchantProfilePanel from './MerchantProfilePanel'
import AdminProfilePanel from './AdminProfilePanel'
import AboutPanel from './AboutPanel'
import PaymentListenPanel from './PaymentListenPanel'
import googleLogo from '../assets/google.png'
import breBLogo from '../assets/logo_breb.png'
import daviplataLogo from '../assets/logo_daviplata.png'
import nequiLogo from '../assets/logo_nequi.png'
import { auth, db, functions, isFirebaseConfigured, storage } from './lib/firebase'
import {
  createCheckout, createPaymentLink, getApkRelease, getPaymentLinkBySlug,
  getPublicMerchantQr, markOrderDelivered, markOrderItemDelivered, removeOrder as removeOrderRecord, signInWithGoogle, updatePaymentLink, uploadQr, watchAllOrders, watchCheckoutSession, watchOrders, watchUserProfile,
} from './lib/data'
import { getMerchantProducts } from './lib/merchantCatalog'
import { defaultMerchantAdjustments, getMerchantAdjustments } from './lib/merchantAdjustments'
import { emptyMerchantProfileSettings, formatMerchantWhatsapp, getMerchantProfileSettings, normalizeMerchantWhatsapp } from './lib/merchantProfile'
import type { MerchantProfileSettings } from './lib/merchantProfile'
import { calculateMerchantBreakdown, formatCOP, slugify } from './lib/money'
import { getDeliveredItemProgress } from './lib/delivery'
import { parseNotification } from './lib/bankParser'
import { parserWalletChoices, validateParserRulePatterns } from './lib/bankParserRuleConfig'
import type { ParserWalletChoice } from './lib/bankParserRuleConfig'
import { checkoutQrPreview } from './lib/checkoutQr'
import { buildCustomerWhatsAppUrl, buildPaymentWhatsAppMessage } from './lib/whatsappShare'
import { mobileVersionName, webBuildLabel } from './lib/version'
import { newlyVerifiedOrders } from './lib/paymentAnnouncements'
import type { MerchantAdjustments, MerchantProduct, OrderRecord, PaymentLink, PaymentMethod, PaymentProvider, Product, Role, UserProfile } from './lib/types'
import { roleBadgeClass } from './lib/roleBadge'
import { roleChangeDisposition } from './lib/adminRoleManagement'

const roleNames: Record<Role, string> = {
  COMERCIANTE: 'Comerciante', ADMINISTRADOR: 'Administrador',
}

const walletProviders: Array<{ id: PaymentProvider; label: string; logo?: string }> = [
  { id: 'NEQUI', label: 'Nequi', logo: nequiLogo },
  { id: 'DAVIPLATA', label: 'DaviPlata', logo: daviplataLogo },
  { id: 'BRE_B', label: 'Bre-B', logo: breBLogo },
  { id: 'OTHER', label: 'Otro QR' },
]

function paymentMethodsForLink(link: PaymentLink): PaymentMethod[] {
  const methods = link.paymentMethods?.filter((method) => method.qrImageUrl) ?? []
  if (methods.length) return methods
  if (!link.qrImageUrl) return []
  return [{
    provider: link.paymentProvider ?? 'OTHER',
    qrImageUrl: link.qrImageUrl,
    paymentKeyLabel: link.paymentKeyLabel,
    beneficiaryName: link.beneficiaryName,
  }]
}

function announceBrowserPayment(order: OrderRecord) {
  if (typeof window === 'undefined' || !('speechSynthesis' in window) || typeof SpeechSynthesisUtterance === 'undefined' || document.visibilityState !== 'visible') return
  const amount = new Intl.NumberFormat('es-CO').format(order.totalAmount)
  const announcement = new SpeechSynthesisUtterance(`VeriPago: recibiste ${amount} pesos. Pedido de ${order.customerName || order.orderCode}.`)
  announcement.lang = 'es-CO'
  announcement.rate = 0.92
  window.speechSynthesis.speak(announcement)
}
function PaymentProviderLogo({ provider, className = '' }: { provider: PaymentProvider; className?: string }) {
  const wallet = walletProviders.find((item) => item.id === provider)
  return wallet?.logo
    ? <img src={wallet.logo} alt="" aria-hidden="true" className={className} />
    : <span className={`wallet-other-logo ${className}`}>QR</span>
}

function PaymentProviderChoice({ provider, selected, onSelect, disabled = false, logoOnly = false }: { provider: PaymentProvider; selected: boolean; onSelect: () => void; disabled?: boolean; logoOnly?: boolean }) {
  const wallet = walletProviders.find((item) => item.id === provider)!
  return <button type="button" className={`wallet-choice${selected ? ' selected' : ''}${logoOnly ? ' logo-only' : ''}`} onClick={onSelect} disabled={disabled} aria-label={wallet.label} title={wallet.label} aria-pressed={selected}>
    <PaymentProviderLogo provider={provider} className="wallet-choice-logo" />
    {!logoOnly && <span>{wallet.label}</span>}
  </button>
}

type WalletDraft = { qrImageUrl: string; paymentKeyLabel: string; beneficiaryName: string; file: File | null }
const emptyWalletDraft = (): WalletDraft => ({ qrImageUrl: '', paymentKeyLabel: '', beneficiaryName: '', file: null })

export default function App() {
  const [user, setUser] = useState<UserProfile | null>(null)
  const [authReady, setAuthReady] = useState(false)
  const [loginError, setLoginError] = useState('')
  const [loginBusy, setLoginBusy] = useState(false)
  const [menuOpen, setMenuOpen] = useState(false)
  const navigate = useNavigate()
  const location = useLocation()
  const pathSegments = location.pathname.split('/').filter(Boolean)
  const isPublicCheckoutRoute = pathSegments.length === 1 && !['comercio', 'admin', 'mi-cuenta', 'acerca-de'].includes(pathSegments[0])

  useEffect(() => {
    const currentAuth = auth
    if (!currentAuth) { setAuthReady(true); return }
    let stopProfile: (() => void) | null = null
    const stopAuth = currentAuth.onAuthStateChanged((firebaseUser) => {
      stopProfile?.()
      stopProfile = null
      if (!firebaseUser) { setUser(null); setAuthReady(true); return }
      setAuthReady(false)
      try {
        stopProfile = watchUserProfile(firebaseUser.uid, (profile, fromCache) => {
          setUser(profile)
          setAuthReady(true)
          if (!profile && !fromCache) void currentAuth.signOut()
        }, (reason) => {
          setUser(null)
          setLoginError(errorText(reason))
          setAuthReady(true)
        })
      } catch (reason) {
        setUser(null)
        setLoginError(errorText(reason))
        setAuthReady(true)
      }
    })
    return () => { stopProfile?.(); stopAuth() }
  }, [])

  const startLogin = async () => {
    if (loginBusy) return
    setLoginError('')
    setLoginBusy(true)
    try {
      const profile = await signInWithGoogle()
      setUser(profile)
      navigate(homeForRole(profile.role), { replace: true })
    } catch (error) {
      setLoginError(error instanceof Error ? error.message : 'No pudimos iniciar sesión con Google.')
      window.setTimeout(() => setLoginError(''), 6000)
    } finally {
      setLoginBusy(false)
    }
  }

  const signOut = async () => {
    if (auth) await auth.signOut()
    setUser(null)
    setMenuOpen(false)
  }

  const goToLandingSection = (event: MouseEvent<HTMLAnchorElement>, sectionId: string) => {
    event.preventDefault()
    setMenuOpen(false)
    const reveal = () => {
      requestAnimationFrame(() => requestAnimationFrame(() => {
        const target = document.getElementById(sectionId)
        if (!target) return
        const header = document.querySelector<HTMLElement>('.topbar')
        const offset = (header?.getBoundingClientRect().height ?? 0) + 14
        const top = Math.max(0, target.getBoundingClientRect().top + window.scrollY - offset)
        window.scrollTo({ top, behavior: 'smooth' })
        window.history.replaceState(null, '', `${import.meta.env.BASE_URL}#${sectionId}`)
      }))
    }
    if (location.pathname === '/') {
      reveal()
      return
    }
    navigate('/')
    window.setTimeout(reveal, 0)
  }

  return <>
    {!isPublicCheckoutRoute && <header className="topbar">
      <div className="brand-group"><Link className="brand-lockup" to="/" aria-label="VeriPago inicio"><img src={brand} alt="VeriPago" /></Link><span className="topbar-version">{webBuildLabel}</span></div>
      {!user && <nav className={menuOpen ? 'nav-links open' : 'nav-links'}>
        <a href={`${import.meta.env.BASE_URL}#como-funciona`} onClick={(event) => goToLandingSection(event, 'como-funciona')}>Cómo funciona</a>
        <a href={`${import.meta.env.BASE_URL}#beneficios`} onClick={(event) => goToLandingSection(event, 'beneficios')}>Beneficios</a>
      </nav>}
      <div className="top-actions">
        <button className="icon-button info-link" title="Acerca de VeriPago" aria-label="Acerca de VeriPago" onClick={() => navigate('/acerca-de')}><Info size={17} /></button>
        {user ? <div className="user-menu">
          <Link className="avatar-link" to={homeForRole(user.role)}><span className={`avatar-picture ${roleBadgeClass(user.role)}`} aria-hidden="true"><img src={user.photoUrl || brand} alt="" /><span className="avatar-role-indicator" /></span><span>{user.displayName.split(' ')[0]}</span><ChevronDown size={15} /></Link>
          <button className="icon-button" title="Cerrar sesión" onClick={signOut}><LogOut size={17} /></button>
        </div> : <button className="button button-small button-light" onClick={startLogin} disabled={loginBusy || !isFirebaseConfigured}><GoogleMark /> {loginBusy ? 'Conectando con Google…' : 'Continuar con Google'} <ArrowRight size={15} /></button>}
        {!user && <button className="menu-toggle" onClick={() => setMenuOpen(!menuOpen)} aria-label="Abrir menú">{menuOpen ? <X /> : <Menu />}</button>}
      </div>
    </header>}

    {!isPublicCheckoutRoute && loginError && <div className="toast toast-error" role="alert"><X size={16} />{loginError}</div>}
    {!authReady && !isPublicCheckoutRoute ? <main className="loading-screen"><span className="spinner" />Cargando tu espacio</main> :
      <Routes>
        <Route path="/" element={user ? <Navigate to={homeForRole(user.role)} replace /> : <Landing onLogin={startLogin} />} />
        <Route path="/comercio/*" element={user?.role === 'COMERCIANTE'
          ? <MerchantDashboard user={user} />
          : user?.role === 'ADMINISTRADOR' ? <Navigate to="/admin" replace /> : <AccessGate user={user} openLogin={startLogin} />} />
        <Route path="/mi-cuenta/*" element={<Navigate to="/" replace />} />
        <Route path="/admin/*" element={user?.role === 'ADMINISTRADOR'
          ? <AdminDashboard user={user} onUserChange={setUser} onSelfRoleChange={(role) => { const updatedUser = { ...user, role }; setUser(updatedUser); navigate(homeForRole(role), { replace: true }) }} />
          : user?.role === 'COMERCIANTE' ? <Navigate to="/comercio" replace /> : <AccessGate user={user} openLogin={startLogin} />} />
        <Route path="/acerca-de" element={<AboutPage />} />
        <Route path="/:slug" element={<PublicCheckout />} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>}

    {!isPublicCheckoutRoute && <footer className="site-footer"><Link to="/" className="footer-brand"><img src={brand} alt="" /> VeriPago</Link><span>Pagos directos. Pedidos claros. Cero comisiones.</span><span>© 2026 VeriPago</span></footer>}
  </>
}

function homeForRole(role: Role) {
  return role === 'COMERCIANTE' ? '/comercio' : '/admin'
}

function AboutPage() {
  return <AboutPanel />
}

function Landing({ onLogin }: { onLogin: () => void }) {
  const [apkRelease, setApkRelease] = useState({ url: '', version: '' })
  const [apkMessage, setApkMessage] = useState('')
  useEffect(() => { getApkRelease().then(setApkRelease).catch(() => setApkMessage('La descarga estará disponible cuando el administrador publique la versión alfa.')) }, [])
  return <main>
    <section className="hero section-wrap">
      <div className="hero-copy">
        <div className="eyebrow"><span className="live-dot" /> COBRA DIRECTO, CONFIRMA AL INSTANTE</div>
        <h1>El pago llega.<br /><span>VeriPago lo confirma<br />en voz alta.</span></h1>
        <p className="hero-lead">Muestra tu QR, o envía un link por Whatsapp y recibe en Nequi, Daviplata o Bre-B para verificar el pago de cada pedido desde un solo lugar.</p>
        <div className="hero-actions">
          <button className="button button-primary" onClick={onLogin}>
            Empezar gratis <ArrowRight size={18} />
          </button>
          {apkRelease.url ? <a className="button button-outline" href={apkRelease.url} download><ArrowDownToLine size={17} /> Descargar app Android</a> : <button className="button button-outline" onClick={() => setApkMessage('La versión para Android estará disponible pronto.')}><Smartphone size={17} /> App Android</button>}
        </div>
        {apkMessage && <div className="subtle-note">{apkMessage}</div>}
        <div className="trust-row"><span>Funciona con tus billeteras de siempre</span><div className="wallet-pills" role="group" aria-label="Medios de pago disponibles">
          <img src={nequiLogo} alt="Nequi" title="Nequi" />
          <img src={daviplataLogo} alt="DaviPlata" title="DaviPlata" />
          <img src={breBLogo} alt="Bre-B" title="Bre-B" />
        </div></div>
      </div>
      <div className="hero-art">
        <div className="glow glow-one" /><div className="glow glow-two" />
        <div className="hero-demo-card"><img src={webDemo} alt="Vista del ecosistema VeriPago" /><div className="demo-caption"><span className="demo-pulse" /><span>Tu negocio, siempre al día</span><b>01 / 02</b></div></div>
        <div className="floating-card floating-card-top"><span className="float-icon green"><BadgeCheck size={20} /></span><span><b>Pago verificado</b><small>Confirmación en tiempo real</small></span></div>
        <div className="floating-card floating-card-bottom"><span className="float-icon purple"><Wallet size={20} /></span><span><b>$ 48.500</b><small>Directo a tu billetera</small></span></div>
      </div>
    </section>

    <section className="stat-strip section-wrap" id="beneficios">
      <div><strong>0%</strong><span>comisiones</span></div><div><strong>3</strong><span>medios de pago</span></div><div><strong>24/7</strong><span>pedidos a la vista</span></div><div><strong>100%</strong><span>del dinero es tuyo</span></div>
    </section>

    <section className="section-wrap how-section" id="como-funciona">
      <div className="section-heading"><div className="eyebrow">SENCILLO DESDE EL PRIMER COBRO</div><h2>Tu mostrador y tus ventas<br /><span>por WhatsApp, conectados.</span></h2><p>Elige cómo cobrar según dónde esté tu cliente. El dinero siempre va directo a tu cuenta.</p></div>
      <div className="mode-grid">
        <article className="mode-card mode-qr"><div className="mode-label">01 · EN PERSONA</div><div className="mode-icon"><QrCode size={23} /></div><h3>Muestra el QR y cobra</h3><p>Arma el pedido, enseña el valor exacto y recibe la transferencia en tu Nequi, Daviplata o llave Bre-B.</p><div className="mode-visual qr-visual"><div className="qr-placeholder"><QrCode size={78} strokeWidth={1.2} /></div><div className="qr-caption"><span><b>Pedido VP-0241</b><small>Valor exacto por pagar</small></span><strong>$ 32.000</strong></div></div></article>
        <article className="mode-card mode-link"><div className="mode-label">02 · A DISTANCIA</div><div className="mode-icon"><Link2 size={23} /></div><h3>Comparte por WhatsApp</h3><p>Envía un enlace personalizado, recibe los datos del cliente y mantén el pago a la vista.</p><div className="mode-visual chat-visual"><div className="chat-bubble">Hola, aquí puedes completar tu pedido 👋<div className="chat-link"><Link2 size={13} /> lantonium.com/VeriPago/tu-pedido</div><small>9:41 ✓✓</small></div><div className="chat-input"><span>Escribe un mensaje</span><span className="chat-send"><ArrowRight size={15} /></span></div></div></article>
      </div>
    </section>

    <section className="section-wrap feature-section"><div className="feature-copy"><div className="eyebrow">LA TRANQUILIDAD TAMBIÉN SE ESCUCHA</div><h2>Atiende a tu cliente.<br /><span>Nosotros te avisamos.</span></h2><p>La app Android detecta la notificación de pago, la relaciona con el pedido y te confirma en voz alta. Revisa qué está pagado y marca cada entrega con un toque.</p><div className="feature-list"><span><BadgeCheck size={17} /> Confirmación automática del pago</span><span><PackageCheck size={17} /> Entregas con trazabilidad</span><span><ShieldCheck size={17} /> Sin claves ni acceso a tu banco</span></div><a href={apkRelease.url || '#descarga'} className="text-link" onClick={(e) => { if (!apkRelease.url) { e.preventDefault(); setApkMessage('La versión alfa se habilitará desde el panel administrador.') } }}>Conoce la app Android <ArrowRight size={16} /></a></div><div className="phone-showcase"><div className="phone-frame"><img src={mobileDemo} alt="Vista de VeriPago móvil" /><div className="phone-top"><span>9:41</span><span>●●● ▰</span></div></div><div className="phone-note"><span className="sound-bars"><i /><i /><i /><i /></span><span><b>Pago recibido</b><small>“Recibiste veinte mil pesos”</small></span><Check size={17} /></div></div></section>

    <section className="closing-cta section-wrap"><div className="closing-icon"><Store size={24} /></div><div><h2>Tu próximo pago puede ser más simple.</h2><p>Empieza hoy. Configura tu primer cobro QR en minutos.</p></div><button className="button button-white" onClick={onLogin}>Crear mi espacio <ArrowRight size={17} /></button></section>
  </main>
}

function GoogleMark() { return <img src={googleLogo} alt="" aria-hidden="true" className="google-logo" /> }

function AccessGate({ user, openLogin }: { user: UserProfile | null; openLogin: () => void }) {
  return <main className="access-gate"><div className="access-card"><span className="access-icon"><ShieldCheck /></span><h2>Este espacio es para usuarios registrados</h2><p>{user ? `Tu perfil actual es ${roleNames[user.role]}.` : 'Inicia sesión para continuar con tu cuenta VeriPago.'}</p>{user ? <Link className="button button-primary" to={homeForRole(user.role)}>Ir a mi espacio</Link> : <button className="button button-primary" onClick={openLogin}><GoogleMark /> Continuar con Google <ArrowRight size={16} /></button>}</div></main>
}

function PublicCheckout() {
  const { slug = '' } = useParams()
  const [link, setLink] = useState<PaymentLink | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [status, setStatus] = useState('PENDING')
  const [isCancelled, setIsCancelled] = useState(false)
  const [paymentQrSource, setPaymentQrSource] = useState('')

  useEffect(() => {
    setIsCancelled(false)
    setStatus('PENDING')
    getPaymentLinkBySlug(slug)
      .then((value) => { setLink(value); setLoading(false) })
      .catch((reason) => { setError(errorText(reason)); setLoading(false) })
  }, [slug])

  useEffect(() => link?.checkoutSessionId
    ? watchCheckoutSession(link.checkoutSessionId, (data) => {
      if (data?.paymentStatus) setStatus(String(data.paymentStatus))
      if (data?.isDeleted === true || data?.status === 'CANCELLED') setIsCancelled(true)
    })
    : undefined, [link?.checkoutSessionId])

  const items = link?.schemaJson.products ?? []
  const paymentMethods = link ? paymentMethodsForLink(link) : []
  const primaryMethod = paymentMethods.find((method) => method.provider === link?.paymentProvider) ?? paymentMethods[0]
  useEffect(() => {
    if (!link || !primaryMethod) { setPaymentQrSource(''); return }
    if (!primaryMethod.qrImageUrl.startsWith('veripagoqr://')) {
      setPaymentQrSource(primaryMethod.qrImageUrl)
      return
    }
    let active = true
    getPublicMerchantQr(link.merchantId, primaryMethod.provider)
      .then((source) => { if (active) setPaymentQrSource(source ?? '') })
      .catch(() => { if (active) setPaymentQrSource('') })
    return () => { active = false }
  }, [link?.merchantId, primaryMethod?.provider, primaryMethod?.qrImageUrl])

  const adjustments = link?.adjustments ?? defaultMerchantAdjustments
  const breakdown = calculateMerchantBreakdown(
    items.map((item) => ({ id: item.id, name: item.name, unitPrice: item.unitPrice, qty: item.defaultQty ?? 1 })),
    adjustments,
  )
  const paid = !isCancelled && (status === 'VERIFIED_AUTO' || status === 'VERIFIED_MANUAL')

  if (loading) return <main className="loading-screen"><span className="spinner" />Cargando pedido</main>
  if (!link) return <main className="checkout-empty"><div className="checkout-empty-icon"><CircleHelp /></div><h1>Este enlace no está disponible</h1><p>{error || 'Solicita al comercio un enlace vigente.'}</p><Link to="/" className="text-link">Conoce VeriPago <ArrowRight size={15} /></Link></main>

  const walletName = walletProviders.find((wallet) => wallet.id === primaryMethod?.provider)?.label ?? 'QR para pago'
  return <main className="checkout-page">
    <div className="checkout-shell">
      <div className="checkout-brand"><img src={brand} alt="VeriPago" /><span>Detalle del pedido</span></div>
      <div className="checkout-card">
        {isCancelled ? <div className="checkout-cancelled" role="status"><span className="checkout-cancelled-icon"><X size={24} /></span><div className="eyebrow">PEDIDO CANCELADO</div><h1>Este enlace ya no está activo</h1><p>El comercio retiró este pedido. No realices ningún pago con este código QR.</p>{link.merchantWhatsapp && <a className="button button-white button-full" href={'https://wa.me/' + link.merchantWhatsapp.replace(/\D/g, '')} target="_blank" rel="noopener noreferrer"><MessageCircle size={17} /> Contactar al comercio</a>}</div> : paid ? <div className="paid-state"><span className="paid-check"><Check size={36} /></span><div className="eyebrow">PAGO VERIFICADO</div><h1>Pago recibido</h1><p>El comercio confirmó el pago.</p><div className="receipt-row"><span>Pedido</span><b>{link.orderCode || link.title}</b></div><div className="receipt-row"><span>Total</span><b>{formatCOP(breakdown.total)}</b></div></div> : <>
          <div className="checkout-head"><span className="checkout-icon"><Store size={20} /></span><span><small>RESUMEN</small><b>{link.title}</b></span><ShieldCheck className="secure-icon" size={18} /></div>
          <div className="checkout-title"><div className="eyebrow">REVISA ANTES DE PAGAR</div><h1>{link.title}</h1></div>
          <div className="checkout-products" aria-label="Detalle del pedido">
            {breakdown.items.map((item) => <div className="checkout-product checkout-product-static" key={item.id}>
              <div><b>{item.name}</b><small>{item.qty} × {formatCOP(item.unitPrice)}</small></div><strong>{formatCOP(item.lineTotal)}</strong>
            </div>)}
          </div>
          <div className="checkout-total"><span>Total</span><strong>{formatCOP(breakdown.total)}</strong></div>
          {primaryMethod && <section className="checkout-qr-card" aria-label="Código QR de pago">
            <div className="checkout-qr-heading">{walletName} · QR de pago</div>
            {paymentQrSource ? <div className="checkout-qr-viewport"><img src={paymentQrSource} alt={'QR de pago ' + walletName} /></div> : <p className="checkout-qr-empty">El código de pago no está disponible.</p>}
            <div className="checkout-qr-caption">
              {primaryMethod.beneficiaryName && <b>{primaryMethod.beneficiaryName}</b>}
              {primaryMethod.paymentKeyLabel && <small>{primaryMethod.paymentKeyLabel}</small>}
            </div>
          </section>}
          {link.checkoutSessionId && <div className={'checkout-status' + (paid ? ' paid' : '')} role="status">{paid ? 'Pago verificado' : 'Esperando confirmación del pago'}</div>}
          {link.merchantWhatsapp && <a className="button button-white button-full" href={'https://wa.me/' + link.merchantWhatsapp.replace(/\D/g, '')} target="_blank" rel="noopener noreferrer"><MessageCircle size={17} /> WhatsApp</a>}
        </>}
      </div>
    </div>
  </main>
}
function MerchantDashboard({ user }: { user: UserProfile }) {
  const [tab, setTab] = useState<'cobrar' | 'escuchar' | 'pedidos' | 'links' | 'productos' | 'perfil' | 'about'>('cobrar')
  const [orders, setOrders] = useState<OrderRecord[]>([])
  const [links, setLinks] = useState<PaymentLink[]>([])
  const [products, setProducts] = useState<MerchantProduct[]>([])
  const [adjustments, setAdjustments] = useState<MerchantAdjustments>(defaultMerchantAdjustments)
  const [merchantSettings, setMerchantSettings] = useState<MerchantProfileSettings>(emptyMerchantProfileSettings)
  const [error, setError] = useState('')
  const [paymentNotice, setPaymentNotice] = useState('')
  const serverOrders = useRef<OrderRecord[] | null>(null)
  const [working, setWorking] = useState(false)
  const [deliveryWorking, setDeliveryWorking] = useState('')
  const [qrModal, setQrModal] = useState<{ url: string; code: string; total: number; paymentProvider: PaymentProvider; paymentKeyLabel: string; pending?: boolean; error?: string } | null>(null)
  const [title, setTitle] = useState('Pedido rápido')
  const [selectedProductId, setSelectedProductId] = useState('')
  const [cart, setCart] = useState<Array<{ productId: string; qty: number }>>([])
  const [customerWhatsapp, setCustomerWhatsapp] = useState('')
  const [selectedProvider, setSelectedProvider] = useState<PaymentProvider>('NEQUI')
  const [walletDrafts, setWalletDrafts] = useState<Record<PaymentProvider, WalletDraft>>({ NEQUI: emptyWalletDraft(), DAVIPLATA: emptyWalletDraft(), BRE_B: emptyWalletDraft(), OTHER: emptyWalletDraft() })
  const [filter, setFilter] = useState('')

  const refresh = async () => {
    try {
      const [linkSnap, loadedProducts, loadedAdjustments, profileSettings] = await Promise.all([
        getDocs(query(collection(db!, 'payment_links'), where('merchantId', '==', user.uid), orderBy('createdAt', 'desc'))),
        getMerchantProducts(user.uid),
        getMerchantAdjustments(user.uid),
        getMerchantProfileSettings(user.uid),
      ])
      setProducts(loadedProducts)
      setAdjustments(loadedAdjustments)
      setMerchantSettings(profileSettings)
      const loadedLinks = linkSnap.docs.map((item) => ({ ...item.data(), id: item.id }) as PaymentLink)
      setLinks(loadedLinks)
      const currentMethods = paymentMethodsForLink(loadedLinks.find((item) => item.defaultMode === 'IN_SITU_QR') ?? ({ qrImageUrl: '' } as PaymentLink))
      setWalletDrafts((previous) => {
        const next = { ...previous }
        for (const method of currentMethods) next[method.provider] = { qrImageUrl: method.qrImageUrl, paymentKeyLabel: method.paymentKeyLabel ?? '', beneficiaryName: method.beneficiaryName ?? '', file: null }
        for (const provider of ['NEQUI', 'DAVIPLATA', 'BRE_B'] as const) {
          const saved = profileSettings.wallets[provider]
          if (saved) next[provider] = { qrImageUrl: `veripagoqr://${user.uid}/${provider}`, paymentKeyLabel: saved.paymentKeyLabel, beneficiaryName: saved.beneficiaryName || user.displayName, file: null }
        }
        return next
      })
      if (profileSettings.defaultQrProvider) setSelectedProvider(profileSettings.defaultQrProvider)
    } catch (e) { setError(errorText(e)) }
  }
  useEffect(() => { if (db) void refresh() }, [user.uid])
  useEffect(() => {
    serverOrders.current = null
    if (!db) return
    return watchOrders(user.uid, 'COMERCIANTE', (nextOrders, fromCache) => {
      if (!fromCache) {
        newlyVerifiedOrders(serverOrders.current ?? [], nextOrders, serverOrders.current !== null).forEach((order) => {
          setPaymentNotice(`${order.orderCode} · ${formatCOP(order.totalAmount)}`)
          announceBrowserPayment(order)
        })
        serverOrders.current = nextOrders
      }
      setOrders(nextOrders)
    }, (reason) => setError(errorText(reason)))
  }, [user.uid])
  const cartLines = cart.flatMap((line) => {
    const product = products.find((item) => item.id === line.productId)
    return product && line.qty > 0 ? [{ product, qty: line.qty }] : []
  })
  const checkoutProducts: Product[] = cartLines.map(({ product, qty }) => ({ id: product.id, name: product.name, unitPrice: product.priceWithVat, defaultQty: qty }))
  const checkoutItems = cartLines.map(({ product, qty }) => ({ productId: product.id, qty }))
  const chargeBreakdown = calculateMerchantBreakdown(cartLines.map(({ product, qty }) => ({ id: product.id, name: product.name, unitPrice: product.priceWithVat, qty })), adjustments)
  const total = chargeBreakdown.total
  const appliedUnitPrice = (product: MerchantProduct) => calculateMerchantBreakdown([{ unitPrice: product.priceWithVat, qty: 1 }], adjustments).items[0]?.unitPrice ?? product.priceWithVat
  const addProduct = () => {
    if (!selectedProductId) return
    setCart((current) => {
      const existing = current.find((line) => line.productId === selectedProductId)
      if (existing) return current.map((line) => line.productId === selectedProductId ? { ...line, qty: Math.min(100, line.qty + 1) } : line)
      return [...current, { productId: selectedProductId, qty: 1 }]
    })
    setSelectedProductId('')
  }
  const updateProductQuantity = (productId: string, quantity: number) => setCart((current) => current.flatMap((line) => {
    if (line.productId !== productId) return [line]
    return quantity > 0 ? [{ ...line, qty: Math.min(100, quantity) }] : []
  }))

  const saveWalletMethods = async () => {
    const methods: PaymentMethod[] = []
    for (const wallet of walletProviders) {
      const draft = walletDrafts[wallet.id]
      const saved = wallet.id === 'OTHER' ? null : merchantSettings.wallets[wallet.id]
      const qrImageUrl = saved ? `veripagoqr://${user.uid}/${wallet.id}` : draft.file ? await uploadQr(user.uid, draft.file) : draft.qrImageUrl
      if (qrImageUrl) methods.push({ provider: wallet.id, qrImageUrl, paymentKeyLabel: saved?.paymentKeyLabel ?? draft.paymentKeyLabel.trim(), beneficiaryName: saved?.beneficiaryName || draft.beneficiaryName.trim() || user.displayName })
    }
    if (!methods.length) throw new Error('Configura al menos un QR de Nequi, DaviPlata o Bre-B.')
    return methods
  }

  const createQrOrder = async () => {
    if (!db || !functions) { setError('Configura Firebase antes de crear pedidos.'); return }
    if (!checkoutItems.length) { setError('Agrega al menos un producto del catálogo y deja una cantidad mayor que cero.'); return }
    const savedQr = selectedProvider === 'OTHER' ? undefined : merchantSettings.wallets[selectedProvider]
    const previewUrl = checkoutQrPreview(selectedProvider, savedQr, walletDrafts[selectedProvider].qrImageUrl)
    if (!previewUrl) {
      setError('Configura y selecciona un QR bancario antes de mostrarlo al cliente.')
      return
    }
    setWorking(true); setError('')
    setQrModal({
      url: previewUrl,
      code: 'Preparando pedido',
      total,
      paymentProvider: selectedProvider,
      paymentKeyLabel: savedQr?.paymentKeyLabel ?? walletDrafts[selectedProvider].paymentKeyLabel,
      pending: true,
    })
    try {
      const currentLink = links.find((item) => item.defaultMode === 'IN_SITU_QR')
      const methods = await saveWalletMethods()
      const method = methods.find((item) => item.provider === selectedProvider) ?? methods[0]
      setSelectedProvider(method.provider)
      let linkId = ''
      if (currentLink) {
        linkId = currentLink.id
        await updatePaymentLink({ id: currentLink.id, schemaJson: { products: checkoutProducts }, qrImageUrl: method.qrImageUrl, paymentKeyLabel: method.paymentKeyLabel, beneficiaryName: method.beneficiaryName, paymentProvider: method.provider, paymentMethods: methods })
      } else {
        const created = await ensureQuickLink(methods, method, checkoutProducts)
        linkId = created.id
      }
      const result = await createCheckout({ linkId, items: checkoutItems, customerName: 'Cliente en mostrador', customerPhone: '', checkoutChannel: 'WEB_IN_SITU_QR', paymentProvider: method.provider })
      const qrSource = method.qrImageUrl.startsWith('veripagoqr://') ? await getPublicMerchantQr(user.uid, method.provider) : method.qrImageUrl
      if (!qrSource) throw new Error('El QR seleccionado no está disponible. Vuelve a cargarlo en Perfil.')
      setQrModal({ url: qrSource, code: result.orderCode, total: result.totalAmount, paymentProvider: method.provider, paymentKeyLabel: method.paymentKeyLabel })
      await refresh()
    } catch (e) {
      const message = errorText(e)
      setError(message)
      setQrModal((current) => current ? { ...current, pending: false, error: message } : null)
    }
    finally { setWorking(false) }
  }

  const ensureQuickLink = async (methods: PaymentMethod[], primary: PaymentMethod, orderProducts: Product[]) => {
    const created = await createPaymentLink({ slug: 'cobro-rapido', title: 'Cobro rápido', defaultMode: 'IN_SITU_QR', schemaJson: { products: orderProducts }, qrImageUrl: primary.qrImageUrl, paymentKeyLabel: primary.paymentKeyLabel, beneficiaryName: primary.beneficiaryName, paymentProvider: primary.provider, paymentMethods: methods })
    return { id: created.id }
  }

  const createShareLink = async () => {
    if (!checkoutItems.length) { setError('Agrega al menos un producto del catálogo y deja una cantidad mayor que cero antes de compartir.'); return }
    const customerNumber = normalizeMerchantWhatsapp(customerWhatsapp)
    if (!customerNumber) { setError('Ingresa un WhatsApp colombiano de 10 dígitos para el cliente.'); return }
    const merchantNumber = normalizeMerchantWhatsapp(merchantSettings.whatsappNumber)
    if (!merchantNumber) { setError('Guarda primero el WhatsApp del comercio en Perfil.'); return }
    const shareWindow = window.open('about:blank', '_blank')
    if (!shareWindow) { setError('Permite ventanas emergentes para abrir WhatsApp.'); return }
    setWorking(true); setError('')
    try {
      const methods = await saveWalletMethods()
      const primary = methods.find((item) => item.provider === selectedProvider) ?? methods[0]
      const created = await createPaymentLink({ slug: `${slugify(title) || 'pedido'}-${Math.random().toString(36).slice(2, 6)}`, title, defaultMode: 'WHATSAPP_LINK', schemaJson: { products: checkoutProducts, captureCustomerInfo: false }, qrImageUrl: primary.qrImageUrl, paymentKeyLabel: primary.paymentKeyLabel, beneficiaryName: primary.beneficiaryName, paymentProvider: primary.provider, paymentMethods: methods, customerPhone: customerNumber })
      const url = `${window.location.origin}/VeriPago/${created.slug}`
      const message = buildPaymentWhatsAppMessage(title, formatCOP(total), url, merchantNumber)
      shareWindow.location.replace(buildCustomerWhatsAppUrl(customerNumber, message))
      await refresh()
      setTab('links')
    } catch (e) { shareWindow.close(); setError(errorText(e)) }
    finally { setWorking(false) }
  }

  const markDelivered = async (orderId: string) => {
    try { await markOrderDelivered(orderId); await refresh() } catch (e) { setError(errorText(e)) }
  }
  const markItemDelivered = async (orderId: string, itemIndex: number) => {
    const key = `${orderId}:${itemIndex}`
    setDeliveryWorking(key)
    try { await markOrderItemDelivered(orderId, itemIndex); await refresh() } catch (e) { setError(errorText(e)) }
    finally { setDeliveryWorking('') }
  }

  const removePendingOrder = async (order: OrderRecord) => {
    setError('')
    try { await removeOrderRecord(order.id); await refresh() } catch (e) { setError(errorText(e)) }
  }

  const filteredOrders = orders.filter((order) => `${order.customerName} ${order.orderCode}`.toLowerCase().includes(filter.toLowerCase()))
  const paidTotal = orders.filter((order) => order.paymentStatus.startsWith('VERIFIED')).reduce((sum, order) => sum + order.totalAmount, 0)

  return <DashboardShell user={user} eyebrow="ESPACIO COMERCIANTE" title="Tu negocio, en orden." subtitle="Cobra sin fricción y entrega con la tranquilidad de un pago verificado.">
    {paymentNotice && <div className="payment-live-notice" role="status" aria-live="polite"><BadgeCheck size={16} /> Pago verificado: {paymentNotice}<button type="button" aria-label="Cerrar aviso" onClick={() => setPaymentNotice('')}><X size={14} /></button></div>}
    <div className="dashboard-stats"><Stat icon={<Wallet />} label="Recaudado verificado" value={formatCOP(paidTotal)} tone="green" /><Stat icon={<Clock3 />} label="Por confirmar" value={`${orders.filter((o) => o.paymentStatus === 'PENDING').length} pedidos`} tone="purple" /><Stat icon={<Link2 />} label="Enlaces activos" value={`${links.filter((l) => l.isActive).length}`} tone="blue" /></div>
    <div className="dashboard-tabs"><button className={tab === 'cobrar' ? 'active' : ''} onClick={() => setTab('cobrar')}><QrCode size={16} /> Cobrar</button><button className={tab === 'escuchar' ? 'active' : ''} onClick={() => setTab('escuchar')}><Bell size={16} /> Escuchar</button><button className={tab === 'pedidos' ? 'active' : ''} onClick={() => setTab('pedidos')}><PackageCheck size={16} /> Pedidos <span className="tab-count">{orders.length}</span></button><button className={tab === 'productos' ? 'active' : ''} onClick={() => setTab('productos')}><Store size={16} /> Productos <span className="tab-count">{products.length}</span></button><button className={tab === 'perfil' ? 'active' : ''} onClick={() => setTab('perfil')}><CircleHelp size={16} /> Perfil</button><button className={tab === 'links' ? 'active' : ''} onClick={() => setTab('links')}><Link2 size={16} /> Mis enlaces</button></div>
    {error && <div className="inline-error">{error}</div>}
    {tab === 'cobrar' && <div className="merchant-grid"><section className="panel composer-panel"><div className="panel-heading"><span className="panel-heading-icon"><QrCode size={20} /></span><div><h2>Arma un cobro</h2><p>Configura el valor y elige cómo cobrar.</p></div></div>
      <label className="field-label">Nombre del pedido<input value={title} onChange={(e) => setTitle(e.target.value)} placeholder="Ej. Almuerzo ejecutivo" /></label>
      <div className="charge-product-picker"><select value={selectedProductId} onChange={(event) => setSelectedProductId(event.target.value)} aria-label="Producto del catálogo"><option value="">{products.length ? 'Selecciona un producto' : 'Primero agrega productos al catálogo'}</option>{products.map((item) => <option key={item.id} value={item.id}>{item.name} · {formatCOP(appliedUnitPrice(item))}</option>)}</select><button className="button button-small button-outline" onClick={addProduct} disabled={!selectedProductId || cart.length >= 50}><Plus size={14} /> Agregar al pedido</button></div>
      {cartLines.length ? <div className="charge-lines" aria-label="Productos del pedido">{cartLines.map(({ product: item, qty: quantity }) => { const line = chargeBreakdown.items.find((entry) => entry.id === item.id); return <div className="charge-line" key={item.id}><div className="charge-line-product"><b>{item.name}</b><small>{formatCOP(line?.unitPrice ?? item.priceWithVat)} por unidad</small></div><button className="charge-qty-button" aria-label={`Disminuir ${item.name}`} onClick={() => updateProductQuantity(item.id, quantity - 1)}>−</button><span className="charge-qty-value">{quantity}</span><button className="charge-qty-button" aria-label={`Aumentar ${item.name}`} disabled={quantity >= 100} onClick={() => updateProductQuantity(item.id, quantity + 1)}>+</button><button className="charge-remove-button" aria-label={`Quitar ${item.name}`} onClick={() => updateProductQuantity(item.id, 0)}>×</button><strong>{formatCOP(line?.lineTotal ?? item.priceWithVat * quantity)}</strong></div> })}</div> : <p className="charge-empty">Agrega uno o varios productos desde tu catálogo. Puedes retirar todos antes de crear el cobro.</p>}
      <div className="composer-subtotal"><span>Productos</span><b>{formatCOP(chargeBreakdown.subtotal)}</b></div>
      {chargeBreakdown.orderAdjustment > 0 && <div className="composer-adjustment"><span>Ajuste del pedido</span><b>{formatCOP(chargeBreakdown.orderAdjustment)}</b></div>}
      <div className="composer-total"><span>Total del pedido</span><b>{formatCOP(total)}</b></div>
      <div className="charge-wallet-choices">{walletProviders.slice(0, 3).map((wallet) => { const configured = walletDrafts[wallet.id].qrImageUrl !== '' || (wallet.id !== 'OTHER' && !!merchantSettings.wallets[wallet.id]); return <PaymentProviderChoice key={wallet.id} provider={wallet.id} selected={selectedProvider === wallet.id} onSelect={() => { if (configured) setSelectedProvider(wallet.id) }} disabled={!configured} logoOnly /> })}</div>
      <label className="field-label">WhatsApp del cliente<input inputMode="numeric" autoComplete="tel-national" pattern="[0-9]{10}" value={customerWhatsapp} onChange={(event) => setCustomerWhatsapp(formatMerchantWhatsapp(event.target.value))} placeholder="3000000000" /></label>
      <div className="dual-actions"><button className="button button-primary" onClick={createQrOrder} disabled={working || !checkoutItems.length} aria-haspopup="dialog"><QrCode size={17} /> {working ? 'Preparando QR…' : 'Mostrar QR'}</button><button className="button button-whatsapp" onClick={createShareLink} disabled={working || !checkoutItems.length}><span className="wa-mark">◉</span> Compartir por WhatsApp</button></div><p className="helper-line"><ShieldCheck size={14} /> Tu dinero llega directo a tu billetera. 0% comisión de VeriPago; Nequi, DaviPlata o Bre-B podrían cobrar la suya.</p>
    </section><section className="panel insight-panel"><div className="panel-heading"><span className="panel-heading-icon violet"><Bell size={20} /></span><div><h2>Así funciona tu cobro</h2><p>VeriPago acompaña cada paso.</p></div></div><div className="timeline"><div className="timeline-step done"><span><Check size={14} /></span><div><b>Armas el pedido</b><small>Agrega productos, cantidad y valor.</small></div></div><div className="timeline-step done"><span><QrCode size={14} /></span><div><b>El cliente transfiere</b><small>Escanea tu QR y paga directo a tu cuenta.</small></div></div><div className="timeline-step"><span><Bell size={14} /></span><div><b>VeriPago te avisa</b><small>Android verifica la notificación; la página actualiza y puede leer el cambio si el navegador lo permite.</small></div></div><div className="timeline-step"><span><Truck size={14} /></span><div><b>Entregas con confianza</b><small>Marca cada producto y cierra el pedido cuando termines.</small></div></div></div><div className="device-state"><span className="device-symbol"><Smartphone size={20} /></span><span><b>Lectura de pagos</b><small>La captura de avisos del banco requiere permiso en Android.</small></span><span className="device-offline"><i /> Solo Android</span></div><div className="qr-tip"><ShieldCheck size={18} /><span>El navegador no puede interceptar avisos de otras apps; aquí llegan los estados que Android sincroniza. Nunca pedimos claves bancarias.</span></div></section></div>}
    {tab === 'pedidos' && <OrderTable orders={filteredOrders} filter={filter} setFilter={setFilter} markItemDelivered={markItemDelivered} deliveryWorking={deliveryWorking} markDelivered={markDelivered} onRemoveOrder={removePendingOrder} exportEnabled />}
    {tab === 'escuchar' && <PaymentListenPanel user={user} />}
    {tab === 'productos' && <div className="catalog-workspace"><MerchantCatalogPanel user={user} products={products} onProductsChanged={setProducts} /><MerchantAdjustmentsPanel value={adjustments} onChange={setAdjustments} /></div>}
    {tab === 'perfil' && <MerchantProfilePanel user={user} value={merchantSettings} onChange={(settings) => {
      setMerchantSettings(settings)
      setWalletDrafts((drafts) => {
        const next = { ...drafts }
        for (const provider of ['NEQUI', 'DAVIPLATA', 'BRE_B'] as const) {
          const qr = settings.wallets[provider]
          next[provider] = qr ? { qrImageUrl: `veripagoqr://${user.uid}/${provider}`, paymentKeyLabel: qr.paymentKeyLabel, beneficiaryName: qr.beneficiaryName, file: null } : emptyWalletDraft()
        }
        return next
      })
      if (settings.defaultQrProvider) setSelectedProvider(settings.defaultQrProvider)
    }} />}
    {tab === 'links' && <section className="panel"><div className="panel-heading"><span className="panel-heading-icon"><Link2 size={20} /></span><div><h2>Enlaces de cobro</h2><p>Comparte pedidos por WhatsApp o redes.</p></div><button className="button button-small button-outline" onClick={() => setTab('cobrar')}><Plus size={15} /> Crear enlace</button></div>{links.length ? <div className="link-list">{links.map((link) => <div className="link-row" key={link.id}><span className="link-row-icon"><Link2 size={16} /></span><div><b>{link.title}</b><small>{link.defaultMode === 'WHATSAPP_LINK' ? 'Enlace para compartir' : 'Cobro en mostrador'} · {link.slug}</small></div><a className="button button-small button-outline" href={`${window.location.origin}/VeriPago/${link.slug}`} target="_blank" rel="noreferrer">Abrir <ArrowRight size={14} /></a></div>)}</div> : <EmptyState title="Aún no tienes enlaces" body="Configura un pedido y compártelo con tus clientes por WhatsApp." action={() => setTab('cobrar')} />}</section>}
    {qrModal && <QrPaymentModal value={qrModal} onClose={() => setQrModal(null)} />}
  </DashboardShell>
}

function OrderTable({ orders, filter, setFilter, markItemDelivered, deliveryWorking = '', markDelivered, onRemoveOrder, allowRemoveVerified = false, exportEnabled = false }: { orders: OrderRecord[]; filter: string; setFilter: (value: string) => void; markItemDelivered?: (id: string, itemIndex: number) => void; deliveryWorking?: string; markDelivered?: (id: string) => void; onRemoveOrder?: (order: OrderRecord) => void; allowRemoveVerified?: boolean; exportEnabled?: boolean }) {
  const exportCsv = () => {
    const rows = [['Código', 'Cliente', 'Teléfono', 'Total ($)', 'Pago', 'Entrega'], ...orders.map((order) => [order.orderCode, order.customerName, order.customerPhone, String(order.totalAmount), order.paymentStatus, order.deliveryStatus])]
    const csv = rows.map((row) => row.map((cell) => `"${cell.replaceAll('"', '""')}"`).join(',')).join('\r\n')
    const url = URL.createObjectURL(new Blob(['\uFEFF', csv], { type: 'text/csv;charset=utf-8' }))
    const anchor = document.createElement('a'); anchor.href = url; anchor.download = 'veripago-pedidos.csv'; anchor.click(); URL.revokeObjectURL(url)
  }
  const exportExcel = async () => {
    const ExcelJS = await import('exceljs')
    const book = new ExcelJS.Workbook()
    const sheet = book.addWorksheet('Pedidos')
    sheet.columns = [
      { header: 'Código', key: 'code', width: 18 },
      { header: 'Cliente', key: 'customer', width: 28 },
      { header: 'Teléfono', key: 'phone', width: 18 },
      { header: 'Total ($)', key: 'total', width: 16 },
      { header: 'Pago', key: 'payment', width: 22 },
      { header: 'Entrega', key: 'delivery', width: 22 },
    ]
    sheet.addRows(orders.map((order) => ({ code: order.orderCode, customer: order.customerName, phone: order.customerPhone, total: order.totalAmount, payment: order.paymentStatus, delivery: order.deliveryStatus })))
    const data = await book.xlsx.writeBuffer()
    const url = URL.createObjectURL(new Blob([data], { type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet' }))
    const anchor = document.createElement('a'); anchor.href = url; anchor.download = 'veripago-pedidos.xlsx'; anchor.click(); URL.revokeObjectURL(url)
  }
  return <section className="panel orders-panel"><div className="panel-heading"><span className="panel-heading-icon"><PackageCheck size={20} /></span><div><h2>Pedidos y entregas</h2><p>Confirma lo recibido y sigue cada entrega.</p></div><input className="search-input" value={filter} onChange={(e) => setFilter(e.target.value)} placeholder="Buscar cliente o código" />{exportEnabled && <div className="export-actions"><button className="button button-small button-outline" onClick={exportExcel}><FileDown size={14} /> Excel</button><button className="button button-small button-outline" onClick={exportCsv}><FileDown size={14} /> CSV</button></div>}</div>{orders.length ? <div className="table-wrap"><table><thead><tr><th>Pedido</th><th>Cliente</th><th>Total</th><th>Pago</th><th>Productos entregados</th><th>Entrega</th>{onRemoveOrder && <th>Acciones</th>}</tr></thead><tbody>{orders.map((order) => {
    const items = Array.isArray(order.items) ? order.items : []
    const progress = getDeliveredItemProgress(items.length, order.deliveredItemIndexes)
    const canUpdateItems = Boolean(markItemDelivered) && order.paymentStatus.startsWith('VERIFIED') && order.deliveryStatus !== 'DELIVERED'
    return <tr key={order.id}>
      <td><b>{order.orderCode}</b><small>{order.createdAt ? dateLabel(order.createdAt) : 'Hoy'}</small></td>
      <td>{order.customerName || 'Cliente mostrador'}</td>
      <td><b>{formatCOP(order.totalAmount)}</b></td>
      <td><PaymentPill status={order.paymentStatus} /></td>
      <td><div className="order-item-delivery-list">{items.length ? items.map((item, index) => <label key={`${item.name}-${index}`} className={order.deliveredItemIndexes?.includes(index) ? 'is-delivered' : ''}>
        <input type="checkbox" checked={order.deliveredItemIndexes?.includes(index) ?? false} disabled={!canUpdateItems || order.deliveredItemIndexes?.includes(index) || deliveryWorking === `${order.id}:${index}`} onChange={() => markItemDelivered?.(order.id, index)} aria-label={`Producto entregado: ${item.name}`} />
        <span><b>{item.name}</b><small>{item.qty} × {formatCOP(item.unitPrice)}</small></span>
      </label>) : <small>Sin detalle de productos</small>}</div></td>
      <td><div className="order-delivery-status">{order.deliveryStatus === 'DELIVERED' ? <span className="delivered-label"><Check size={14} /> Entregado</span> : <><span>{progress.deliveredCount} de {progress.itemCount}</span>{markDelivered && progress.allDelivered && order.paymentStatus.startsWith('VERIFIED') && <button className="text-action" onClick={() => markDelivered(order.id)}>Cerrar pedido <ArrowRight size={14} /></button>}</>}</div></td>
      {onRemoveOrder && <td>{(allowRemoveVerified || order.paymentStatus === 'PENDING') && <button className="text-action order-delete-action" onClick={() => {
        const message = allowRemoveVerified
          ? `¿Retirar el pedido ${order.orderCode}? Dejará de aparecer en la operación y su enlace quedará cancelado. El registro se conservará para auditoría.`
          : `¿Retirar el pedido pendiente ${order.orderCode}? El cliente ya no podrá continuar con este enlace.`
        if (window.confirm(message)) onRemoveOrder(order)
      }} aria-label={`Eliminar pedido ${order.orderCode}`}><Trash2 size={15} /> Eliminar</button>}</td>}
    </tr>
  })}</tbody></table></div> : <EmptyState title="Tus pedidos aparecerán aquí" body="Cuando empieces a cobrar, podrás seguir pagos y entregas en tiempo real." action={() => setFilter('')} />}</section>
}

function QrPaymentModal({ value, onClose }: { value: { url: string; code: string; total: number; paymentProvider: PaymentProvider; paymentKeyLabel: string; pending?: boolean; error?: string }; onClose: () => void }) {
  return <div className="modal-backdrop" onClick={onClose}><div className="qr-modal" role="dialog" aria-modal="true" aria-label="QR de cobro" onClick={(e) => e.stopPropagation()}><button className="modal-close" onClick={onClose} aria-label="Cerrar QR"><X size={19} /></button><div className="eyebrow">COBRO EN MOSTRADOR</div><h2>Escanea y paga</h2><p>Pedido <b>{value.code}</b></p><div className="qr-modal-code"><img src={value.url} alt={`QR de ${walletProviders.find((item) => item.id === value.paymentProvider)?.label ?? 'pago'}`} /></div><div className="wallet-modal-method"><PaymentProviderLogo provider={value.paymentProvider} className="wallet-choice-logo" /><b>{walletProviders.find((item) => item.id === value.paymentProvider)?.label}</b>{value.paymentKeyLabel && <span>{value.paymentKeyLabel}</span>}</div><div className="qr-modal-total"><span>Total exacto</span><b>{formatCOP(value.total)}</b></div>{value.error ? <div className="inline-error" role="alert">No se pudo preparar el pedido: {value.error}. No realices el pago; cierra el QR e intenta de nuevo.</div> : value.pending ? <div className="waiting-banner"><span className="spinner" /> Preparando el pedido para confirmar el pago…</div> : <div className="waiting-banner"><span className="spinner" /> Esperando confirmación del pago</div>}<button className="button button-outline button-full" onClick={onClose}>Listo</button></div></div>
}

function AdminDashboard({ user, onUserChange, onSelfRoleChange }: { user: UserProfile; onUserChange: (user: UserProfile) => void; onSelfRoleChange: (role: Role) => void }) {
  const [tab, setTab] = useState<'overview' | 'rules' | 'users' | 'platform' | 'profile' | 'about'>('overview')
  const [orders, setOrders] = useState<OrderRecord[]>([])
  const [rules, setRules] = useState<Array<Record<string, unknown>>>([])
  const [users, setUsers] = useState<UserProfile[]>([])
  const [error, setError] = useState('')
  const [regexText, setRegexText] = useState('Te llegaron $15.000 de Maria Perez')
  const [amountRegex, setAmountRegex] = useState('(?i)(?:lleg(?:ó|o|aron)|recibiste)\\s*\\$?\\s*([0-9][0-9.,]*)')
  const [senderRegex, setSenderRegex] = useState('(?i)(?:de|remitente)\\s*[:\\-]?\\s*([A-ZÁÉÍÓÚÑ][A-ZÁÉÍÓÚÑa-záéíóúñ ]{2,60})')
  const [editingRuleId, setEditingRuleId] = useState('')
  const [ruleWallet, setRuleWallet] = useState<ParserWalletChoice>('NEQUI')
  const [customWalletName, setCustomWalletName] = useState('Personalizada')
  const [customAndroidPackage, setCustomAndroidPackage] = useState('')
  const [ruleEnabled, setRuleEnabled] = useState(false)
  const [ruleSavedMessage, setRuleSavedMessage] = useState('')
  const [apkFile, setApkFile] = useState<File | null>(null)
  const [saving, setSaving] = useState(false)
  const [savingRoleUid, setSavingRoleUid] = useState('')
  const [roleMessage, setRoleMessage] = useState('')
  const [parsed, setParsed] = useState<{ amount: string; sender: string } | null>(null)
  const refresh = async () => {
    if (!db) return
    try {
      const [orderSnap, ruleSnap, userSnap] = await Promise.all([
        getDocs(query(collection(db, 'orders'), orderBy('createdAt', 'desc'))),
        getDocs(collection(db, 'bank_parser_rules')),
        getDocs(collection(db, 'users')),
      ])
      setOrders(orderSnap.docs.filter((d) => d.get('isDeleted') !== true).map((d) => ({ ...d.data(), id: d.id }) as OrderRecord))
      setRules(ruleSnap.docs.map((d) => ({ ...d.data(), id: d.id })))
      setUsers(userSnap.docs.map((d) => d.data() as UserProfile))
    } catch (e) { setError(errorText(e)) }
  }
  useEffect(() => { void refresh() }, [])
  useEffect(() => {
    if (!db) return
    return watchAllOrders((nextOrders) => setOrders(nextOrders), (reason) => setError(errorText(reason)))
  }, [])
  const matchRegex = () => {
    try {
      const result = parseNotification(amountRegex, senderRegex, regexText)
      setParsed({ amount: result ? formatCOP(result.amount) : 'Sin coincidencia', sender: result?.sender || 'Sin coincidencia' })
    } catch { setParsed({ amount: 'Regex inválida', sender: 'Regex inválida' }) }
  }
  const resetRuleForm = () => {
    setEditingRuleId('')
    setRuleWallet('NEQUI')
    setCustomWalletName('Personalizada')
    setCustomAndroidPackage('')
    setAmountRegex('(?i)(?:lleg(?:ó|o|aron)|recibiste)\\s*\\$?\\s*([0-9][0-9.,]*)')
    setSenderRegex('(?i)(?:de|remitente)\\s*[:\\-]?\\s*([A-ZÁÉÍÓÚÑ][A-ZÁÉÍÓÚÑa-záéíóúñ ]{2,60})')
    setRuleEnabled(false)
    setParsed(null)
  }
  const editRule = (rule: Record<string, unknown>) => {
    const id = String(rule.id ?? '')
    const androidPackage = String(rule.androidPackage ?? '')
    const knownWallet = (Object.keys(parserWalletChoices) as Array<keyof typeof parserWalletChoices>)
      .find((wallet) => parserWalletChoices[wallet].androidPackage === androidPackage)
    setEditingRuleId(id)
    setRuleWallet(knownWallet ?? 'CUSTOM')
    setCustomWalletName(String(rule.walletName ?? 'Personalizada'))
    setCustomAndroidPackage(androidPackage)
    setAmountRegex(String(rule.amountRegex ?? ''))
    setSenderRegex(String(rule.senderRegex ?? ''))
    setRuleEnabled(rule.isActive === true)
    setParsed(null)
    setRuleSavedMessage('')
    setError('')
  }
  const saveRule = async () => {
    if (!db) return
    const updating = Boolean(editingRuleId)
    setSaving(true); setError(''); setRuleSavedMessage('')
    try {
      validateParserRulePatterns(amountRegex, senderRegex)
      parseNotification(amountRegex, senderRegex, regexText)
      const wallet = ruleWallet === 'CUSTOM'
        ? { walletName: customWalletName.trim(), androidPackage: customAndroidPackage.trim() }
        : parserWalletChoices[ruleWallet]
      if (!wallet.walletName || (ruleEnabled && !wallet.androidPackage)) {
        throw new Error('Completa la billetera y el paquete Android antes de activar esta regla.')
      }
      const payload = {
        walletName: wallet.walletName,
        androidPackage: wallet.androidPackage,
        amountRegex,
        senderRegex,
        isActive: updating ? ruleEnabled : false,
        updatedAt: serverTimestamp(),
      }
      if (updating) {
        await updateDoc(doc(db, 'bank_parser_rules', editingRuleId), payload)
      } else {
        const id = `rule-${crypto.randomUUID()}`
        await setDoc(doc(db, 'bank_parser_rules', id), payload)
      }
      await refresh()
      resetRuleForm()
      setRuleSavedMessage(updating ? 'Regla actualizada.' : 'Regla guardada desactivada.')
    } catch (e) { setError(errorText(e)) }
    finally { setSaving(false) }
  }
  const changeRuleStatus = async (rule: Record<string, unknown>, isActive: boolean) => {
    if (!db) return
    const id = String(rule.id ?? '')
    if (!id) return
    const androidPackage = String(rule.androidPackage ?? '').trim()
    if (isActive && !androidPackage) {
      setError('Agrega el paquete Android antes de activar esta regla.')
      return
    }
    try {
      if (isActive) {
        validateParserRulePatterns(String(rule.amountRegex ?? ''), String(rule.senderRegex ?? ''))
        parseNotification(String(rule.amountRegex ?? ''), String(rule.senderRegex ?? ''), regexText)
      }
      setError(''); setRuleSavedMessage('')
      await updateDoc(doc(db, 'bank_parser_rules', id), { isActive, updatedAt: serverTimestamp() })
      await refresh()
      setRuleSavedMessage(isActive ? 'Regla activada.' : 'Regla desactivada.')
    } catch (e) { setError(errorText(e)) }
  }
  const changeRole = async (uid: string, role: Role) => {
    const changingSelf = uid === user.uid
    if (changingSelf && role === 'COMERCIANTE' && !window.confirm('Al cambiar tu perfil a Comerciante perderás acceso a la consola de administración. Para volver a Administrador, otro administrador deberá cambiar tu perfil. ¿Continuar?')) return
    setSavingRoleUid(uid); setError(''); setRoleMessage('')
    try {
      await updateDoc(doc(db!, 'users', uid), { role })
      const disposition = roleChangeDisposition(user.uid, uid, role)
      if (disposition.destination) {
        onSelfRoleChange(role)
        return
      }
      setRoleMessage('Perfil actualizado.')
      if (disposition.refreshUsers) await refresh()
    } catch (e) { setError(errorText(e)) }
    finally { setSavingRoleUid('') }
  }
  const publishApk = async () => {
    if (!storage || !db || !apkFile) return
    if (!apkFile.name.toLowerCase().endsWith('.apk')) { setError('Selecciona un archivo .apk.'); return }
    setSaving(true); setError('')
    try {
      const target = ref(storage, 'releases/veripago-latest.apk')
      await uploadBytes(target, apkFile, { contentType: 'application/vnd.android.package-archive' })
      const url = await getDownloadURL(target)
      await setDoc(doc(db, 'platform_settings', 'global'), { latestApkUrl: url, latestApkVersion: mobileVersionName, apkReleaseNotes: 'Versión alfa VeriPago', updatedAt: serverTimestamp() }, { merge: true })
      setApkFile(null)
    } catch (e) { setError(errorText(e)) }
    finally { setSaving(false) }
  }
  const matched = orders.filter((o) => o.paymentStatus.startsWith('VERIFIED'))
  const volume = matched.reduce((sum, item) => sum + item.totalAmount, 0)
  return <DashboardShell user={user} eyebrow="CONSOLA DE PLATAFORMA" title="Todo conectado." subtitle="Monitorea la operación y administra la configuración de VeriPago.">
    {error && <div className="inline-error" role="alert">{error}</div>}{roleMessage && <div className="regex-result" role="status">{roleMessage}</div>}<div className="dashboard-tabs"><button className={tab === 'overview' ? 'active' : ''} onClick={() => setTab('overview')}><Wallet size={16} /> Resumen</button><button className={tab === 'rules' ? 'active' : ''} onClick={() => setTab('rules')}><ShieldCheck size={16} /> Reglas Regex</button><button className={tab === 'users' ? 'active' : ''} onClick={() => setTab('users')}><Store size={16} /> Usuarios</button><button className={tab === 'platform' ? 'active' : ''} onClick={() => setTab('platform')}><Smartphone size={16} /> Plataforma</button><button className={tab === 'profile' ? 'active' : ''} onClick={() => setTab('profile')}><UserRound size={16} /> Perfil</button><button className={tab === 'about' ? 'active' : ''} onClick={() => setTab('about')}><Info size={16} /> Acerca de</button></div>
    {tab === 'overview' && <><div className="dashboard-stats"><Stat icon={<Wallet />} label="Volumen verificado" value={formatCOP(volume)} tone="green" /><Stat icon={<BadgeCheck />} label="Pagos conciliados" value={`${matched.length}`} tone="blue" /><Stat icon={<Store />} label="Comercios registrados" value={`${users.filter((u) => u.role === 'COMERCIANTE').length}`} tone="purple" /></div><section className="panel"><div className="panel-heading"><span className="panel-heading-icon"><PackageCheck size={20} /></span><div><h2>Actividad reciente</h2><p>Operación global de VeriPago.</p></div></div><OrderTable orders={orders.slice(0, 20)} filter="" setFilter={() => undefined} onRemoveOrder={async (order) => { setError(''); try { await removeOrderRecord(order.id); await refresh() } catch (e) { setError(errorText(e)) } }} allowRemoveVerified /></section></>}
    {tab === 'rules' && <section className="panel admin-rules">
      <div className="panel-heading"><span className="panel-heading-icon violet"><ShieldCheck size={20} /></span><div><h2>Reglas de notificación</h2><p>Configura qué avisos de Nequi o DaviPlata reconoce VeriPago.</p></div></div>
      <div className="form-row">
        <label className="field-label">Billetera
          <select value={ruleWallet} onChange={(event) => setRuleWallet(event.target.value as ParserWalletChoice)}>
            <option value="NEQUI">Nequi</option>
            <option value="DAVIPLATA">DaviPlata</option>
            {editingRuleId && <option value="CUSTOM">Personalizada / existente</option>}
          </select>
        </label>
        <label className="field-label">Nombre de la regla
          <input value={ruleWallet === 'CUSTOM' ? customWalletName : parserWalletChoices[ruleWallet].walletName} onChange={(event) => { if (ruleWallet === 'CUSTOM') setCustomWalletName(event.target.value) }} readOnly={ruleWallet !== 'CUSTOM'} />
        </label>
      </div>
      <label className="field-label">Paquete Android asociado
        <input value={ruleWallet === 'CUSTOM' ? customAndroidPackage : parserWalletChoices[ruleWallet].androidPackage} onChange={(event) => { if (ruleWallet === 'CUSTOM') setCustomAndroidPackage(event.target.value.trim()) }} readOnly={ruleWallet !== 'CUSTOM'} />
      </label>
      <label className="field-label">Texto de ejemplo para probar la expresión
        <textarea value={regexText} onChange={(event) => setRegexText(event.target.value)} rows={2} />
      </label>
      <label className="field-label">Expresión para monto<input value={amountRegex} onChange={(event) => setAmountRegex(event.target.value)} /></label>
      <label className="field-label">Expresión para remitente<input value={senderRegex} onChange={(event) => setSenderRegex(event.target.value)} /></label>
      <label className="field-label rule-active-control">Estado de la regla
        <select value={ruleEnabled ? 'active' : 'inactive'} disabled={!editingRuleId} onChange={(event) => setRuleEnabled(event.target.value === 'active')}>
          <option value="inactive">Inactiva</option>
          <option value="active">Activa</option>
        </select>
      </label>
      {!editingRuleId && <p className="helper-line">Las reglas nuevas se guardan inactivas. Actívalas después de confirmar una notificación real de esa billetera.</p>}
      <div className="form-actions">
        <button className="button button-outline" onClick={matchRegex}>Probar expresión</button>
        <button className="button button-primary" onClick={saveRule} disabled={saving}>{editingRuleId ? 'Guardar cambios' : 'Guardar regla inactiva'}</button>
        {editingRuleId && <button className="button button-light" onClick={resetRuleForm} disabled={saving}>Cancelar</button>}
      </div>
      {ruleSavedMessage && <div className="regex-result" role="status">{ruleSavedMessage}</div>}
      {parsed && <div className="regex-result"><b>Resultado de prueba local</b><span>Monto: {parsed.amount || '—'}</span><span>Remitente: {parsed.sender || 'Sin coincidencia'}</span></div>}
      <div className="rule-list">
        <div className="panel-heading"><h3>Reglas guardadas</h3><button className="text-action" onClick={() => void refresh()}>Actualizar</button></div>
        {rules.map((rule) => {
          const active = rule.isActive === true
          return <div className="rule-row" key={String(rule.id)}>
            <span className={`rule-dot${active ? ' active' : ''}`} />
            <div className="rule-info"><b>{String(rule.walletName || 'Personalizada')}</b><small>{String(rule.androidPackage || 'Paquete Android por configurar')}</small></div>
            <button className="button button-small button-outline" onClick={() => editRule(rule)}>Editar</button>
            <label className="rule-toggle"><input type="checkbox" checked={active} onChange={(event) => void changeRuleStatus(rule, event.target.checked)} />{active ? 'Activa' : 'Inactiva'}</label>
          </div>
        })}
      </div>
      <p className="helper-line">La prueba local no valida una notificación real ni confirma pagos.</p>
    </section>}
    {tab === 'users' && <section className="panel"><div className="panel-heading"><span className="panel-heading-icon"><Store size={20} /></span><div><h2>Perfiles registrados</h2><p>Asigna el rol correcto para cada cuenta.</p></div></div><div className="user-list">{users.map((profile) => <div className="admin-user-row" key={profile.uid}><img src={profile.photoUrl || brand} alt="" /><span><b>{profile.displayName}</b><small>{profile.email}</small></span><select value={profile.role} onChange={(e) => void changeRole(profile.uid, e.target.value as Role)} disabled={savingRoleUid === profile.uid} aria-label={`Rol de ${profile.displayName}`}><option value="COMERCIANTE">Comerciante</option><option value="ADMINISTRADOR">Administrador</option></select></div>)}</div></section>}
    {tab === 'platform' && <section className="panel platform-panel"><div className="panel-heading"><span className="panel-heading-icon"><Smartphone size={20} /></span><div><h2>Publicar app Android</h2><p>Actualiza el APK que se ofrece para descarga.</p></div></div><div className="form-row"><label className="field-label">Versión Android<input value={mobileVersionName} readOnly /></label><label className="field-label">Archivo APK<input type="file" accept=".apk,application/vnd.android.package-archive" onChange={(e) => setApkFile(e.target.files?.[0] ?? null)} /></label></div><p className="helper-line">{webBuildLabel}</p><button className="button button-primary" onClick={publishApk} disabled={saving || !apkFile}><ArrowDownToLine size={16} /> {saving ? 'Publicando…' : 'Publicar versión'}</button><p className="helper-line"><ShieldCheck size={14} /> El APK estará disponible públicamente desde Storage.</p></section>}
    {tab === 'profile' && <AdminProfilePanel user={user} onUserChange={onUserChange} />}
    {tab === 'about' && <AboutPanel />}
  </DashboardShell>
}

function DashboardShell({ user, eyebrow, title, subtitle, children }: { user: UserProfile; eyebrow: string; title: string; subtitle: string; children: React.ReactNode }) {
  return <main className="dashboard-wrap"><div className="dashboard-back"><span className="role-chip"><span className="live-dot" />{roleNames[user.role]}</span></div><section className="dashboard-heading"><div><div className="eyebrow">{eyebrow}</div><h1>{title}</h1><p>{subtitle}</p></div><div className="dashboard-user"><span className={`avatar-picture ${roleBadgeClass(user.role)}`} aria-hidden="true"><img src={user.photoUrl || brand} alt="" /><span className="avatar-role-indicator" /></span><span><b>{user.displayName}</b><small>{user.email} · Google</small></span><ShieldCheck size={18} /></div></section>{children}</main>
}

function Stat({ icon, label, value, tone }: { icon: React.ReactNode; label: string; value: string; tone: 'green' | 'purple' | 'blue' }) {
  return <article className="stat-card"><span className={`stat-icon ${tone}`}>{icon}</span><div><small>{label}</small><strong>{value}</strong></div></article>
}

function PaymentPill({ status }: { status: string }) {
  const verified = status.startsWith('VERIFIED')
  return <span className={verified ? 'status-chip status-paid' : status === 'CANCELLED' ? 'status-chip status-cancelled' : 'status-chip status-pending'}>{verified ? <BadgeCheck size={13} /> : <Clock3 size={13} />}{status === 'VERIFIED_AUTO' ? 'Verificado' : status === 'VERIFIED_MANUAL' ? 'Confirmado' : status === 'CANCELLED' ? 'Cancelado' : 'Pendiente'}</span>
}

function EmptyState({ title, body, action }: { title: string; body: string; action: () => void }) {
  return <div className="empty-state"><span className="empty-icon"><PackageCheck size={23} /></span><h3>{title}</h3><p>{body}</p><button className="text-link" onClick={action}>Empezar <ArrowRight size={14} /></button></div>
}

function errorText(error: unknown) {
  if (error instanceof Error) return error.message
  return 'No se pudo completar la acción. Inténtalo de nuevo.'
}

function dateLabel(value: NonNullable<OrderRecord['createdAt']>) {
  const date = value instanceof Date ? value : value.toDate()
  return new Intl.DateTimeFormat('es-CO', { dateStyle: 'medium', timeStyle: 'short' }).format(date)
}
