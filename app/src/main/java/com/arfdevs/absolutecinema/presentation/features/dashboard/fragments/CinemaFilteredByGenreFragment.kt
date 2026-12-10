package com.arfdevs.absolutecinema.presentation.features.dashboard.fragments

import androidx.navigation.fragment.findNavController
import androidx.paging.LoadState
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.SimpleItemAnimator
import com.arfdevs.absolutecinema.R
import com.arfdevs.absolutecinema.base.BaseFragment
import com.arfdevs.absolutecinema.databinding.FragmentCinemaFilteredByGenreBinding
import com.arfdevs.absolutecinema.presentation.features.dashboard.adapter.CinemaDashboardAdapter
import com.arfdevs.absolutecinema.presentation.features.dashboard.adapter.CinemaDashboardLoadStateAdapter
import com.arfdevs.absolutecinema.presentation.features.dashboard.helper.UiEvent
import com.arfdevs.absolutecinema.presentation.features.dashboard.viewmodel.CinemaDashboardViewModel
import com.arfdevs.absolutecinema.presentation.helper.GridSpacingItemDecoration
import com.arfdevs.absolutecinema.presentation.helper.launchAndCollectIn
import com.arfdevs.absolutecinema.presentation.helper.showToast
import com.arfdevs.absolutecinema.presentation.helper.visibleIf
import org.koin.androidx.viewmodel.ext.android.activityViewModel
import kotlin.getValue

class CinemaFilteredByGenreFragment : BaseFragment<
    FragmentCinemaFilteredByGenreBinding>(
    FragmentCinemaFilteredByGenreBinding::inflate
) {

    private val viewModel: CinemaDashboardViewModel by activityViewModel()

    private lateinit var filteredByGenreAdapter: CinemaDashboardAdapter
    private lateinit var headerStateAdapter: CinemaDashboardLoadStateAdapter
    private lateinit var footerStateAdapter: CinemaDashboardLoadStateAdapter

    override fun initView() {
        applyInsets(applyTop = false, applyBottom = false)
        initListeners()
        initObservers()
    }

    private fun initListeners() {
        filteredByGenreAdapter = CinemaDashboardAdapter { movie ->
            viewModel.onEvent(UiEvent.Navigation.ToDetail(movie.id))
        }.apply {
            stateRestorationPolicy = RecyclerView.Adapter.StateRestorationPolicy.PREVENT_WHEN_EMPTY
        }

        headerStateAdapter = CinemaDashboardLoadStateAdapter {
            filteredByGenreAdapter.retry()
        }

        footerStateAdapter = CinemaDashboardLoadStateAdapter {
            filteredByGenreAdapter.retry()
        }

        val concatAdapter = filteredByGenreAdapter.withLoadStateHeaderAndFooter(
            footer = footerStateAdapter,
            header = headerStateAdapter
        )

        binding.rvMovies.apply {
            layoutManager = GridLayoutManager(requireContext(), 2).apply {
                spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
                    override fun getSpanSize(position: Int): Int {
                        val hasHeaderLoad = headerStateAdapter.itemCount > 0
                        val hasFooterLoad = footerStateAdapter.itemCount > 0

                        val isHeader = hasHeaderLoad && position == 0
                        val isFooter = hasFooterLoad && position == concatAdapter.itemCount - 1

                        return if (isHeader || isFooter) SPAN_COUNT else 1
                    }
                }.apply {
                    isSpanIndexCacheEnabled = false
                }
            }

            (itemAnimator as? SimpleItemAnimator)?.supportsChangeAnimations = false

            adapter = concatAdapter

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

        binding.btnRetry.setOnClickListener {
            filteredByGenreAdapter.retry()
        }

        binding.tbFilteredByGenre.setNavigationOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun initObservers() = with(viewModel) {
        selectedGenre.launchAndCollectIn(viewLifecycleOwner) {
            if (it != null) binding.tbFilteredByGenre.title =
                getString(R.string.title_filtered_by_genre, it.name)
        }

        movieByGenres.launchAndCollectIn(viewLifecycleOwner) {
            filteredByGenreAdapter.submitData(it)
        }

        filteredByGenreAdapter.loadStateFlow.launchAndCollectIn(viewLifecycleOwner) { loadStates ->
            val refreshState = loadStates.refresh

            val isInitialLoading =
                refreshState is LoadState.Loading && filteredByGenreAdapter.itemCount == 0
            val isInitialError =
                refreshState is LoadState.Error && filteredByGenreAdapter.itemCount == 0

            binding.pbFilteredByGenre.visibleIf(isInitialLoading)
            binding.layoutError.visibleIf(isInitialError)

            if (refreshState is LoadState.Error) {
                val errorMessage =
                    refreshState.error.localizedMessage ?: getString(R.string.general_error_message)

                if (isInitialError) {
                    binding.tvErrorMessage.text = errorMessage
                } else {
                    showToast(errorMessage)
                }
            }


            binding.rvMovies.visibleIf(filteredByGenreAdapter.itemCount > 0)
        }
    }

    override fun onDestroyView() {
        binding.rvMovies.adapter = null
        super.onDestroyView()
    }

    companion object {
        private const val SPAN_COUNT = 2
    }

}
