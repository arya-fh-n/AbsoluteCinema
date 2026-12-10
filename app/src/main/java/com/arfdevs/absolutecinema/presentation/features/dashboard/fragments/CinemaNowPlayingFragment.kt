package com.arfdevs.absolutecinema.presentation.features.dashboard.fragments

import androidx.paging.LoadState
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.SimpleItemAnimator
import com.arfdevs.absolutecinema.R
import com.arfdevs.absolutecinema.base.BaseFragment
import com.arfdevs.absolutecinema.databinding.FragmentCinemaNowPlayingBinding
import com.arfdevs.absolutecinema.presentation.features.dashboard.adapter.CinemaDashboardAdapter
import com.arfdevs.absolutecinema.presentation.features.dashboard.adapter.CinemaDashboardLoadStateAdapter
import com.arfdevs.absolutecinema.presentation.features.dashboard.helper.UiEvent
import com.arfdevs.absolutecinema.presentation.features.dashboard.viewmodel.CinemaDashboardViewModel
import com.arfdevs.absolutecinema.presentation.helper.GridSpacingItemDecoration
import com.arfdevs.absolutecinema.presentation.helper.launchAndCollectIn
import com.arfdevs.absolutecinema.presentation.helper.showToast
import com.arfdevs.absolutecinema.presentation.helper.visibleIf
import org.koin.androidx.viewmodel.ext.android.activityViewModel

class CinemaNowPlayingFragment : BaseFragment<
    FragmentCinemaNowPlayingBinding>(
    FragmentCinemaNowPlayingBinding::inflate
) {

    private val viewModel: CinemaDashboardViewModel by activityViewModel()

    private lateinit var movieAdapter: CinemaDashboardAdapter
    private lateinit var headerStateAdapter: CinemaDashboardLoadStateAdapter
    private lateinit var footerStateAdapter: CinemaDashboardLoadStateAdapter

    override fun initView() {
        applyInsets(applyTop = false, applyBottom = false)
        initListeners()
        initObservers()
    }

    private fun initListeners() {
        movieAdapter = CinemaDashboardAdapter { movie ->
            viewModel.onEvent(UiEvent.Navigation.ToDetail(movie.id))
        }.apply {
            stateRestorationPolicy = RecyclerView.Adapter.StateRestorationPolicy.PREVENT_WHEN_EMPTY
        }

        headerStateAdapter = CinemaDashboardLoadStateAdapter {
            movieAdapter.retry()
        }

        footerStateAdapter = CinemaDashboardLoadStateAdapter {
            movieAdapter.retry()
        }

        val concatAdapter = movieAdapter.withLoadStateHeaderAndFooter(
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
            movieAdapter.retry()
        }

        binding.tbNowPlaying.setOnMenuItemClickListener {
            when (it.itemId) {
                R.id.selectGenres -> {
                    viewModel.onEvent(UiEvent.Navigation.ToGenreSelect)
                    true
                }
                else -> false
            }
        }
    }

    private fun initObservers() = with(viewModel) {
        popularMovies.launchAndCollectIn(viewLifecycleOwner) {
            movieAdapter.submitData(it)
        }

        movieAdapter.loadStateFlow.launchAndCollectIn(viewLifecycleOwner) { loadStates ->
            val refreshState = loadStates.refresh

            val isInitialLoading = refreshState is LoadState.Loading && movieAdapter.itemCount == 0
            val isInitialError = refreshState is LoadState.Error && movieAdapter.itemCount == 0

            binding.pbDashboard.visibleIf(isInitialLoading)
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


            binding.rvMovies.visibleIf(movieAdapter.itemCount > 0)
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
