package com.arfdevs.absolutecinema.presentation.features.dashboard.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.arfdevs.absolutecinema.domain.model.GenreItemModel
import com.arfdevs.absolutecinema.domain.model.GenreModel
import com.arfdevs.absolutecinema.domain.model.MovieModel
import com.arfdevs.absolutecinema.domain.repository.MovieRepository
import com.arfdevs.absolutecinema.presentation.features.dashboard.helper.UiEvent
import com.arfdevs.absolutecinema.presentation.features.dashboard.model.GenreChipUiModel
import com.arfdevs.absolutecinema.presentation.helper.handleResult
import com.arfdevs.absolutecinema.presentation.helper.state.UiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class CinemaDashboardViewModel(
    private val repository: MovieRepository,
) : ViewModel() {

    private val _uiEvent = Channel<UiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    fun onEvent(event: UiEvent) = viewModelScope.launch {
        _uiEvent.send(event)
    }

    /**
     * Popular movies, emitting Flow from repository
     */
    val popularMovies: Flow<PagingData<MovieModel>> =
        repository.getPopularMovies().cachedIn(viewModelScope)

    private val _genres = MutableStateFlow<UiState<GenreModel>>(UiState.Idle)
    val genres = _genres.asStateFlow()

    fun fetchGenres() = viewModelScope.launch {
        _genres.value = UiState.Loading
        val result = repository.getGenres().handleResult()
        _genres.value = result
    }
    private val selectedGenre = MutableStateFlow<GenreItemModel?>(null)

    fun selectGenre(genre: GenreItemModel) {
        selectedGenre.value = genre
    }

    val movieByGenres: Flow<PagingData<MovieModel>> =
        selectedGenre.filterNotNull().distinctUntilChanged().flatMapLatest {
            repository.getMoviesByGenre(it.id)
        }.cachedIn(viewModelScope)

}
