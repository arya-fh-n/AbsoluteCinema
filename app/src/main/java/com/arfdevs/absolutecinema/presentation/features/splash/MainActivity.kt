package com.arfdevs.absolutecinema.presentation.features.splash

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AnticipateInterpolator
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.arfdevs.absolutecinema.base.BaseActivity
import com.arfdevs.absolutecinema.databinding.ActivityMainBinding
import com.arfdevs.absolutecinema.presentation.features.dashboard.CinemaDashboardActivity

class MainActivity : BaseActivity<ActivityMainBinding>(
    ActivityMainBinding::inflate,
) {

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        // Custom exit animation: App icon scales up and fades out smoothly
        splashScreen.setOnExitAnimationListener { splashScreenViewProvider ->
            val iconView = splashScreenViewProvider.iconView
            val splashView = splashScreenViewProvider.view

            val scaleX = ObjectAnimator.ofFloat(iconView, View.SCALE_X, 1f, 1.25f)
            val scaleY = ObjectAnimator.ofFloat(iconView, View.SCALE_Y, 1f, 1.25f)
            val iconAlpha = ObjectAnimator.ofFloat(iconView, View.ALPHA, 1f, 0f)
            val splashAlpha = ObjectAnimator.ofFloat(splashView, View.ALPHA, 1f, 0f)

            AnimatorSet().apply {
                playTogether(scaleX, scaleY, iconAlpha, splashAlpha)
                duration = 500L
                interpolator = AnticipateInterpolator()
                addListener(
                    object : AnimatorListenerAdapter() {
                        override fun onAnimationEnd(animation: Animator) {
                            splashScreenViewProvider.remove()
                            navigateToDashboard()
                        }
                    }
                )
                start()
            }
        }
    }

    override fun initView(savedInstanceState: Bundle?) {}

    private fun navigateToDashboard() {
        val intent = Intent(this, CinemaDashboardActivity::class.java)
        startActivity(intent)
        finish()
    }
}