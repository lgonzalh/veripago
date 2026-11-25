package com.lantonium.veripago.ui

/**
 * The secure setting stores a colon-separated list of flattened service components.
 * Match the package segment exactly so similarly named packages cannot grant access.
 */
internal fun hasPaymentListenerAccess(enabledListeners: String?, packageName: String): Boolean {
    if (packageName.isBlank()) return false
    return enabledListeners.orEmpty().split(':').any { component ->
        val separator = component.indexOf('/')
        separator > 0 &&
            component.substring(0, separator) == packageName &&
            component.substring(separator + 1).isNotBlank()
    }
}
