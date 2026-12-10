package com.arfdevs.absolutecinema.presentation.features.dashboard.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.arfdevs.absolutecinema.R
import com.arfdevs.absolutecinema.databinding.ItemCinemaDashboardBinding
import com.arfdevs.absolutecinema.domain.model.MovieModel
import com.arfdevs.absolutecinema.presentation.helper.Cinema
import com.bumptech.glide.Glide

class CinemaDashboardAdapter(
    private val onItemClick: (MovieModel) -> Unit = {},
) : PagingDataAdapter<MovieModel, CinemaDashboardAdapter.MovieViewHolder>(MOVIE_DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val binding = ItemCinemaDashboardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false,
        )
        return MovieViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        getItem(position)?.let {
            holder.bind(it)
        }
    }

    inner class MovieViewHolder(
        private val binding: ItemCinemaDashboardBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(movie: MovieModel) {
            binding.tvTitle.text = movie.title
            binding.tvRating.text =
                itemView.context.getString(R.string.cinema_rating_format).format(movie.voteAverage)

            val imageUrl = if (movie.posterPath.isNotBlank()) {
                Cinema.BACKDROP_PATH + movie.posterPath
            } else {
                null
            }

            Glide.with(binding.ivPoster.context)
                .load(imageUrl)
                .centerCrop()
                .placeholder(R.drawable.ic_account)
                .error(R.drawable.ic_account)
                .into(binding.ivPoster)

            binding.root.setOnClickListener { onItemClick(movie) }
        }
    }

    companion object {
        private val MOVIE_DIFF_CALLBACK = object : DiffUtil.ItemCallback<MovieModel>() {
            override fun areItemsTheSame(oldItem: MovieModel, newItem: MovieModel): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: MovieModel, newItem: MovieModel): Boolean =
                oldItem == newItem
        }
    }
}