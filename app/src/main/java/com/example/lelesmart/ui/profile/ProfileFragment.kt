package com.example.lelesmart.ui.profile

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.lelesmart.R
import com.example.lelesmart.databinding.FragmentProfileBinding
import com.example.lelesmart.ui.auth.LoginActivity

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private fun prefs() =
        requireContext().getSharedPreferences(
            LoginActivity.PREFS,
            Context.MODE_PRIVATE
        )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(
            inflater,
            container,
            false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tampilkanDataProfil()

        // Tombol Ubah Foto
        binding.btnEditFoto.setOnClickListener {
            bukaHalamanEditFoto()
        }

        // Seluruh baris Ubah Foto Profil bisa ditekan
        binding.rowUbahFotoProfil.setOnClickListener {
            bukaHalamanEditFoto()
        }

        binding.btnRiwayat.setOnClickListener { bukaHalamanRiwayat() }

        // Klik nama Aulia Hanifa
        binding.tvAulia.setOnClickListener {
            bukaDetailTim("Aulia")
        }

        // Klik nama Nur Syabila
        binding.tvSyabila.setOnClickListener {
            bukaDetailTim("Syabila")
        }

        // Klik nama Nurain Putri Ramadani
        binding.tvNurain.setOnClickListener {
            bukaDetailTim("Nurain")
        }

        // Tombol keluar akun
        binding.btnLogout.setOnClickListener {
            prefs().edit()
                .putBoolean(LoginActivity.KEY_LOGGED_IN, false)
                .apply()

            startActivity(
                Intent(
                    requireContext(),
                    LoginActivity::class.java
                ).addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
                )
            )
        }
    }

    private fun bukaHalamanRiwayat() {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, RiwayatFragment())
            .addToBackStack(null)
            .commit()
    }

    // Membuka halaman edit foto profil
    private fun bukaHalamanEditFoto() {
        parentFragmentManager.beginTransaction()
            .replace(
                R.id.fragment_container,
                EditProfilePhotoFragment()
            )
            .addToBackStack(null)
            .commit()
    }

    // Menampilkan data dan foto profil
    private fun tampilkanDataProfil() {
        val p = prefs()

        binding.tvNama.text =
            p.getString(LoginActivity.KEY_NAMA, "-")

        binding.tvLokasi.text =
            p.getString(LoginActivity.KEY_LOKASI, "-")

        val foto = p.getString(LoginActivity.KEY_FOTO, null)

        if (foto != null) {
            runCatching {
                binding.ivFoto.setImageURI(Uri.parse(foto))
            }
        } else {
            binding.ivFoto.setImageResource(R.drawable.ic_nav_profil)
        }
    }

    // Memperbarui tampilan saat kembali dari halaman edit foto
    override fun onResume() {
        super.onResume()

        _binding?.let {
            tampilkanDataProfil()
        }
    }

    // Membuka halaman detail anggota tim
    private fun bukaDetailTim(namaAnggota: String) {
        parentFragmentManager.beginTransaction()
            .replace(
                R.id.fragment_container,
                TeamDetailFragment.newInstance(namaAnggota)
            )
            .addToBackStack(null)
            .commit()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
