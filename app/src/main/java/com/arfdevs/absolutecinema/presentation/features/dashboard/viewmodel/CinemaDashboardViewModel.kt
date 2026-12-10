package com.arfdevs.absolutecinema.presentation.features.dashboard.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arfdevs.absolutecinema.data.dispatcher.CoroutinesDispatcherProvider
import com.arfdevs.absolutecinema.domain.model.MovieModel
import com.arfdevs.absolutecinema.domain.repository.MovieRepository
import com.arfdevs.absolutecinema.presentation.helper.handleResult
import com.arfdevs.absolutecinema.presentation.helper.state.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CinemaDashboardViewModel(
    private val repository: MovieRepository,
    private val dispatcher: CoroutinesDispatcherProvider
) : ViewModel() {

    private val _moviesState = MutableStateFlow<UiState<List<MovieModel>>>(UiState.Idle)
    val moviesState: StateFlow<UiState<List<MovieModel>>> = _moviesState.asStateFlow()

    fun fetchPopularMovies() {
        viewModelScope.launch(dispatcher.io) {
            _moviesState.emit(UiState.Loading)
            val result = repository.getPopularMovies()
            val state = result.handleResult()
            _moviesState.emit(state)
        }
    }
}
