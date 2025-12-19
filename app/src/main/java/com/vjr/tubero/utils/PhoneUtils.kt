package com.vjr.tubero.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.TelephonyManager
import androidx.core.content.ContextCompat
import java.util.Locale

object PhoneUtils {
    
    data class PhoneInfo(
        val countryCode: String,
        val countryName: String?,
        val phoneNumber: String?,
        val phonePrefix: String?,
        val networkOperator: String?
    )
    
    /**
     * Get phone information from device
     * Requires READ_PHONE_STATE permission
     */
    fun getPhoneInfo(context: Context): PhoneInfo {
        val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        
        // Get country code from SIM or network
        val countryCode = getCountryCode(telephonyManager)
        
        // Get country name
        val countryName = CountryCodeMapper.getCountryName(countryCode)
        
        // Get phone prefix
        val phonePrefix = CountryCodeMapper.getPhoneCode(countryCode)
        
        // Get phone number (may be null/empty on many devices)
        val phoneNumber = getPhoneNumber(context, telephonyManager)
        
        // Get network operator name
        val networkOperator = telephonyManager.networkOperatorName
        
        return PhoneInfo(
            countryCode = countryCode,
            countryName = countryName,
            phoneNumber = phoneNumber,
            phonePrefix = phonePrefix,
            networkOperator = networkOperator
        )
    }
    
    /**
     * Get country code from SIM, network, or locale
     */
    private fun getCountryCode(telephonyManager: TelephonyManager): String {
        // Try SIM country first
        var countryCode = telephonyManager.simCountryIso
        
        // If no SIM, try network country
        if (countryCode.isNullOrEmpty()) {
            countryCode = telephonyManager.networkCountryIso
        }
        
        // If still empty, use device locale
        if (countryCode.isNullOrEmpty()) {
            countryCode = Locale.getDefault().country
        }
        
        return countryCode.uppercase()
    }
    
    /**
     * Get phone number from device
     * Note: This often returns null/empty due to carrier/privacy restrictions
     */
    private fun getPhoneNumber(context: Context, telephonyManager: TelephonyManager): String? {
        // Check if we have permission
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_PHONE_STATE
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return null
        }
        
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                // Android 13+ - requires READ_PHONE_NUMBERS permission
                if (ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.READ_PHONE_NUMBERS
                    ) == PackageManager.PERMISSION_GRANTED
                ) {
                    telephonyManager.line1Number
                } else {
                    null
                }
            } else {
                // Below Android 13
                @Suppress("DEPRECATION")
                telephonyManager.line1Number
            }
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Check if phone state permission is granted
     */
    fun hasPhoneStatePermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_PHONE_STATE
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    /**
     * Format phone number with country code
     */
    fun formatPhoneNumber(phoneNumber: String?, countryCode: String): String? {
        if (phoneNumber.isNullOrEmpty()) return null
        
        val prefix = CountryCodeMapper.getPhoneCode(countryCode) ?: return phoneNumber
        
        // Remove any existing prefix or special characters
        val cleanNumber = phoneNumber.replace(Regex("[^0-9]"), "")
        
        // Add prefix if not already present
        return if (cleanNumber.startsWith(prefix.replace("+", ""))) {
            "+$cleanNumber"
        } else {
            "$prefix$cleanNumber"
        }
    }
}
