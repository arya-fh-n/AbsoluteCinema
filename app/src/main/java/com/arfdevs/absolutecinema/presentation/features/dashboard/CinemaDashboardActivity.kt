package com.arfdevs.absolutecinema.presentation.features.dashboard

import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import com.arfdevs.absolutecinema.base.BaseActivity
import com.arfdevs.absolutecinema.databinding.ActivityCinemaDashboardBinding
import com.arfdevs.absolutecinema.presentation.features.dashboard.fragments.CinemaGenresFragmentDirections
import com.arfdevs.absolutecinema.presentation.features.dashboard.fragments.CinemaNowPlayingFragmentDirections
import com.arfdevs.absolutecinema.presentation.features.dashboard.helper.UiEvent
import com.arfdevs.absolutecinema.presentation.features.dashboard.viewmodel.CinemaDashboardViewModel
import com.arfdevs.absolutecinema.presentation.features.detail.CinemaDetailActivity
import com.arfdevs.absolutecinema.presentation.helper.Args
import com.arfdevs.absolutecinema.presentation.helper.launchAndCollectIn
import com.arfdevs.absolutecinema.presentation.helper.showSnackBar
import com.arfdevs.absolutecinema.presentation.helper.showToast
import org.koin.androidx.viewmodel.ext.android.viewModel

class CinemaDashboardActivity : BaseActivity<ActivityCinemaDashboardBinding>(
    ActivityCinemaDashboardBinding::inflate,
) {

    private val viewModel: CinemaDashboardViewModel by viewModel()

    private lateinit var navController: NavController

    override fun initView(savedInstanceState: Bundle?) {
        applyInsets(applyTop = true)

        val navHost =
            supportFragmentManager.findFragmentById(binding.fcvDashboard.id) as NavHostFragment
        navController = navHost.navController

        initListeners()
        initObservers()
    }

    private fun initListeners() {
        onBackPressedDispatcher.addCallback(
            this@CinemaDashboardActivity,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (!navController.navigateUp()) {
                        finish()
                    }
                }
            }
        )
    }

    private fun initObservers() = with(viewModel) {
        uiEvent.launchAndCollectIn(this@CinemaDashboardActivity) { event ->
            when (event) {
                is UiEvent.Navigation.ToDetail -> openCinemaDetail(event.movieId)
                UiEvent.Navigation.ToGenreSelect -> toGenreSelect()
                UiEvent.Navigation.ToCinemaByGenre -> toCinemaByGenre()
                is UiEvent.ShowSnackBar -> showSnackBar(binding.root, event.message)
                is UiEvent.ShowToast -> showToast(event.message)
            }
        }
    }


    private fun toGenreSelect() = navController.navigate(
        CinemaNowPlayingFragmentDirections.actionNowPlayingToGenreSelect()
    )

    private fun toCinemaByGenre() = navController.navigate(
        CinemaGenresFragmentDirections.actionGenreSelectToCinemaByGenre()
    )

    private fun openCinemaDetail(movieId: Int) {
        startActivity(Intent(this@CinemaDashboardActivity, CinemaDetailActivity::class.java).apply {
            putExtra(Args.MOVIE_DETAIL_ID, movieId)
        })
    }

}
