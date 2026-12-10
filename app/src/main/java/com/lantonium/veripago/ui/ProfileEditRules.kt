package com.lantonium.veripago.ui

internal data class ProfileEditDraft(
    val displayName: String,
    val photoUrl: String,
)

internal fun validateProfileEdit(draft: ProfileEditDraft): String? {
    val displayName = draft.displayName.trim()
    val photoUrl = draft.photoUrl.trim()
    return when {
        displayName.length !in 2..80 -> "El nombre debe tener entre 2 y 80 caracteres."
        photoUrl.isBlank() -> null
        !photoUrl.startsWith("https://") -> "La foto debe usar una dirección HTTPS."
        photoUrl.length > 500 -> "La dirección de la foto no puede superar 500 caracteres."
        photoUrl.any(Char::isWhitespace) -> "La dirección de la foto no puede contener espacios."
        else -> null
    }
}

internal fun ProfileEditDraft.normalized() = copy(
    displayName = displayName.trim(),
    photoUrl = photoUrl.trim(),
)
