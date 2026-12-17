package com.example.lelesmart.ui.profile

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import com.example.lelesmart.R
import com.example.lelesmart.databinding.FragmentEditProfilePhotoBinding
import com.example.lelesmart.ui.auth.LoginActivity
import java.io.File
import java.io.FileOutputStream

class EditProfilePhotoFragment : Fragment() {

    private var _binding: FragmentEditProfilePhotoBinding? = null
    private val binding get() = _binding!!

    private var fotoTerpilih: Uri? = null
    private var fotoDihapus = false

    // Memilih foto dari galeri
    private val pilihGaleri =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->

            if (uri == null) return@registerForActivityResult
            if (_binding == null) return@registerForActivityResult

            try {
                val fileSementara = File(
                    requireContext().cacheDir,
                    "galeri_${System.currentTimeMillis()}.jpg"
                )

                requireContext().contentResolver
                    .openInputStream(uri).use { input ->

                        requireNotNull(input) {
                            "Foto tidak dapat dibaca."
                        }

                        FileOutputStream(fileSementara).use { output ->
                            input.copyTo(output)
                        }
                    }

                fotoTerpilih = Uri.fromFile(fileSementara)
                fotoDihapus = false

                binding.ivPreviewPhoto.setImageURI(fotoTerpilih)

                Toast.makeText(
                    requireContext(),
                    "Foto berhasil dipilih.",
                    Toast.LENGTH_SHORT
                ).show()

            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Gagal membuka foto: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

    // Mengambil foto langsung dari kamera
    private val ambilFoto =
        registerForActivityResult(
            ActivityResultContracts.TakePicturePreview()
        ) { bitmap ->

            if (_binding == null) {
                return@registerForActivityResult
            }

            if (bitmap != null) {
                try {
                    val fileSementara = File(
                        requireContext().cacheDir,
                        "kamera_${System.currentTimeMillis()}.jpg"
                    )

                    FileOutputStream(fileSementara).use { output ->
                        bitmap.compress(
                            Bitmap.CompressFormat.JPEG,
                            95,
                            output
                        )
                    }

                    fotoTerpilih = Uri.fromFile(fileSementara)
                    fotoDihapus = false

                    binding.ivPreviewPhoto.setImageURI(fotoTerpilih)

                    Toast.makeText(
                        requireContext(),
                        "Foto berhasil diambil.",
                        Toast.LENGTH_SHORT
                    ).show()

                } catch (e: Exception) {
                    Toast.makeText(
                        requireContext(),
                        "Gagal menyimpan foto: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } else {
                Toast.makeText(
                    requireContext(),
                    "Pengambilan foto dibatalkan.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentEditProfilePhotoBinding.inflate(
            inflater,
            container,
            false
        )

        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val prefs = requireContext().getSharedPreferences(
            LoginActivity.PREFS,
            Context.MODE_PRIVATE
        )

        // Menampilkan nama pengguna
        binding.tvPreviewName.text =
            prefs.getString(LoginActivity.KEY_NAMA, "Nama Pengguna")

        // Menampilkan foto profil yang tersimpan
        val fotoLama = prefs.getString(LoginActivity.KEY_FOTO, null)

        if (fotoLama != null) {
            runCatching {
                binding.ivPreviewPhoto.setImageURI(Uri.parse(fotoLama))
            }.onFailure {
                binding.ivPreviewPhoto.setImageResource(
                    R.drawable.ic_nav_profil
                )
            }
        } else {
            binding.ivPreviewPhoto.setImageResource(
                R.drawable.ic_nav_profil
            )
        }

        // Tombol pilih galeri
        binding.btnChooseGallery.setOnClickListener {
            pilihGaleri.launch("image/*")
        }

        // Tombol ambil foto dari kamera
        binding.btnTakePhoto.setOnClickListener {
            ambilFoto.launch(null)
        }

        // Tombol hapus foto
        binding.btnDeletePhoto.setOnClickListener {

            fotoTerpilih = null
            fotoDihapus = true

            binding.ivPreviewPhoto.setImageResource(
                R.drawable.ic_nav_profil
            )

            Toast.makeText(
                requireContext(),
                "Foto akan dihapus setelah disimpan.",
                Toast.LENGTH_SHORT
            ).show()
        }

        // Tombol simpan foto
        binding.btnSavePhoto.setOnClickListener {

            when {
                fotoDihapus -> {
                    prefs.edit()
                        .remove(LoginActivity.KEY_FOTO)
                        .apply()
                }

                fotoTerpilih != null -> {
                    try {
                        val uriTersimpan =
                            simpanFotoPermanen(fotoTerpilih!!)

                        prefs.edit()
                            .putString(
                                LoginActivity.KEY_FOTO,
                                uriTersimpan.toString()
                            )
                            .apply()

                    } catch (e: Exception) {
                        Toast.makeText(
                            requireContext(),
                            "Gagal menyimpan foto: ${e.message}",
                            Toast.LENGTH_LONG
                        ).show()

                        return@setOnClickListener
                    }
                }

                else -> {
                    Toast.makeText(
                        requireContext(),
                        "Silakan pilih foto terlebih dahulu.",
                        Toast.LENGTH_SHORT
                    ).show()

                    return@setOnClickListener
                }
            }

            Toast.makeText(
                requireContext(),
                "Foto profil berhasil disimpan.",
                Toast.LENGTH_SHORT
            ).show()

            parentFragmentManager.popBackStack()
        }

        // Tombol batal
        binding.btnCancelPhoto.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        // Tombol kembali
        binding.btnBackEditPhoto.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    // Menyimpan foto secara permanen di penyimpanan internal
    private fun simpanFotoPermanen(uri: Uri): Uri {

        val folder = File(
            requireContext().filesDir,
            "profile"
        )

        if (!folder.exists() && !folder.mkdirs()) {
            throw IllegalStateException(
                "Folder penyimpanan foto gagal dibuat."
            )
        }

        val fileTujuan = File(
            folder,
            "foto_profil.jpg"
        )

        requireContext().contentResolver
            .openInputStream(uri).use { input ->

                requireNotNull(input) {
                    "Foto tidak dapat dibaca."
                }

                FileOutputStream(fileTujuan).use { output ->
                    input.copyTo(output)
                }
            }

        return Uri.fromFile(fileTujuan)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
