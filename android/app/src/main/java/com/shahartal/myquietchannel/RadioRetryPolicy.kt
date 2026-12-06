package com.shahartal.myquietchannel

/** Pure retry decisions for the continuous radio mode. */
internal object RadioRetryPolicy {
    const val RETRY_INTERVAL_MS = 10_000L

    fun shouldRetry(
        isOnline: Boolean,
        isPlaying: Boolean,
        nowMs: Long,
        lastAttemptMs: Long?,
    ): Boolean = isOnline && !isPlaying &&
        (lastAttemptMs == null || nowMs - lastAttemptMs >= RETRY_INTERVAL_MS)
}
