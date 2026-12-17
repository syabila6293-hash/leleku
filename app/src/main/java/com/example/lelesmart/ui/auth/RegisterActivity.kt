package com.example.lelesmart.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.lelesmart.databinding.ActivityRegisterBinding
import com.example.lelesmart.ui.main.MainActivity

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnGoLogin.setOnClickListener {
            finish()
        }

        binding.btnRegister.setOnClickListener {
            registerAccount()
        }
    }

    private fun registerAccount() {
        val nama = binding.etFullName.text?.toString()?.trim().orEmpty()
        val kontak = binding.etEmailPhone.text?.toString()?.trim().orEmpty()
        val lokasi = binding.etLocation.text?.toString()?.trim().orEmpty()
        val password = binding.etRegisterPassword.text?.toString().orEmpty()
        val konfirmasi = binding.etConfirmPassword.text?.toString().orEmpty()

        binding.tilFullName.error = if (nama.isEmpty()) "Nama lengkap wajib diisi" else null
        binding.tilEmailPhone.error = if (kontak.isEmpty()) "Email atau nomor HP wajib diisi" else null
        binding.tilLocation.error = if (lokasi.isEmpty()) "Lokasi budidaya wajib diisi" else null
        binding.tilRegisterPassword.error =
            if (password.length < 8) "Kata sandi minimal 8 karakter" else null
        binding.tilConfirmPassword.error =
            if (konfirmasi.isEmpty() || konfirmasi != password) "Konfirmasi kata sandi tidak sesuai" else null

        if (
            nama.isEmpty() || kontak.isEmpty() || lokasi.isEmpty() ||
            password.length < 8 || konfirmasi != password
        ) {
            return
        }

        // Penyimpanan lokal untuk prototipe. Autentikasi API akan dihubungkan kemudian.
        getSharedPreferences(LoginActivity.PREFS, MODE_PRIVATE).edit()
            .putBoolean(LoginActivity.KEY_LOGGED_IN, true)
            .putString(LoginActivity.KEY_NAMA, nama)
            .putString(LoginActivity.KEY_LOKASI, lokasi)
            .putString(LoginActivity.KEY_EMAIL_PHONE, kontak)
            .apply()

        Toast.makeText(this, "Pendaftaran berhasil. Selamat datang di Leleku!", Toast.LENGTH_LONG).show()
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
