import { useEffect, useState } from 'react'
import { Check } from 'lucide-react'
import { saveMerchantAdjustments } from './lib/merchantAdjustments'
import type { MerchantAdjustments, UserProfile } from './lib/types'

type Props = {
  user: UserProfile
  value: MerchantAdjustments
  onChange: (adjustments: MerchantAdjustments) => void
}

export default function MerchantAdjustmentsPanel({ user, value, onChange }: Props) {
  const [draft, setDraft] = useState(value)
  const [working, setWorking] = useState(false)
  const [message, setMessage] = useState('')
  useEffect(() => { setDraft(value) }, [value])
  const update = (key: 'perProduct' | 'perOrder', changes: Partial<MerchantAdjustments['perProduct']>) => setDraft((current) => ({ ...current, [key]: { ...current[key], ...changes } }))
  const save = async () => {
    for (const [label, rule] of [['Por producto', draft.perProduct], ['Por pedido', draft.perOrder]] as const) {
      if (rule.enabled && (!Number.isFinite(rule.value) || rule.value <= 0)) { setMessage(`${label}: escribe un valor mayor que cero o desactiva el ajuste.`); return }
      if (rule.mode === 'PERCENT' && rule.value > 100) { setMessage(`${label}: el porcentaje no puede superar 100%.`); return }
      if (rule.mode === 'FIXED' && (!Number.isSafeInteger(rule.value) || rule.value > 1_000_000_000)) { setMessage(`${label}: usa un monto entero de hasta $ 1.000.000.000.`); return }
    }
    setWorking(true); setMessage('')
    try {
      await saveMerchantAdjustments(user.uid, draft)
      onChange(draft)
      setMessage('Ajustes guardados para este comercio.')
    } catch (error) { setMessage(error instanceof Error ? error.message : 'No se pudieron guardar los ajustes.') }
    finally { setWorking(false) }
  }
  return <section className="panel catalog-fees-panel">
    <div className="panel-heading"><span className="panel-heading-icon violet"><Check size={19} /></span><div><h2>Ajustes del negocio</h2><p>Se suman al total del pedido.</p></div><button className="button button-small button-primary" onClick={save} disabled={working}>{working ? 'Guardando…' : 'Guardar'}</button></div>
    <div className="catalog-fees-grid">
      {([['perProduct', 'Por producto'], ['perOrder', 'Por pedido']] as const).map(([key, label]) => <div className="catalog-fee-card" key={key}>
        <label className="catalog-checkbox"><input type="checkbox" checked={draft[key].enabled} onChange={(event) => update(key, { enabled: event.target.checked })} /> {label}</label>
        <div className="catalog-fee-inputs"><select aria-label={`Tipo de ajuste ${label}`} value={draft[key].mode} onChange={(event) => update(key, { mode: event.target.value as 'FIXED' | 'PERCENT' })}><option value="FIXED">Valor ($)</option><option value="PERCENT">Porcentaje (%)</option></select><input aria-label={`Monto ${label}`} type="number" min="0" max={draft[key].mode === 'PERCENT' ? 100 : 1_000_000_000} step={draft[key].mode === 'PERCENT' ? '0.01' : '1'} value={draft[key].value || ''} onChange={(event) => update(key, { value: Number(event.target.value) })} placeholder={draft[key].mode === 'FIXED' ? '$ 0' : '0%'} disabled={!draft[key].enabled} /></div>
      </div>)}
    </div>
    <p className={`catalog-message${message && !message.startsWith('Ajustes') ? ' error' : ''}`} role="status">{message || 'El ajuste por producto se multiplica por cantidad; el ajuste por pedido se aplica al subtotal.'}</p>
  </section>
}
