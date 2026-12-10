package com.arfdevs.absolutecinema.presentation.features.dashboard.fragments

import androidx.navigation.fragment.findNavController
import com.arfdevs.absolutecinema.R
import com.arfdevs.absolutecinema.base.BaseFragment
import com.arfdevs.absolutecinema.databinding.FragmentCinemaGenresBinding
import com.arfdevs.absolutecinema.presentation.features.dashboard.adapter.CinemaGenreAdapter
import com.arfdevs.absolutecinema.presentation.features.dashboard.helper.UiEvent
import com.arfdevs.absolutecinema.presentation.features.dashboard.viewmodel.CinemaDashboardViewModel
import com.arfdevs.absolutecinema.presentation.helper.GridSpacingItemDecoration
import com.arfdevs.absolutecinema.presentation.helper.isError
import com.arfdevs.absolutecinema.presentation.helper.launchAndCollectIn
import com.arfdevs.absolutecinema.presentation.helper.state.UiState
import com.arfdevs.absolutecinema.presentation.helper.visibleIf
import org.koin.androidx.viewmodel.ext.android.activityViewModel
import kotlin.getValue

class CinemaGenresFragment : BaseFragment<FragmentCinemaGenresBinding>(
    FragmentCinemaGenresBinding::inflate
) {

    private val viewModel: CinemaDashboardViewModel by activityViewModel()

    private lateinit var genresAdapter: CinemaGenreAdapter

    override fun initView() {
        applyInsets(applyTop = false, applyBottom = false)
        initListeners()
        initObservers()

        viewModel.fetchGenres()
    }

    private fun initListeners() {
        genresAdapter = CinemaGenreAdapter {
            viewModel.selectGenre(it)
            viewModel.onEvent(UiEvent.Navigation.ToCinemaByGenre)
        }

        binding.rvGenres.apply {
            adapter = genresAdapter
            addItemDecoration(GridSpacingItemDecoration(
                spanCount = 2,
                spacing = resources.getDimensionPixelSize(R.dimen._12dp),
                includeEdge = false
            ))
            setHasFixedSize(true)
        }

        binding.tbGenres.setNavigationOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun initObservers() {
        viewModel.genres.launchAndCollectIn(viewLifecycleOwner) { state ->
            val isLoading = state is UiState.Loading
            binding.pbGenres.visibleIf(isLoading)

            val isError = state.isError(true)
            val errorMessage = when (state) {
                is UiState.CommonError -> state.message
                is UiState.Empty -> getString(R.string.general_empty_message)
                is UiState.ErrorConnection -> getString(R.string.general_network_error_message)
                else -> null
            }
            binding.layoutError.visibleIf(isError)
            errorMessage?.let {
                binding.tvError.text = it
            }

            binding.rvGenres.visibleIf(state is UiState.Success)
            if (state is UiState.Success) genresAdapter.submitList(state.data.genres)
        }
    }

}
