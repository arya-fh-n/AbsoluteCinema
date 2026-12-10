package com.arfdevs.absolutecinema.presentation.features.detail

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import androidx.recyclerview.widget.PagerSnapHelper
import com.arfdevs.absolutecinema.R
import com.arfdevs.absolutecinema.base.BaseActivity
import com.arfdevs.absolutecinema.databinding.ActivityCinemaDetailBinding
import com.arfdevs.absolutecinema.domain.model.MovieDetailModel
import com.arfdevs.absolutecinema.presentation.features.detail.adapter.ReviewsAdapter
import com.arfdevs.absolutecinema.presentation.features.detail.fragment.ReviewsBottomSheetDialogFragment
import com.arfdevs.absolutecinema.presentation.features.detail.viewmodel.CinemaDetailViewModel
import com.arfdevs.absolutecinema.presentation.helper.Args
import com.arfdevs.absolutecinema.presentation.helper.HorizontalSpacingDecoration
import com.arfdevs.absolutecinema.presentation.helper.isError
import com.arfdevs.absolutecinema.presentation.helper.launchAndCollectIn
import com.arfdevs.absolutecinema.presentation.helper.showToast
import com.arfdevs.absolutecinema.presentation.helper.state.UiState
import com.arfdevs.absolutecinema.presentation.helper.visibleIf
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.google.android.material.chip.Chip
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf
import androidx.core.net.toUri
import com.arfdevs.absolutecinema.utils.timberError

class CinemaDetailActivity : BaseActivity<ActivityCinemaDetailBinding>(
    ActivityCinemaDetailBinding::inflate
) {

    private val movieId by lazy {
        intent.getIntExtra(Args.MOVIE_DETAIL_ID, -1)
    }

    private val viewModel: CinemaDetailViewModel by viewModel {
        check(movieId != -1 && movieId > 0) {
            "Invalid movieId: $movieId"
        }
        parametersOf(movieId)
    }

    private val reviewsAdapter: ReviewsAdapter by lazy {
        ReviewsAdapter {}
    }

    override fun initView(savedInstanceState: Bundle?) {
        applyInsets(true)
        initListeners()
        initObservers()
    }

    private fun initListeners() {
        binding.tbDetail.setNavigationOnClickListener { finish() }
        binding.rvReviews.apply {
            adapter = reviewsAdapter
            addItemDecoration(HorizontalSpacingDecoration(resources.getDimensionPixelSize(R.dimen._8dp)))
            PagerSnapHelper().attachToRecyclerView(this)
        }

        binding.btnRetry.setOnClickListener { viewModel.getDetails() }
        binding.btnSeeMoreReviews.setOnClickListener {
            ReviewsBottomSheetDialogFragment.newInstance().show(
                supportFragmentManager,
                ReviewsBottomSheetDialogFragment.TAG
            )
        }
    }

    private fun initObservers() = with(viewModel) {
        details.launchAndCollectIn(this@CinemaDetailActivity) { state ->
            val isLoading = state is UiState.Loading
            binding.pbDetail.visibleIf(isLoading)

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

            binding.nsvDetailContainer.visibleIf(state is UiState.Success)
            if (state is UiState.Success) {
                bindDetails(state.data)
            }
        }
    }

    private fun bindDetails(movie: MovieDetailModel) = with(binding) {
        Glide.with(ivBackdrop)
            .load(movie.backdropUrl)
            .transition(DrawableTransitionOptions.withCrossFade())
            .into(ivBackdrop)

        Glide.with(ivPoster)
            .load(movie.posterUrl)
            .transition(DrawableTransitionOptions.withCrossFade())
            .into(ivPoster)

        tvTitle.text = movie.title
        tvTagline.text = movie.tagline
        tvTagline.visibleIf(movie.tagline.isNotBlank())
        tvMeta.text = movie.metaText
        tvOverview.text = movie.overview

        bindGenres(movie.genres)

        val hasReviews = movie.reviews.isNotEmpty()
        tvReviewsLabel.visibleIf(hasReviews)
        rvReviews.visibleIf(hasReviews)
        btnSeeMoreReviews.visibleIf(hasReviews && movie.showSeeMore)
        reviewsAdapter.submitList(movie.reviews)

        btnWatchTrailer.visibleIf(movie.trailerKey.isNotBlank())
        btnWatchTrailer.setOnClickListener {
            openTrailer(movie.trailerKey)
        }
    }

    private fun bindGenres(genres: List<String>) = with(binding.chipGroupGenres) {
        removeAllViews()
        genres.forEach { name ->
            addView(Chip(context).apply {
                text = name
                isClickable = false
                isCheckable = false
            })
        }
    }

    private fun openTrailer(youtubeKey: String) {
        val appIntent = Intent(Intent.ACTION_VIEW, "vnd.youtube:$youtubeKey".toUri())
        val webIntent = Intent(
            Intent.ACTION_VIEW,
            "https://www.youtube.com/watch?v=$youtubeKey".toUri()
        )

        try {
            startActivity(appIntent)
        } catch (e: ActivityNotFoundException) {
            timberError("openTrailer", e)
            try {
                startActivity(webIntent)
            } catch (e: ActivityNotFoundException) {
                timberError("openTrailer", e)
                showToast("No app available to play the trailer.")
            }
        }
    }

}