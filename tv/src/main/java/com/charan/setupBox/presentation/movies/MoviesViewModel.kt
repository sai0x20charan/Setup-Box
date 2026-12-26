package com.charan.setupBox.presentation.movies
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.charan.setupBox.presentation.mapper.toMovieDataList
import com.charan.shared.data.remote.model.MovieResponse
import com.charan.shared.data.repository.DataStoreRepository
import com.charan.shared.data.repository.TmdbRepository
import com.charan.shared.utils.ProcessState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
@HiltViewModel
class MoviesViewModel @Inject constructor(
    private val tmdbRepository: TmdbRepository,
    private val dataStoreRepository: DataStoreRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MoviesState())
    val state = _state.asStateFlow()

    private val _effect = MutableSharedFlow<MoviesEffect?>()
    val effect = _effect.asSharedFlow()

    init {
        getTrendingMovies(page = 1)
        getLatestMovies(page = 1)
    }

     fun onEvent(event: MoviesEvent) {
        when (event) {
            MoviesEvent.LoadMoreLatestMovies -> loadMoreLatestMovies()
            MoviesEvent.LoadMoreTrendingMovies -> loadMoreTrendingMovies()
        }
    }

    private fun getTrendingMovies(page: Int) = viewModelScope.launch {
        val response = tmdbRepository.getTrendingOttMovies(
            providers = dataStoreRepository.getSelectedProviders(),
            selectedLanguages = dataStoreRepository.getSelectedLanguages(),
            page = page
        )
        when(response){
            is ProcessState.Error -> {
                _state.update {
                    it.copy(
                        isLoading = false,
                        isTrendingPaginating = false,
                        errorMessage = response.exception
                    )
                }
            }
            is ProcessState.Loading -> {
                _state.update {
                    it.copy(
                        isLoading = page == 1,
                        isTrendingPaginating = page > 1
                    )
                }
            }
            ProcessState.NotDetermined -> Unit
            is ProcessState.Success -> updateTrendingMovies(response.data, page)
        }

    }

    private fun getLatestMovies(page: Int) = viewModelScope.launch {
        val response = tmdbRepository.getLatestOttMovies(
            providers = dataStoreRepository.getSelectedProviders(),
            selectedLanguages = dataStoreRepository.getSelectedLanguages(),
            page = page
        )
        when (response) {
            is ProcessState.Error -> {
                _state.update {
                    it.copy(
                        isLoading = false,
                        isLatestPaginating = false,
                        errorMessage = response.exception
                    )
                }
            }
            is ProcessState.Loading -> {
                _state.update {
                    it.copy(
                        isLoading = page == 1,
                        isLatestPaginating = page > 1
                    )
                }
            }
            ProcessState.NotDetermined -> Unit
            is ProcessState.Success -> updateLatestMovies(response.data, page)
        }
    }

    private fun loadMoreLatestMovies() {
        val currentState = state.value
        val hasMore = currentState.latestPage < currentState.latestTotalPages
        if (currentState.isLatestPaginating || !hasMore) return
        _state.update { it.copy(isLatestPaginating = true) }
        getLatestMovies(page = currentState.latestPage + 1)
    }

    private fun loadMoreTrendingMovies() {
        val currentState = state.value
        val hasMore = currentState.trendingPage < currentState.trendingTotalPages
        if (currentState.isTrendingPaginating || !hasMore) return
        _state.update { it.copy(isTrendingPaginating = true) }
        getTrendingMovies(page = currentState.trendingPage + 1)
    }

    private fun updateLatestMovies(response: MovieResponse, page: Int){
        val movies = response.results.toMovieDataList()
        _state.update {
            it.copy(
                newOttMovies = if (page == 1) movies else it.newOttMovies + movies,
                latestPage = response.page.toInt(),
                latestTotalPages = response.totalPages.toInt(),
                isLoading = false,
                isLatestPaginating = false,
                errorMessage = null
            )
        }
    }

    private fun updateTrendingMovies(response: MovieResponse, page: Int){
        val movies = response.results.toMovieDataList()
        _state.update {
            it.copy(
                trendingMovies = if (page == 1) movies else it.trendingMovies + movies,
                trendingPage = response.page.toInt(),
                trendingTotalPages = response.totalPages.toInt(),
                isLoading = false,
                isTrendingPaginating = false,
                errorMessage = null
            )
        }
    }

    private fun sendEffect(effect: MoviesEffect) = viewModelScope.launch{
        _effect.emit(effect)
    }
}
