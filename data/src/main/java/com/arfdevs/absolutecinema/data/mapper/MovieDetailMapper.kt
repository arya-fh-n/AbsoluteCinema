package com.arfdevs.absolutecinema.data.mapper

import com.arfdevs.absolutecinema.data.helper.Cinema
import com.arfdevs.absolutecinema.data.remote.response.MovieDetailResponse
import com.arfdevs.absolutecinema.data.remote.response.ReviewResponse
import com.arfdevs.absolutecinema.data.utils.orZero
import com.arfdevs.absolutecinema.data.utils.toAvatarUrl
import com.arfdevs.absolutecinema.data.utils.toDisplayDate
import com.arfdevs.absolutecinema.data.utils.toImageUrl
import com.arfdevs.absolutecinema.data.utils.toReviewDate
import com.arfdevs.absolutecinema.data.utils.toRuntimeText
import com.arfdevs.absolutecinema.domain.model.MovieDetailModel
import com.arfdevs.absolutecinema.domain.model.ReviewModel
import java.util.Locale

fun MovieDetailResponse?.toDomain(): MovieDetailModel {
    return this?.run {
        MovieDetailModel(
            id = id ?: -1,
            backdropUrl = backdropPath.toImageUrl(Cinema.BACKDROP_SIZE).orEmpty(),
            posterUrl = posterPath.toImageUrl(Cinema.POSTER_SIZE).orEmpty(),
            title = title.orEmpty(),
            tagline = tagline.orEmpty(),
            metaText = buildMetaText(),
            genres = genres.orEmpty().mapNotNull { it?.name?.takeIf(String::isNotBlank) },
            overview = overview.orEmpty(),
            reviews = reviews?.results.orEmpty().mapNotNull { it.toDomain() },
            showSeeMore = reviews?.totalPages.orZero() > 1,
            trailerKey = videos?.results.pickTrailerKey().orEmpty()
        )
    } ?: MovieDetailModel()
}

private fun MovieDetailResponse.buildMetaText(): String = listOfNotNull(
    releaseDate.toDisplayDate().orEmpty(),
    runtime.toRuntimeText(),
    voteAverage.takeIf { (voteCount ?: 0) > 0 }
        ?.let { "★ ${String.format(Locale.US, "%.1f", it)} / 10" },
    status?.takeIf { it.isNotBlank() },
).joinToString("  •  ")

private fun MovieDetailResponse.ReviewResponse?.toDomain(): ReviewModel? {
    // Skip entries without an id or body
    return this?.run {
        val reviewId = id ?: return null
        val body = content?.trim()?.takeIf { it.isNotEmpty() } ?: return null

        val authorName = authorDetails?.name?.takeIf { it.isNotBlank() }
            ?: authorDetails?.username?.takeIf { it.isNotBlank() }
            ?: author?.takeIf { it.isNotBlank() }
            ?: "Anonymous"

        ReviewModel(
            id = reviewId,
            authorName = authorName,
            avatarUrl = authorDetails?.avatarPath.toAvatarUrl().orEmpty(),
            rating = authorDetails?.rating.orZero(),
            content = body,
            createdAt = createdAt?.toReviewDate().orEmpty(),
            url = url.orEmpty(),
        )
    }
}

private fun List<MovieDetailResponse.VideoResponse?>?.pickTrailerKey(): String? {
    val youtube = this.orEmpty()
        .filterNotNull()
        .filter { it.site.equals("YouTube", ignoreCase = true) && !it.key.isNullOrBlank() }

    fun List<MovieDetailResponse.VideoResponse>.best(): MovieDetailResponse.VideoResponse? =
        sortedWith(
            compareByDescending<MovieDetailResponse.VideoResponse> { it.official == true }
                .thenByDescending { it.publishedAt.orEmpty() }
        ).firstOrNull()

    return (youtube.filter { it.type.equals("Trailer", ignoreCase = true) }.best()
        ?: youtube.filter { it.type.equals("Teaser", ignoreCase = true) }.best())
        ?.key
}

fun ReviewResponse?.toDomain(): ReviewModel? {
    return this?.run {
        val reviewId = id ?: return null
        val body = content?.trim()?.takeIf { it.isNotEmpty() } ?: return null

        val authorName = authorDetails?.name?.takeIf { it.isNotBlank() }
            ?: authorDetails?.username?.takeIf { it.isNotBlank() }
            ?: author?.takeIf { it.isNotBlank() }
            ?: "Anonymous"

        ReviewModel(
            id = reviewId,
            authorName = authorName,
            avatarUrl = authorDetails?.avatarPath.toAvatarUrl().orEmpty(),
            rating = authorDetails?.rating.orZero(),
            content = body,
            createdAt = createdAt?.toReviewDate().orEmpty(),
            url = url.orEmpty(),
        )
    }
}
