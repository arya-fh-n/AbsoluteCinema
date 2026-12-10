package com.arfdevs.absolutecinema.presentation.features.detail.fragment

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.net.toUri
import androidx.paging.LoadState
import androidx.recyclerview.widget.LinearLayoutManager
import com.arfdevs.absolutecinema.R
import com.arfdevs.absolutecinema.databinding.FragmentCinemaReviewsBottomSheetBinding
import com.arfdevs.absolutecinema.domain.model.ReviewModel
import com.arfdevs.absolutecinema.presentation.features.dashboard.adapter.CinemaDashboardLoadStateAdapter
import com.arfdevs.absolutecinema.presentation.features.detail.adapter.ReviewsPagingAdapter
import com.arfdevs.absolutecinema.presentation.features.detail.viewmodel.CinemaDetailViewModel
import com.arfdevs.absolutecinema.presentation.helper.launchAndCollectIn
import com.arfdevs.absolutecinema.presentation.helper.showToast
import com.arfdevs.absolutecinema.presentation.helper.visibleIf
import com.arfdevs.absolutecinema.utils.timberError
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import org.koin.androidx.viewmodel.ext.android.activityViewModel

class ReviewsBottomSheetDialogFragment : BottomSheetDialogFragment() {

    private var _binding: FragmentCinemaReviewsBottomSheetBinding? = null
    private val binding get() = checkNotNull(_binding) { "Binding is null." }

    private val viewModel: CinemaDetailViewModel by activityViewModel()

    private val reviewsPagingAdapter: ReviewsPagingAdapter by lazy {
        ReviewsPagingAdapter { review ->
            onReviewClicked(review)
        }
    }

    private val footerStateAdapter: CinemaDashboardLoadStateAdapter by lazy {
        CinemaDashboardLoadStateAdapter {
            reviewsPagingAdapter.retry()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCinemaReviewsBottomSheetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initListeners()
        initObservers()
    }

    override fun onStart() {
        super.onStart()

        val dialog = dialog as? BottomSheetDialog ?: return
        val bottomSheet = dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet) ?: return
        bottomSheet.layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT

        val behavior = BottomSheetBehavior.from(bottomSheet)
        behavior.state = BottomSheetBehavior.STATE_EXPANDED
        behavior.skipCollapsed = true
    }

    private fun initListeners() = with(binding) {
        rvReviews.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = reviewsPagingAdapter.withLoadStateFooter(footer = footerStateAdapter)
        }

        btnRetry.setOnClickListener {
            reviewsPagingAdapter.retry()
        }
    }

    private fun initObservers() = with(viewModel) {
        reviews.launchAndCollectIn(viewLifecycleOwner) { pagingData ->
            reviewsPagingAdapter.submitData(pagingData)
        }

        reviewsPagingAdapter.loadStateFlow.launchAndCollectIn(viewLifecycleOwner) { loadStates ->
            val refreshState = loadStates.refresh

            val isInitialLoading = refreshState is LoadState.Loading && reviewsPagingAdapter.itemCount == 0
            val isInitialError = refreshState is LoadState.Error && reviewsPagingAdapter.itemCount == 0

            binding.pbReviews.visibleIf(isInitialLoading)
            binding.layoutError.visibleIf(isInitialError)
            binding.rvReviews.visibleIf(reviewsPagingAdapter.itemCount > 0)

            if (refreshState is LoadState.Error) {
                val errorMessage = refreshState.error.localizedMessage ?: getString(R.string.general_error_message)

                if (isInitialError) {
                    binding.tvErrorMessage.text = errorMessage
                } else {
                    showToast(errorMessage)
                }
            }
        }
    }

    private fun onReviewClicked(review: ReviewModel) {
        if (review.url.isNotBlank()) {
            val intent = Intent(Intent.ACTION_VIEW, review.url.toUri())
            try {
                startActivity(intent)
            } catch (e: ActivityNotFoundException) {
                timberError("load", e)
                showToast("No browser available to open the link.")
            }
        }
    }

    override fun onDestroyView() {
        binding.rvReviews.adapter = null
        _binding = null
        super.onDestroyView()
    }

    companion object {
        const val TAG = "ReviewsBottomSheetDialogFragment"

        fun newInstance(): ReviewsBottomSheetDialogFragment {
            return ReviewsBottomSheetDialogFragment()
        }
    }
}
