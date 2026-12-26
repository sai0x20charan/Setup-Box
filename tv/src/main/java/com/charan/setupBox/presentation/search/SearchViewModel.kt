package com.charan.setupBox.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.charan.setupBox.presentation.mapper.toMovieDataList
import com.charan.setupBox.presentation.movies.MovieData
import com.charan.shared.data.repository.TmdbRepository
import com.charan.shared.utils.ProcessState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SearchState(
    val query: String = "",
    val results: List<MovieData> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val hasSearched: Boolean = false
)

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val tmdbRepository: TmdbRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SearchState())
    val state = _state.asStateFlow()

    private var searchJob: Job? = null

    fun onQueryChange(newQuery: String) {
        _state.update { it.copy(query = newQuery, errorMessage = null) }
        searchJob?.cancel()

        val trimmed = newQuery.trim()
        if (trimmed.isEmpty()) {
            _state.update {
                it.copy(
                    results = emptyList(),
                    isLoading = false,
                    hasSearched = false
                )
            }
            return
        }

        searchJob = viewModelScope.launch {
            delay(350)
            executeSearch(trimmed)
        }
    }

    fun clearQuery() {
        searchJob?.cancel()
        _state.update { SearchState() }
    }

    private suspend fun executeSearch(query: String) {
        _state.update { it.copy(isLoading = true, errorMessage = null) }
        when (val response = tmdbRepository.searchMovies(query = query, page = 1)) {
            is ProcessState.Success -> {
                _state.update {
                    it.copy(
                        results = response.data.results.toMovieDataList(),
                        isLoading = false,
                        hasSearched = true,
                        errorMessage = null
                    )
                }
            }
            is ProcessState.Error -> {
                _state.update {
                    it.copy(
                        isLoading = false,
                        hasSearched = true,
                        errorMessage = response.exception
                    )
                }
            }
            else -> {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }
}
