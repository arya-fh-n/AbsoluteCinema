package com.arfdevs.absolutecinema.presentation.features.dashboard

import android.os.Bundle
import android.widget.Toast
import androidx.paging.LoadState
import androidx.recyclerview.widget.GridLayoutManager
import com.arfdevs.absolutecinema.R
import com.arfdevs.absolutecinema.base.BaseActivity
import com.arfdevs.absolutecinema.databinding.ActivityCinemaDashboardBinding
import com.arfdevs.absolutecinema.presentation.features.dashboard.adapter.CinemaDashboardAdapter
import com.arfdevs.absolutecinema.presentation.features.dashboard.adapter.CinemaDashboardLoadStateAdapter
import com.arfdevs.absolutecinema.presentation.features.dashboard.viewmodel.CinemaDashboardViewModel
import com.arfdevs.absolutecinema.presentation.helper.GridSpacingItemDecoration
import com.arfdevs.absolutecinema.presentation.helper.launchAndCollectIn
import com.arfdevs.absolutecinema.presentation.helper.visibleIf
import com.arfdevs.absolutecinema.utils.timberDebug
import org.koin.androidx.viewmodel.ext.android.viewModel

class CinemaDashboardActivity : BaseActivity<ActivityCinemaDashboardBinding>(
    ActivityCinemaDashboardBinding::inflate,
) {

    private val viewModel: CinemaDashboardViewModel by viewModel()

    private val movieAdapter by lazy {
        CinemaDashboardAdapter { movie ->
            Toast.makeText(this, movie.title, Toast.LENGTH_SHORT).show()
        }
    }

    private val footerStateAdapter by lazy {
        CinemaDashboardLoadStateAdapter {
            movieAdapter.retry()
        }
    }

    private val headerStateAdapter by lazy {
        CinemaDashboardLoadStateAdapter {
            movieAdapter.retry()
        }
    }

    override fun initView(savedInstanceState: Bundle?) {
        applyInsets(applyTop = true)
        initListeners()
        initObservers()
    }

    private fun initListeners() {
        binding.rvMovies.apply {
            layoutManager = GridLayoutManager(this@CinemaDashboardActivity, 2)
            adapter = movieAdapter.withLoadStateHeaderAndFooter(
                footer = footerStateAdapter,
                header = headerStateAdapter
            )
            setHasFixedSize(true)
            if (itemDecorationCount == 0) {
                addItemDecoration(
                    GridSpacingItemDecoration(
                        spanCount = 2,
                        spacing = resources.getDimensionPixelSize(R.dimen._12dp),
                    )
                )
            }
        }
    }

    private fun initObservers() = with(viewModel) {
        popularMovies.launchAndCollectIn(this@CinemaDashboardActivity) {
            movieAdapter.submitData(it)
        }

        movieAdapter.loadStateFlow.launchAndCollectIn(this@CinemaDashboardActivity) {loadStates ->
            timberDebug("Refresh: ${loadStates.refresh} | Append: ${loadStates.append}")
            val refreshState = loadStates.refresh
            val appendState = loadStates.append
            val prependState = loadStates.prepend

            val isRefreshing = listOf(refreshState, appendState, prependState).any {
                it is LoadState.Loading
            }

            binding.pbDashboard.visibleIf(isRefreshing)

            val isEmpty = listOf(refreshState, appendState, prependState).any {
                it is LoadState.NotLoading && movieAdapter.itemCount == 0
            }

            val refreshError = loadStates.refresh as? LoadState.Error
            val appendError = loadStates.append as? LoadState.Error
            val prependError = loadStates.prepend as? LoadState.Error
            val hasError = listOf(refreshError, appendError, prependError).any {
                it != null
            }

            val error = listOf(refreshError, appendError, prependError).firstNotNullOfOrNull {
                it?.error?.localizedMessage
            } ?: getString(R.string.general_error_message)

            binding.layoutError.visibleIf(hasError)
            if (hasError) binding.tvErrorMessage.text = error

            binding.rvMovies.visibleIf(movieAdapter.itemCount > 0)
        }
    }

    override fun onDestroy() {
        binding.rvMovies.adapter = null
        super.onDestroy()
    }
}