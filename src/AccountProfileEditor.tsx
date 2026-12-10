import { useEffect, useState } from 'react'
import { Save, UserRound } from 'lucide-react'
import brand from '../assets/veripago-brand.webp'
import { updateOwnProfile } from './lib/data'
import { normalizeEditableProfile, validateEditableProfile } from './lib/profileEditing'
import type { UserProfile } from './lib/types'

export default function AccountProfileEditor({ user, onUserChange }: { user: UserProfile; onUserChange: (user: UserProfile) => void }) {
  const [displayName, setDisplayName] = useState(user.displayName)
  const [photoUrl, setPhotoUrl] = useState(user.photoUrl)
  const [saving, setSaving] = useState(false)
  const [feedback, setFeedback] = useState('')
  const [error, setError] = useState('')

  useEffect(() => {
    setDisplayName(user.displayName)
    setPhotoUrl(user.photoUrl)
  }, [user.displayName, user.photoUrl])

  const draft = normalizeEditableProfile({ displayName, photoUrl })
  const changed = draft.displayName !== user.displayName || draft.photoUrl !== user.photoUrl

  const save = async () => {
    const validationError = validateEditableProfile(draft)
    if (validationError) {
      setError(validationError)
      setFeedback('')
      return
    }
    setSaving(true)
    setError('')
    setFeedback('')
    try {
      const saved = await updateOwnProfile(user.uid, draft)
      setDisplayName(saved.displayName)
      setPhotoUrl(saved.photoUrl)
      onUserChange({ ...user, ...saved })
      setFeedback('Perfil actualizado.')
    } catch (reason) {
      setError(reason instanceof Error ? reason.message : 'No se pudo actualizar el perfil.')
    } finally {
      setSaving(false)
    }
  }

  const reset = () => {
    setDisplayName(user.displayName)
    setPhotoUrl(user.photoUrl)
    setError('')
    setFeedback('')
  }

  return <div className="account-profile-editor">
    <div className="account-profile-editor-preview">
      <img src={photoUrl || brand} alt="" />
      <span><b>{displayName || 'Tu perfil'}</b><small>{user.email}</small></span>
      <UserRound size={18} aria-hidden="true" />
    </div>
    <label className="field-label">Nombre visible
      <input value={displayName} onChange={(event) => setDisplayName(event.target.value)} maxLength={100} autoComplete="name" />
    </label>
    <label className="field-label">Foto de perfil (URL HTTPS)
      <input value={photoUrl} onChange={(event) => setPhotoUrl(event.target.value)} maxLength={500} inputMode="url" placeholder="https://…" />
    </label>
    <div className="form-actions">
      <button className="button button-primary" type="button" onClick={() => void save()} disabled={saving || !changed}>
        <Save size={16} /> {saving ? 'Guardando…' : 'Guardar perfil'}
      </button>
      {changed && <button className="button button-light" type="button" onClick={reset} disabled={saving}>Descartar</button>}
    </div>
    {(feedback || error) && <p className={`profile-feedback${error ? ' error' : ''}`} role={error ? 'alert' : 'status'}>{error || feedback}</p>}
  </div>
}
