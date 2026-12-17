package com.example.lelesmart.ui.main

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.lelesmart.R
import com.example.lelesmart.databinding.ActivityMainBinding
import com.example.lelesmart.ui.fcr.FcrFragment
import com.example.lelesmart.ui.home.HomeFragment
import com.example.lelesmart.ui.kolam.KolamFragment
import com.example.lelesmart.ui.laporan.LaporanFragment
import com.example.lelesmart.ui.profile.ProfileFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.bottomNav.labelVisibilityMode =
            com.google.android.material.navigation.NavigationBarView.LABEL_VISIBILITY_LABELED

        binding.bottomNav.setOnItemSelectedListener { item ->

            val fragment: Fragment = when (item.itemId) {
                R.id.nav_home -> HomeFragment()
                R.id.nav_kolam -> KolamFragment()
                R.id.nav_fcr -> FcrFragment()
                R.id.nav_laporan -> LaporanFragment()
                R.id.nav_profil -> ProfileFragment()
                else -> return@setOnItemSelectedListener false
            }

            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit()

            true
        }

        if (savedInstanceState == null) {
            binding.bottomNav.selectedItemId = R.id.nav_home
        }
    }
}
