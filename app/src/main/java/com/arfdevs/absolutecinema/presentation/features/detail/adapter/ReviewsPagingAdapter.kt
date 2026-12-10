package com.arfdevs.absolutecinema.presentation.features.detail.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.arfdevs.absolutecinema.R
import com.arfdevs.absolutecinema.databinding.ItemCinemaReviewFullBinding
import com.arfdevs.absolutecinema.domain.model.ReviewModel
import com.arfdevs.absolutecinema.presentation.helper.visibleIf
import com.bumptech.glide.Glide

class ReviewsPagingAdapter(
    private val onReviewClick: (ReviewModel) -> Unit
) : PagingDataAdapter<ReviewModel, ReviewsPagingAdapter.ViewHolder>(REVIEWS_DIFF_CALLBACK) {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder = ViewHolder(
        ItemCinemaReviewFullBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        ),
        onReviewClick
    )

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val item = getItem(position)
        if (item != null) {
            holder.bind(item)
        }
    }

    class ViewHolder(
        private val binding: ItemCinemaReviewFullBinding,
        private val onReviewClick: (ReviewModel) -> Unit = {}
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(review: ReviewModel) = with(binding) {
            tvReviewAuthor.text = review.authorName
            tvReviewDate.text = review.createdAt
            tvReviewDate.visibleIf(review.createdAt.isNotBlank())
            tvReviewRating.text = review.rating.toString()
            tvReviewContent.text = review.content

            Glide.with(ivReviewAvatar.context)
                .load(review.avatarUrl)
                .centerCrop()
                .placeholder(R.drawable.ic_account)
                .error(R.drawable.ic_account)
                .fallback(R.drawable.ic_account)
                .into(ivReviewAvatar)

            root.setOnClickListener { onReviewClick(review) }
        }

    }

    companion object {
        private val REVIEWS_DIFF_CALLBACK = object : DiffUtil.ItemCallback<ReviewModel>() {
            override fun areItemsTheSame(
                oldItem: ReviewModel,
                newItem: ReviewModel
            ) = oldItem.id == newItem.id

            override fun areContentsTheSame(
                oldItem: ReviewModel,
                newItem: ReviewModel
            ) = oldItem == newItem

        }
    }

}
