import { useEffect, useState } from 'react'
import { ShieldCheck, Volume2 } from 'lucide-react'
import brand from '../assets/veripago-brand.webp'
import AccountProfileEditor from './AccountProfileEditor'
import type { UserProfile } from './lib/types'

const voiceTestText = 'VeriPago. Esta es una prueba de voz. El pago de cincuenta mil pesos fue verificado. Esta simulación no corresponde a un pago real.'

export default function AdminProfilePanel({ user, onUserChange }: { user: UserProfile; onUserChange: (user: UserProfile) => void }) {
  const [voiceStatus, setVoiceStatus] = useState('')
  useEffect(() => () => window.speechSynthesis?.cancel(), [])

  const testVoice = () => {
    if (!('speechSynthesis' in window) || typeof SpeechSynthesisUtterance === 'undefined') {
      setVoiceStatus('Este navegador no ofrece lectura en voz alta.')
      return
    }
    window.speechSynthesis.cancel()
    const announcement = new SpeechSynthesisUtterance(voiceTestText)
    announcement.lang = 'es-CO'
    announcement.rate = 0.92
    announcement.onstart = () => setVoiceStatus('Reproduciendo una prueba simulada; no corresponde a un pago.')
    announcement.onend = () => setVoiceStatus('Prueba de voz finalizada.')
    announcement.onerror = () => setVoiceStatus('El navegador no pudo reproducir la prueba. Revisa el audio del dispositivo.')
    window.speechSynthesis.speak(announcement)
  }

  return <div className="admin-profile-layout">
    <section className="panel admin-profile-card">
      <div className="admin-profile-identity">
        <img src={user.photoUrl || brand} alt="" />
        <div><span className="eyebrow">PERFIL ADMINISTRADOR</span><h2>{user.displayName}</h2><p>{user.email}</p><small>Cuenta de Google · Administrador</small></div>
        <ShieldCheck className="admin-profile-verified" size={21} aria-label="Cuenta administradora" />
      </div>
      <AccountProfileEditor user={user} onUserChange={onUserChange} />
    </section>
    <section className="panel admin-profile-card admin-voice-card">
      <div className="panel-heading"><span className="panel-heading-icon violet"><Volume2 size={20} /></span><div><h2>Prueba de texto a voz</h2><p>Escucha el aviso que VeriPago leería al detectar un pago.</p></div></div>
      <p className="admin-voice-sample">“VeriPago. Esta es una prueba de voz. El pago de cincuenta mil pesos fue verificado.”</p>
      <button className="button button-primary" type="button" onClick={testVoice}><Volume2 size={17} /> Probar texto a voz</button>
      <p className="admin-voice-note">Es una simulación de voz. No realiza ni confirma pagos.</p>
      {voiceStatus && <p className="profile-feedback" role="status" aria-live="polite">{voiceStatus}</p>}
    </section>
  </div>
}
