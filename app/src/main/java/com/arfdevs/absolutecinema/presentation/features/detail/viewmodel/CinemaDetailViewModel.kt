package com.arfdevs.absolutecinema.presentation.features.detail.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.arfdevs.absolutecinema.domain.model.MovieDetailModel
import com.arfdevs.absolutecinema.domain.model.ReviewModel
import com.arfdevs.absolutecinema.domain.repository.MovieDetailRepository
import com.arfdevs.absolutecinema.presentation.helper.handleResult
import com.arfdevs.absolutecinema.presentation.helper.state.UiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CinemaDetailViewModel(
    private val movieId: Int,
    private val repository: MovieDetailRepository
): ViewModel() {

    private val _details = MutableStateFlow<UiState<MovieDetailModel>>(UiState.Idle)
    val details = _details.asStateFlow()

    val reviews: Flow<PagingData<ReviewModel>> =
        repository.getReviews(movieId).cachedIn(viewModelScope)

    fun getDetails() {
        viewModelScope.launch {
            _details.value = UiState.Loading
            val result = repository.getDetails(movieId)
            _details.value = result.handleResult()
        }
    }

    init {
        getDetails()
    }

}