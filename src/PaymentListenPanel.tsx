import { useEffect, useRef, useState } from 'react'
import { Bell, Check, Clock3, Smartphone } from 'lucide-react'
import brand from '../assets/veripago-brand.webp'
import { watchPaymentNotifications } from './lib/data'
import {
  LISTEN_DURATION_MS,
  newestUnseenWalletNotification,
  secondsRemaining,
  walletNotificationLabel,
  type ListenMode,
  type ListenPhase,
} from './lib/listenerSession'
import { formatCOP } from './lib/money'
import type { PaymentNotificationRecord, UserProfile } from './lib/types'

export default function PaymentListenPanel({ user }: { user: UserProfile }) {
  const [mode, setMode] = useState<ListenMode>('timed')
  const [phase, setPhase] = useState<ListenPhase>('idle')
  const [remaining, setRemaining] = useState(LISTEN_DURATION_MS / 1000)
  const [notifications, setNotifications] = useState<PaymentNotificationRecord[]>([])
  const [captured, setCaptured] = useState<PaymentNotificationRecord | null>(null)
  const [error, setError] = useState('')
  const startedAtRef = useRef(0)
  const seenIdsRef = useRef<ReadonlySet<string>>(new Set())
  const deadlineRef = useRef(0)

  useEffect(() => watchPaymentNotifications(
    user.uid,
    setNotifications,
    (reason) => {
      setError(reason.message || 'No se pudo conectar con las capturas de Android.')
      setPhase('error')
    },
  ), [user.uid])

  useEffect(() => {
    if (phase !== 'listening') return
    const next = newestUnseenWalletNotification(notifications, startedAtRef.current, seenIdsRef.current)
    if (!next) return
    setCaptured(next)
    setRemaining(0)
    setPhase('captured')
  }, [notifications, phase])

  useEffect(() => {
    if (phase !== 'listening' || mode !== 'timed') return
    const tick = () => {
      const seconds = secondsRemaining(deadlineRef.current)
      setRemaining(seconds)
      if (seconds === 0) setPhase('finished')
    }
    tick()
    const timer = window.setInterval(tick, 250)
    return () => window.clearInterval(timer)
  }, [mode, phase])

  const active = phase === 'listening'
  const start = () => {
    seenIdsRef.current = new Set(notifications.map((notification) => notification.id))
    startedAtRef.current = Date.now()
    deadlineRef.current = startedAtRef.current + LISTEN_DURATION_MS
    setRemaining(LISTEN_DURATION_MS / 1000)
    setCaptured(null)
    setError('')
    setPhase('listening')
  }
  const stop = () => setPhase(captured ? 'captured' : 'idle')
  const status = error || phase === 'captured'
    ? error || 'Notificación capturada'
    : phase === 'listening'
      ? mode === 'continuous' ? 'Escuchando hasta que lo detengas' : `Escuchando… ${remaining} segundos`
      : phase === 'finished' ? 'La escucha de 40 segundos terminó' : 'Listo para escuchar'

  return <div className="listen-layout">
    <section className="panel listen-card">
      <div className="panel-heading">
        <span className="panel-heading-icon violet"><Bell size={20} /></span>
        <div><h2>Escuchar pagos</h2><p>Detecta capturas reales sincronizadas desde VeriPago Android.</p></div>
      </div>
      <p className="listen-kicker">NEQUI · DAVIPLATA</p>
      <button
        className={`listen-orb${active ? ' is-listening' : ''}${phase === 'captured' ? ' has-result' : ''}`}
        type="button"
        aria-pressed={active}
        aria-label={active ? 'Detener escucha' : 'Empezar a escuchar pagos'}
        onClick={active ? stop : start}
      >
        <span className="listen-ring ring-one" />
        <span className="listen-ring ring-two" />
        <span className="listen-ring ring-three" />
        <span className="listen-core"><img src={brand} alt="" /></span>
      </button>
      <div className="listen-status" role="status" aria-live="polite">
        {phase === 'captured' ? <Check size={17} /> : phase === 'listening' ? <Clock3 size={17} /> : <Bell size={17} />}
        <b>{active ? 'Pulsa para detener' : 'Pulsa para escuchar'}</b>
        <span>{status}</span>
      </div>
      <div className="listen-mode" aria-label="Duración de la escucha">
        <button type="button" className={mode === 'timed' ? 'active' : ''} disabled={active} onClick={() => setMode('timed')}>40 segundos</button>
        <button type="button" className={mode === 'continuous' ? 'active' : ''} disabled={active} onClick={() => setMode('continuous')}>Modo continuo</button>
      </div>
      <div className="listen-requirement"><Smartphone size={18} /><span><b>Requiere Android activo</b><small>El navegador no puede leer avisos de otras apps. Web recibe en tiempo real las capturas que VeriPago Android sincroniza.</small></span></div>
    </section>
    <section className="panel listen-result-card">
      <div className="panel-heading"><span className="panel-heading-icon"><Check size={19} /></span><div><h2>Última captura</h2><p>Resultado de la sesión de escucha.</p></div></div>
      {captured ? <article className="listen-result">
        <span className={`wallet-result wallet-result--${captured.sourcePackage.includes('davivienda') ? 'daviplata' : 'nequi'}`}>{walletNotificationLabel(captured.sourcePackage)}</span>
        <h3>{captured.extractedAmount === null ? 'Requiere revisión' : formatCOP(captured.extractedAmount)}</h3>
        <p>{captured.extractedSender || 'Remitente no informado por la notificación'}</p>
        <small>{captured.rawTextMasked}</small>
        <div className={`status-chip ${captured.status === 'MATCHED' ? 'status-paid' : 'status-pending'}`}>{captured.status === 'MATCHED' ? 'Pago conciliado' : captured.status === 'NEEDS_REVIEW' ? 'Revisión manual' : 'Sin pedido asociado'}</div>
      </article> : <div className="listen-empty"><Bell size={26} /><b>Aún no hay una captura en esta sesión</b><p>Inicia la escucha y recibe la PUSH real de Nequi o DaviPlata en el Android vinculado.</p></div>}
    </section>
  </div>
}
