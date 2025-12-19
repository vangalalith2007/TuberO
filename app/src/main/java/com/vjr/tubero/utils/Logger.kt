package com.vjr.tubero.utils

import android.util.Log
import com.vjr.tubero.BuildConfig

/**
 * Secure logging utility that masks PII and respects build types.
 */
object Logger {
    private const val TAG_PREFIX = "TuberO_"

    fun d(tag: String, message: String) {
        if (BuildConfig.DEBUG) {
            Log.d(TAG_PREFIX + tag, maskPII(message))
        }
    }

    fun e(tag: String, message: String, throwable: Throwable? = null) {
        // Errors are logged even in production but masked
        Log.e(TAG_PREFIX + tag, maskPII(message), throwable)
    }

    fun i(tag: String, message: String) {
        if (BuildConfig.DEBUG) {
            Log.i(TAG_PREFIX + tag, maskPII(message))
        }
    }

    fun w(tag: String, message: String) {
        Log.w(TAG_PREFIX + tag, maskPII(message))
    }

    /**
     * Simple PII masking for phone numbers and coordinates.
     */
    private fun maskPII(message: String): String {
        // Mask phone numbers (e.g., +919876543210 -> +91******3210)
        val phoneRegex = Regex("""\+\d{2,3}\d{10}""")
        var masked = phoneRegex.replace(message) { match ->
            val value = match.value
            value.take(3) + "******" + value.takeLast(4)
        }

        // Mask coordinates (e.g., 12.3456, 78.9012 -> 12.34**, 78.90**)
        val coordRegex = Regex("""\d{1,3}\.\d{4,6}""")
        masked = coordRegex.replace(masked) { match ->
            val value = match.value
            value.substringBefore(".") + "." + value.substringAfter(".").take(2) + "**"
        }

        return masked
    }
}
