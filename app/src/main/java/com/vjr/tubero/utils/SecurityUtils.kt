package com.vjr.tubero.utils

import android.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

object SecurityUtils {

    // MUST match the key/IV in encrypt_upi.py
    private const val KEY = "TuberoSecureKey!" // 16 chars
    private const val IV = "TuberoSecureInit"  // 16 chars
    private const val ALGORITHM = "AES/CBC/PKCS5Padding"

    fun decrypt(encryptedData: String): String {
        return try {
            val keySpec = SecretKeySpec(KEY.toByteArray(Charsets.UTF_8), "AES")
            val ivSpec = IvParameterSpec(IV.toByteArray(Charsets.UTF_8))

            val cipher = Cipher.getInstance(ALGORITHM)
            cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec)

            val decodedBytes = Base64.decode(encryptedData, Base64.DEFAULT)
            val decryptedBytes = cipher.doFinal(decodedBytes)

            String(decryptedBytes, Charsets.UTF_8)
        } catch (e: Exception) {
            Logger.e("SecurityUtils", "Decryption failed", e)
            ""
        }
    }
}
