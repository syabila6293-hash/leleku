package com.example.lelesmart.ui.auth

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.lelesmart.databinding.ActivityLoginBinding
import com.example.lelesmart.ui.main.MainActivity

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnGoRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        binding.btnLogin.setOnClickListener {
            val nama = binding.etUsername.text.toString().trim()
            val password = binding.etPassword.text.toString()
            val lokasi = binding.etLokasi.text.toString().trim()

            binding.tilUsername.error = if (nama.isEmpty()) "Nama pengguna wajib diisi" else null
            binding.tilPassword.error = if (password.length < 4) "Kata sandi minimal 4 karakter" else null
            if (nama.isEmpty() || password.length < 4) return@setOnClickListener

            // TODO: ganti dengan autentikasi sungguhan (API / Firebase Auth)
            getSharedPreferences(PREFS, MODE_PRIVATE).edit()
                .putBoolean(KEY_LOGGED_IN, true)
                .putString(KEY_NAMA, nama)
                .putString(KEY_LOKASI, lokasi.ifEmpty { "-" })
                .apply()

            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }

    companion object {
        const val PREFS = "lelesmart_prefs"
        const val KEY_LOGGED_IN = "logged_in"
        const val KEY_NAMA = "nama"
        const val KEY_LOKASI = "lokasi"
        const val KEY_EMAIL_PHONE = "email_phone"
        const val KEY_FOTO = "foto_uri"
    }
}
