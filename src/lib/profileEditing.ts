export type EditableProfile = {
  displayName: string
  photoUrl: string
}

export function normalizeEditableProfile(profile: EditableProfile): EditableProfile {
  return {
    displayName: profile.displayName.trim().replace(/\s+/g, ' '),
    photoUrl: profile.photoUrl.trim(),
  }
}

export function validateEditableProfile(profile: EditableProfile): string {
  const normalized = normalizeEditableProfile(profile)
  if (normalized.displayName.length < 2) return 'Escribe un nombre visible de al menos 2 caracteres.'
  if (normalized.displayName.length > 100) return 'El nombre visible no puede superar 100 caracteres.'
  if (normalized.photoUrl.length > 500) return 'La dirección de la foto no puede superar 500 caracteres.'
  if (normalized.photoUrl && !/^https:\/\/\S+$/i.test(normalized.photoUrl)) {
    return 'La foto debe usar una dirección HTTPS válida o quedar vacía.'
  }
  return ''
}
