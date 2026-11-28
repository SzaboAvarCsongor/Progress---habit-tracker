package com.example.progr3ss

import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.progr3ss.databinding.ActivitySplashBinding
import com.example.progr3ss.repository.AuthRepository
import com.example.progr3ss.utils.SessionManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    companion object {
        private const val TAG = "SplashActivity"
        private const val MIN_SPLASH_TIME = 2000L
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)
        Log.d(TAG, "onCreate: SplashActivity created.")

        binding.splashContent.alpha = 0f
        binding.splashContent.animate().alpha(1f).setDuration(1000).start()

        lifecycleScope.launch {
            val start = SystemClock.elapsedRealtime()
            val loggedIn = tryAutoLogin()

            // Az animáció legalább 2 másodpercig látszódjon
            val remaining = MIN_SPLASH_TIME - (SystemClock.elapsedRealtime() - start)
            if (remaining > 0) delay(remaining)

            val intent = Intent(this@SplashActivity, MainActivity::class.java)
                .putExtra(MainActivity.EXTRA_LOGGED_IN, loggedIn)
            startActivity(intent)
            finish()
        }
    }

    private suspend fun tryAutoLogin(): Boolean {
        val session = SessionManager(applicationContext)
        val refreshToken = session.fetchRefreshToken() ?: return false

        return try {
            val response = AuthRepository(applicationContext).refresh(refreshToken)
            val tokens = response.body()
            if (response.isSuccessful && tokens != null) {
                session.saveTokens(tokens.accessToken, tokens.refreshToken)
                Log.d(TAG, "Auto-login OK")
                true
            } else {
                Log.d(TAG, "Auto-login failed: ${response.code()}")
                session.clearAuthToken()
                false
            }
        } catch (e: Exception) {
            // Hálózati hiba: a tokent nem töröljük, de a Login képernyőre megyünk
            Log.d(TAG, "Auto-login error: ${e.message}")
            false
        }
    }

    override fun onStart() { super.onStart(); Log.d(TAG, "onStart: SplashActivity") }
    override fun onResume() { super.onResume(); Log.d(TAG, "onResume: SplashActivity") }
    override fun onPause() { super.onPause(); Log.d(TAG, "onPause: SplashActivity") }
    override fun onStop() { super.onStop(); Log.d(TAG, "onStop: SplashActivity") }
    override fun onRestart() { super.onRestart(); Log.d(TAG, "onRestart: SplashActivity") }
    override fun onDestroy() { super.onDestroy(); Log.d(TAG, "onDestroy: SplashActivity") }
}