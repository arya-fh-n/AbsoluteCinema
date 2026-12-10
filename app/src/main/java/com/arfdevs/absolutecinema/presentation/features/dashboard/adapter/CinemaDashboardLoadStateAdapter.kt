package com.arfdevs.absolutecinema.presentation.features.dashboard.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.paging.LoadState
import androidx.paging.LoadStateAdapter
import androidx.recyclerview.widget.RecyclerView
import com.arfdevs.absolutecinema.R
import com.arfdevs.absolutecinema.databinding.ItemLoadStateBinding
import com.arfdevs.absolutecinema.presentation.helper.visibleIf

class CinemaDashboardLoadStateAdapter(
    private val onRetry: () -> Unit
) : LoadStateAdapter<CinemaDashboardLoadStateAdapter.LoadStateViewHolder>() {

    override fun onBindViewHolder(
        holder: LoadStateViewHolder,
        loadState: LoadState
    ) {
        holder.bind(loadState)
    }


    override fun onCreateViewHolder(
        parent: ViewGroup,
        loadState: LoadState
    ): LoadStateViewHolder {
        val binding = ItemLoadStateBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return LoadStateViewHolder(binding, onRetry)
    }

    inner class LoadStateViewHolder(
        private val binding: ItemLoadStateBinding,
        private val onRetry: () -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(loadState: LoadState) = with(binding) {
            val isError = loadState is LoadState.Error
            progressBar.visibleIf(loadState is LoadState.Loading)
            btnRetry.visibleIf(isError)

            tvError.visibleIf(isError)

            if (isError) {
                tvError.text = loadState.error.localizedMessage
                    ?: itemView.context.getString(R.string.general_error_message)
            }

            btnRetry.setOnClickListener {
                onRetry()
            }
        }

    }
}