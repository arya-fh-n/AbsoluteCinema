package com.arfdevs.absolutecinema.presentation.features.dashboard.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.arfdevs.absolutecinema.databinding.ItemGenreBinding
import com.arfdevs.absolutecinema.domain.model.GenreItemModel

class CinemaGenreAdapter(
    private val onGenreClick: (GenreItemModel) -> Unit
) : ListAdapter<GenreItemModel, CinemaGenreAdapter.GenreViewHolder>(GENRE_DIFF_CALLBACK) {

    init {
        setHasStableIds(true)
    }

    override fun getItemId(position: Int): Long {
        return getItem(position).id.toLong()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GenreViewHolder {
        val binding = ItemGenreBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return GenreViewHolder(binding, onGenreClick)
    }

    override fun onBindViewHolder(holder: GenreViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class GenreViewHolder(
        private val binding: ItemGenreBinding,
        private val onGenreClick: (GenreItemModel) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: GenreItemModel) {
            binding.tvGenreName.text = item.name
            binding.root.setOnClickListener {
                onGenreClick(item)
            }
        }
    }

    companion object {

        private val GENRE_DIFF_CALLBACK = object : DiffUtil.ItemCallback<GenreItemModel>() {
            override fun areItemsTheSame(
                oldItem: GenreItemModel,
                newItem: GenreItemModel
            ) = oldItem.id == newItem.id

            override fun areContentsTheSame(
                oldItem: GenreItemModel,
                newItem: GenreItemModel
            ) = oldItem == newItem
        }
    }
}
