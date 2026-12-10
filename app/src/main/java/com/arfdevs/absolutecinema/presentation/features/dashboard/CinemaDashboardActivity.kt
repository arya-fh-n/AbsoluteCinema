package com.arfdevs.absolutecinema.presentation.features.dashboard

import android.os.Bundle
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import com.arfdevs.absolutecinema.base.BaseActivity
import com.arfdevs.absolutecinema.databinding.ActivityCinemaDashboardBinding
import com.arfdevs.absolutecinema.presentation.features.dashboard.adapter.CinemaDashboardAdapter
import com.arfdevs.absolutecinema.presentation.features.dashboard.viewmodel.CinemaDashboardViewModel
import com.arfdevs.absolutecinema.presentation.helper.isError
import com.arfdevs.absolutecinema.presentation.helper.launchAndCollectIn
import com.arfdevs.absolutecinema.presentation.helper.state.UiState
import com.arfdevs.absolutecinema.presentation.helper.visibleIf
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

    override fun initView(savedInstanceState: Bundle?) {
        applyInsets(applyTop = true)
        initListeners()
        initObservers()
        viewModel.fetchPopularMovies()
    }

    private fun initListeners() {
        binding.btnRetry.setOnClickListener {
            viewModel.fetchPopularMovies()
        }

        binding.rvMovies.apply {
            layoutManager = LinearLayoutManager(this@CinemaDashboardActivity)
            adapter = movieAdapter
        }
    }

    private fun initObservers() = with(viewModel) {
        moviesState.launchAndCollectIn(this@CinemaDashboardActivity) { state ->
            val isLoading = state is UiState.Loading
            val isError = state.isError(true)

            binding.progressBar.visibleIf(isLoading)

            binding.layoutError.visibleIf(isError)
            val message = when (state) {
                is UiState.Error -> state.message.ifBlank { "Failed to load movies (Error Code: ${state.errorCode})" }
                is UiState.ErrorEmpty -> state.message.ifBlank { "No movies available." }

                UiState.ErrorConnection -> "Network error. Please check your connection."
                UiState.Empty -> "No data found."
                else -> ""
            }

            if (isError) binding.tvErrorMessage.text = message

            binding.rvMovies.visibleIf(state is UiState.Success)
            if (state is UiState.Success) {
                movieAdapter.submitList(state.data)
            }
        }
    }

    override fun onDestroy() {
        binding.rvMovies.adapter = null
        super.onDestroy()
    }
}