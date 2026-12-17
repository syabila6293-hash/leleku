package com.example.lelesmart.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.lelesmart.R

class TeamDetailFragment : Fragment() {

    companion object {
        private const val ARG_ANGGOTA = "anggota"

        fun newInstance(namaAnggota: String): TeamDetailFragment {
            return TeamDetailFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_ANGGOTA, namaAnggota)
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_team_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val imgTeamPhoto = view.findViewById<ImageView>(R.id.imgTeamPhoto)
        val tvTeamName = view.findViewById<TextView>(R.id.tvTeamName)
        val tvTeamNim = view.findViewById<TextView>(R.id.tvTeamNim)
        val tvTeamRole = view.findViewById<TextView>(R.id.tvTeamRole)
        val tvTeamDescription = view.findViewById<TextView>(R.id.tvTeamDescription)
        val btnBackTeam = view.findViewById<TextView>(R.id.btnBackTeam)

        // Masukkan foto asli
        when (arguments?.getString(ARG_ANGGOTA)) {
            "Aulia" -> imgTeamPhoto.setImageResource(R.drawable.aulia)
            "Syabila" -> imgTeamPhoto.setImageResource(R.drawable.nur_syabila)
            "Nurain" -> imgTeamPhoto.setImageResource(R.drawable.nurain)
        }

        when (arguments?.getString(ARG_ANGGOTA)) {
            "Aulia" -> {
                tvTeamName.text = "Aulia Hanifa"
                tvTeamNim.text = "NIM: 6304240025"
                tvTeamRole.text = "System Analyst & UI/UX Designer"
                tvTeamDescription.text =
                    "Bertanggung jawab menganalisis kebutuhan sistem, " +
                    "menentukan kebutuhan aplikasi, merancang alur sistem, " +
                    "dan membuat desain tampilan UI/UX aplikasi Leleku."
            }

            "Syabila" -> {
                tvTeamName.text = "Nur Syabila"
                tvTeamNim.text = "NIM: 6304240023"
                tvTeamRole.text = "Frontend Developer"
                tvTeamDescription.text =
                    "Bertanggung jawab mengembangkan tampilan aplikasi Android " +
                    "menggunakan Kotlin, membangun antarmuka pengguna, dan " +
                    "menghubungkan tampilan dengan API."
            }

            "Nurain" -> {
                tvTeamName.text = "Nurain Putri Ramadani"
                tvTeamNim.text = "NIM: 6304240003"
                tvTeamRole.text = "Backend Developer"
                tvTeamDescription.text =
                    "Bertanggung jawab mengembangkan REST API menggunakan Laravel, " +
                    "mengelola database, memproses data, dan memastikan komunikasi " +
                    "antara aplikasi dan server berjalan."
            }

            else -> {
                tvTeamName.text = "Anggota Tim"
                tvTeamNim.text = "NIM: -"
                tvTeamRole.text = "Tim Pengembang Leleku"
                tvTeamDescription.text = "Informasi anggota belum tersedia."
            }
        }

        btnBackTeam.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }
}
