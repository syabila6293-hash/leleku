package com.example.lelesmart.ui.splash

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.lelesmart.databinding.ActivitySplashBinding
import com.example.lelesmart.ui.auth.LoginActivity
import com.example.lelesmart.ui.main.MainActivity

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        Handler(Looper.getMainLooper()).postDelayed({
            val prefs = getSharedPreferences(LoginActivity.PREFS, MODE_PRIVATE)
            val sudahLogin = prefs.getBoolean(LoginActivity.KEY_LOGGED_IN, false)
            val tujuan = if (sudahLogin) MainActivity::class.java else LoginActivity::class.java
            startActivity(Intent(this, tujuan))
            finish()
        }, SPLASH_DELAY_MS)
    }

    companion object {
        private const val SPLASH_DELAY_MS = 2000L
    }
}
