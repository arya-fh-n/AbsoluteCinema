package com.arfdevs.absolutecinema.presentation.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.arfdevs.absolutecinema.databinding.ItemMovieBinding
import com.arfdevs.absolutecinema.domain.model.MovieModel

class MovieAdapter(
    private val onItemClick: (MovieModel) -> Unit = {}
) : ListAdapter<MovieModel, MovieAdapter.MovieViewHolder>(MovieDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val binding = ItemMovieBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MovieViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class MovieViewHolder(
        private val binding: ItemMovieBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(movie: MovieModel) {
            binding.tvTitle.text = movie.title
            binding.tvReleaseDate.text = movie.releaseDate
            binding.tvRating.text = "★ %.1f / 10 (%d)".format(movie.voteAverage, movie.voteCount)
            binding.tvOverview.text = movie.overview

            val imageUrl = if (!movie.posterPath.isNullOrEmpty()) {
                "https://image.tmdb.org/t/p/w500${movie.posterPath}"
            } else {
                null
            }

            Glide.with(binding.ivPoster.context)
                .load(imageUrl)
                .centerCrop()
                .into(binding.ivPoster)

            binding.root.setOnClickListener { onItemClick(movie) }
        }
    }

    private class MovieDiffCallback : DiffUtil.ItemCallback<MovieModel>() {
        override fun areItemsTheSame(oldItem: MovieModel, newItem: MovieModel): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: MovieModel, newItem: MovieModel): Boolean =
            oldItem == newItem
    }
}
