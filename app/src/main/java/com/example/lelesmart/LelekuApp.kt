package com.example.lelesmart

import android.app.Activity
import android.app.Application
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.lelesmart.model.KolamRepository
import com.example.lelesmart.ui.auth.LoginActivity
import com.example.lelesmart.ui.auth.RegisterActivity

class LelekuApp : Application() {
    override fun onCreate() {
        super.onCreate()
        KolamRepository.init(this)
        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            override fun onActivityStarted(a: Activity) = pasangLogo(a)
            override fun onActivityCreated(a: Activity, s: Bundle?) {}
            override fun onActivityResumed(a: Activity) {}
            override fun onActivityPaused(a: Activity) {}
            override fun onActivityStopped(a: Activity) {}
            override fun onActivitySaveInstanceState(a: Activity, s: Bundle) {}
            override fun onActivityDestroyed(a: Activity) {}
        })
    }

    /** Logo di pojok kanan atas; isi halaman digeser ke bawah agar tidak tertutup. */
    private fun pasangLogo(a: Activity) {
        val root = a.findViewById<FrameLayout>(android.R.id.content) ?: return
        if (root.findViewWithTag<ImageView>("logo") != null) return
        val isi = root.getChildAt(0) ?: return
        fun dp(n: Int) = (n * a.resources.displayMetrics.density).toInt()

        val logo = ImageView(a).apply {
            tag = "logo"
            setImageResource(R.drawable.logo_leleku)
            contentDescription = "Logo Leleku"
        }
        // Login dan register tanpa logo, tetapi tetap diberi jarak dari status bar
        val pakaiLogo = a !is LoginActivity && a !is RegisterActivity
        if (!pakaiLogo) logo.visibility = View.GONE
        root.addView(logo, FrameLayout.LayoutParams(dp(64), dp(44), Gravity.TOP or Gravity.END))

        fun atur(atas: Int) {
            (logo.layoutParams as ViewGroup.MarginLayoutParams).apply { topMargin = atas + dp(2); marginEnd = dp(12) }
            (isi.layoutParams as ViewGroup.MarginLayoutParams).topMargin = atas + if (pakaiLogo) dp(48) else 0
            root.requestLayout()
        }
        atur(0)
        ViewCompat.setOnApplyWindowInsetsListener(root) { _, insets ->
            atur(insets.getInsets(WindowInsetsCompat.Type.statusBars()).top)
            insets
        }
        ViewCompat.requestApplyInsets(root)
    }
}
