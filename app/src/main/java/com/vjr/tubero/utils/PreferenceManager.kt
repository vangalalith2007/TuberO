package com.vjr.tubero.utils

import android.content.Context
import android.content.SharedPreferences

/**
 * Manages app preferences, handling migration to secure storage.
 */
class PreferenceManager(context: Context) {
    private val regularPrefs: SharedPreferences = context.getSharedPreferences("upantha_prefs", Context.MODE_PRIVATE)
    private val securePrefs = SecurePrefs(context)

    companion object {
        const val KEY_PHONE_NUMBER = "user_phone_number"
        const val KEY_PHONE_VERIFIED = "phone_verified"
        const val KEY_COUNTRY_CODE = "user_country_code"
        const val KEY_COUNTRY_NAME = "user_country_name"
        const val KEY_PHONE_PREFIX = "user_phone_prefix"
        const val KEY_IS_ONLINE = "operator_is_online"
        const val KEY_PENDING_CALL_LOG_ID = "pending_call_log_id"
        const val KEY_PENDING_CALL_OPERATOR_NAME = "pending_call_operator_name"
        const val KEY_FIRST_LAUNCH = "is_first_launch"
    }

    init {
        migrateIfNeeded()
    }

    private fun migrateIfNeeded() {
        val keysToMigrate = listOf(
            KEY_PHONE_NUMBER,
            KEY_PHONE_VERIFIED,
            KEY_COUNTRY_CODE,
            KEY_COUNTRY_NAME,
            KEY_PHONE_PREFIX
        )

        val editor = regularPrefs.edit()
        var migrated = false

        for (key in keysToMigrate) {
            if (regularPrefs.contains(key)) {
                when (val value = regularPrefs.all[key]) {
                    is String -> securePrefs.putString(key, value)
                    is Boolean -> securePrefs.putBoolean(key, value)
                }
                editor.remove(key)
                migrated = true
            }
        }

        if (migrated) {
            editor.apply()
            Logger.d("PreferenceManager", "Migrated sensitive keys to secure storage")
        }
    }

    fun getPhoneNumber(): String? = securePrefs.getString(KEY_PHONE_NUMBER)
    fun setPhoneNumber(value: String?) = securePrefs.putString(KEY_PHONE_NUMBER, value)

    fun isPhoneVerified(): Boolean = securePrefs.getBoolean(KEY_PHONE_VERIFIED, false)
    fun setPhoneVerified(value: Boolean) = securePrefs.putBoolean(KEY_PHONE_VERIFIED, value)

    fun getCountryCode(): String? = securePrefs.getString(KEY_COUNTRY_CODE)
    fun setCountryCode(value: String?) = securePrefs.putString(KEY_COUNTRY_CODE, value)

    fun getCountryName(): String? = securePrefs.getString(KEY_COUNTRY_NAME, "India")
    fun setCountryName(value: String?) = securePrefs.putString(KEY_COUNTRY_NAME, value)

    fun getPhonePrefix(): String? = securePrefs.getString(KEY_PHONE_PREFIX)
    fun setPhonePrefix(value: String?) = securePrefs.putString(KEY_PHONE_PREFIX, value)

    // Non-sensitive data can stay in regular prefs or go to secure, let's put it in secure for consistency
    fun isOperatorOnline(): Boolean = securePrefs.getBoolean(KEY_IS_ONLINE, false)
    fun setOperatorOnline(value: Boolean) = securePrefs.putBoolean(KEY_IS_ONLINE, value)

    fun getPendingCallLogId(): String? = regularPrefs.getString(KEY_PENDING_CALL_LOG_ID, null)
    fun getPendingCallOperatorName(): String? = regularPrefs.getString(KEY_PENDING_CALL_OPERATOR_NAME, "Operator")

    fun setPendingCall(logId: String, operatorName: String) {
        regularPrefs.edit().apply {
            putString(KEY_PENDING_CALL_LOG_ID, logId)
            putString(KEY_PENDING_CALL_OPERATOR_NAME, operatorName)
            apply()
        }
    }

    fun clearPendingCall() {
        regularPrefs.edit().apply {
            remove(KEY_PENDING_CALL_LOG_ID)
            remove(KEY_PENDING_CALL_OPERATOR_NAME)
            apply()
        }
    }

    fun isFirstLaunch(): Boolean = regularPrefs.getBoolean(KEY_FIRST_LAUNCH, true)
    fun setFirstLaunch(value: Boolean) = regularPrefs.edit().putBoolean(KEY_FIRST_LAUNCH, value).apply()

    fun clearAll() {
        securePrefs.clear()
        regularPrefs.edit().clear().apply()
    }
}
