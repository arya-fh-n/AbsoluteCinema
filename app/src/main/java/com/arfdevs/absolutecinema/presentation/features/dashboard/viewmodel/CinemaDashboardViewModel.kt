package com.arfdevs.absolutecinema.presentation.features.dashboard.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.arfdevs.absolutecinema.domain.model.GenreModel
import com.arfdevs.absolutecinema.domain.model.MovieModel
import com.arfdevs.absolutecinema.domain.repository.MovieRepository
import com.arfdevs.absolutecinema.presentation.features.dashboard.helper.GenreFilterMode
import com.arfdevs.absolutecinema.presentation.features.dashboard.helper.UiEvent
import com.arfdevs.absolutecinema.presentation.features.dashboard.model.GenreChipUiModel
import com.arfdevs.absolutecinema.presentation.helper.handleResult
import com.arfdevs.absolutecinema.presentation.helper.state.UiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.collections.filter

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

    private val stagedGenres = MutableStateFlow(emptyList<GenreChipUiModel>())
    private val appliedGenres = MutableStateFlow(emptyList<GenreChipUiModel>())

    val genresChips: StateFlow<List<GenreChipUiModel>> = combine(
        genres,
        stagedGenres
    ) { state, staged ->
        val genreList = when (state) {
            is UiState.Success -> state.data.genres
            else -> emptyList()
        }

        genreList.map { genre ->
            staged.find { it.id == genre.id }
                ?: GenreChipUiModel(
                    id = genre.id,
                    name = genre.name
                )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = emptyList()
    )

    fun onGenreClicked(genreId: Int) {
        stagedGenres.update { current ->
            current.map { chip ->
                if (chip.id == genreId) {
                    val nextMode = chip.filterMode.next()

                    chip.copy(
                        filterMode = nextMode,
                        isSelected = nextMode != GenreFilterMode.NONE
                    )
                } else {
                    chip
                }
            }
        }
    }

    fun confirmGenres() {
        appliedGenres.value = stagedGenres.value
    }

    fun discardStagedGenres() {
        stagedGenres.value = appliedGenres.value
    }

    fun clearGenres() {
        stagedGenres.value = emptyList()
        appliedGenres.value = emptyList()
    }

    private fun GenreFilterMode.next(): GenreFilterMode {
        return when (this) {
            GenreFilterMode.NONE -> GenreFilterMode.OR
            GenreFilterMode.OR -> GenreFilterMode.AND
            GenreFilterMode.AND -> GenreFilterMode.NONE
        }
    }

    private fun getAppliedGenreQuery(
        genres: List<GenreChipUiModel>
    ): String? {
        val orGenres = genres.filter { it.filterMode == GenreFilterMode.OR }
            .map { it.id }

        val andGenres = genres
            .filter { it.filterMode == GenreFilterMode.AND }
            .map { it.id }

        return buildList {
            if (orGenres.isNotEmpty()) {
                add(orGenres.joinToString("|"))
            }

            if (andGenres.isNotEmpty()) {
                add(andGenres.joinToString(","))
            }
        }.joinToString(",").takeIf { it.isNotEmpty() }
    }

    val movieByGenres: Flow<PagingData<MovieModel>> =
        appliedGenres.map {
            getAppliedGenreQuery(it)
        }.distinctUntilChanged().flatMapLatest {
            repository.getMoviesByGenre(it)
        }.cachedIn(viewModelScope)

}
