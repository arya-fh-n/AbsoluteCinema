package com.arfdevs.absolutecinema.presentation.features.detail

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.arfdevs.absolutecinema.R
import com.arfdevs.absolutecinema.base.BaseActivity
import com.arfdevs.absolutecinema.databinding.ActivityCinemaDetailBinding

class CinemaDetailActivity : BaseActivity<ActivityCinemaDetailBinding>(
    ActivityCinemaDetailBinding::inflate
) {

    override fun initView(savedInstanceState: Bundle?) {
        applyInsets(true)
    }

}