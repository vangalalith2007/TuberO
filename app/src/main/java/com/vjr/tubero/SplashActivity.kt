package com.vjr.tubero

import android.content.Intent
import android.os.Bundle
import android.view.animation.AlphaAnimation
import android.view.animation.Animation
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.vjr.tubero.utils.Logger
import com.vjr.tubero.utils.PreferenceManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashActivity : AppCompatActivity() {
    
    companion object {
        private const val SPLASH_DURATION_MS = 2000L // 2 seconds
    }

    private lateinit var prefs: PreferenceManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        prefs = PreferenceManager(this)
        logAppSignature()
        
        // Check if this is the first launch
        val isFirstLaunch = prefs.isFirstLaunch()
        
        if (!isFirstLaunch) {
            // Not first launch, go directly to MainActivity
            navigateToMain()
            return
        }
        
        // First launch - show splash screen
        setContentView(R.layout.activity_splash)
        
        // Mark as not first launch after showing splash
        prefs.setFirstLaunch(false)
        
        // Navigate to MainActivity after 10 seconds
        lifecycleScope.launch {
            delay(SPLASH_DURATION_MS)
            navigateToMain()
        }
    }
    
    private fun navigateToMain() {
        val phoneNumber = prefs.getPhoneNumber()
        val isVerified = prefs.isPhoneVerified()

        val intent = if (!phoneNumber.isNullOrEmpty() && isVerified) {
            Intent(this, MainActivity::class.java)
        } else {
            Intent(this, LoginActivity::class.java)
        }
        
        startActivity(intent)
        finish()
    }

    private fun logAppSignature() {
        try {
            val info = packageManager.getPackageInfo(packageName, android.content.pm.PackageManager.GET_SIGNATURES)
            info.signatures?.forEach { signature ->
                val md = java.security.MessageDigest.getInstance("SHA")
                md.update(signature.toByteArray())
                val digest = md.digest()
                val hexString = StringBuilder()
                for (b in digest) {
                    hexString.append(String.format("%02X:", b))
                }
                if (hexString.length > 0) {
                    hexString.setLength(hexString.length - 1)
                }
                Logger.d("AppSignature", "SHA-1: $hexString")
            }
        } catch (e: Exception) {
            Logger.e("AppSignature", "Error getting signature", e)
        }
    }
}
