package com.lantonium.veripago.ui

internal const val LISTEN_SESSION_SECONDS = 40

internal enum class ListenMode(val seconds: Int?) {
    TIMED(LISTEN_SESSION_SECONDS),
    CONTINUOUS(null),
}

internal fun listenRemainingSeconds(startedAt: Long, now: Long): Int {
    if (startedAt <= 0L) return LISTEN_SESSION_SECONDS
    val elapsed = ((now - startedAt).coerceAtLeast(0L) / 1_000L).toInt()
    return (LISTEN_SESSION_SECONDS - elapsed).coerceAtLeast(0)
}

internal fun isWalletNotificationPackage(packageName: String): Boolean =
    packageName == "com.nequi.MobileApp" || packageName == "com.davivienda.daviplataapp"
