package com.shahartal.myquietchannel

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RadioRetryPolicyTest {
    @Test
    fun retriesImmediatelyWhenOnlineAndNoAttemptHasBeenMade() {
        assertTrue(RadioRetryPolicy.shouldRetry(true, false, 1_000L, null))
    }

    @Test
    fun waitsBetweenFailedAttempts() {
        assertFalse(RadioRetryPolicy.shouldRetry(true, false, 9_999L, 5_000L))
        assertTrue(RadioRetryPolicy.shouldRetry(true, false, 10_000L, 5_000L))
    }

    @Test
    fun doesNotRetryWhileOfflineOrAlreadyPlaying() {
        assertFalse(RadioRetryPolicy.shouldRetry(false, false, 10_000L, null))
        assertFalse(RadioRetryPolicy.shouldRetry(true, true, 10_000L, null))
    }
}
