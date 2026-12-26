package com.charan.setupBox.presentation.movies

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Border
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.Card
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import coil.compose.AsyncImage
import com.charan.setupBox.presentation.navigation.AppAccent
import com.charan.setupBox.presentation.navigation.AppBackground
import com.charan.setupBox.presentation.navigation.AppSubtleText
import com.charan.setupBox.presentation.navigation.AppSurface
import kotlinx.coroutines.flow.distinctUntilChanged

@Composable
fun MoviesScreen(
    onOpenMovie: (Long) -> Unit,
    viewModel: MoviesViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val columnState = rememberLazyListState()
    var focusedMovie by remember { mutableStateOf<MovieData?>(null) }
    var focusedRowIndex by remember { mutableIntStateOf(0) }
    val firstCardFocusRequester = remember { FocusRequester() }
    var hasRequestedInitialFocus by remember { mutableStateOf(false) }

    LaunchedEffect(state.trendingMovies, state.newOttMovies) {
        if (focusedMovie == null) {
            focusedMovie = state.trendingMovies.firstOrNull() ?: state.newOttMovies.firstOrNull()
        }
        if (!hasRequestedInitialFocus && state.trendingMovies.isNotEmpty()) {
            hasRequestedInitialFocus = true
            runCatching { firstCardFocusRequester.requestFocus() }
        }
    }

    LaunchedEffect(focusedRowIndex) {
        columnState.animateScrollToItem(index = focusedRowIndex)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        HeroBackdrop(
            movie = focusedMovie,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.68f)
                .align(Alignment.TopCenter)
        )

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.54f)
                    .padding(start = 40.dp, end = 48.dp, bottom = 14.dp),
                contentAlignment = Alignment.BottomStart
            ) {
                HeroBillboardInfo(
                    movie = focusedMovie,
                    onPlayClick = { movie -> onOpenMovie(movie.id) }
                )
            }

            LazyColumn(
                state = columnState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.46f),
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                item {
                    MovieRow(
                        title = "TRENDING NOW",
                        movies = state.trendingMovies,
                        isPaginating = state.isTrendingPaginating,
                        onLoadMore = { viewModel.onEvent(MoviesEvent.LoadMoreTrendingMovies) },
                        onMovieFocused = { focusedMovie = it },
                        onRowFocused = { focusedRowIndex = 0 },
                        onOpenMovie = onOpenMovie,
                        firstItemFocusRequester = firstCardFocusRequester
                    )
                }

                item {
                    MovieRow(
                        title = "NEW RELEASES",
                        movies = state.newOttMovies,
                        isPaginating = state.isLatestPaginating,
                        onLoadMore = { viewModel.onEvent(MoviesEvent.LoadMoreLatestMovies) },
                        onMovieFocused = { focusedMovie = it },
                        onRowFocused = { focusedRowIndex = 1 },
                        onOpenMovie = onOpenMovie
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroBackdrop(
    movie: MovieData?,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        Crossfade(
            targetState = movie?.imageUrl.orEmpty().ifBlank { movie?.posterUrl.orEmpty() },
            animationSpec = tween(durationMillis = 550),
            label = "heroBackdrop"
        ) { imageUrl ->
            if (imageUrl.isNotBlank()) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopEnd
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(AppSurface)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colorStops = arrayOf(
                            0.0f to AppBackground,
                            0.30f to AppBackground.copy(alpha = 0.90f),
                            0.58f to AppBackground.copy(alpha = 0.35f),
                            1.0f to Color.Transparent
                        )
                    )
                )
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color.Black.copy(alpha = 0.25f),
                            0.48f to Color.Transparent,
                            0.80f to AppBackground.copy(alpha = 0.86f),
                            1.0f to AppBackground
                        )
                    )
                )
        )
    }
}

@Composable
private fun HeroBillboardInfo(
    movie: MovieData?,
    onPlayClick: (MovieData) -> Unit
) {
    if (movie == null) {
        Text(
            text = "Loading movies...",
            color = AppSubtleText,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium
        )
        return
    }

    Column(
        modifier = Modifier.fillMaxWidth(0.54f),
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(
            text = movie.title,
            color = AppAccent,
            fontSize = 38.sp,
            fontWeight = FontWeight.Black,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 42.sp
        )

        Spacer(Modifier.height(12.dp))

        // Crisp pill metadata row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val rating = movie.rating.trim()
            if (rating.isNotBlank() && rating != "0.0") {
                MetaPill(text = "★ $rating", highlighted = true)
            }
            if (movie.year.isNotBlank()) {
                MetaPill(text = movie.year)
            }
            if (movie.genre.isNotBlank()) {
                MetaPill(text = movie.genre)
            }
            if (movie.language.isNotBlank()) {
                MetaPill(text = movie.language)
            }
        }

        if (movie.overview.isNotBlank()) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = movie.overview,
                color = Color(0xFFD4D4D4),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(Modifier.height(18.dp))

    }
}

@Composable
private fun MetaPill(
    text: String,
    highlighted: Boolean = false
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(
                if (highlighted) Color.White.copy(alpha = 0.22f)
                else Color.White.copy(alpha = 0.10f)
            )
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            color = if (highlighted) AppAccent else Color(0xFFDCDCDC),
            fontSize = 12.sp,
            fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun MovieRow(
    title: String,
    movies: List<MovieData>,
    isPaginating: Boolean,
    onLoadMore: () -> Unit,
    onMovieFocused: (MovieData) -> Unit,
    onRowFocused: () -> Unit,
    onOpenMovie: (Long) -> Unit,
    firstItemFocusRequester: FocusRequester? = null
) {
    val rowState = rememberLazyListState()

    LaunchedEffect(movies.size) {
        snapshotFlow { rowState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1 }
            .distinctUntilChanged()
            .collect { lastVisibleIndex ->
                if (movies.isNotEmpty() && lastVisibleIndex >= movies.lastIndex - 2) {
                    onLoadMore()
                }
            }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            color = AppSubtleText,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.8.sp,
            modifier = Modifier.padding(start = 40.dp, bottom = 10.dp)
        )

        LazyRow(
            state = rowState,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 40.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            itemsIndexed(
                items = movies,
                key = { index, movie -> "${movie.id}-${movie.title}-$index" }
            ) { index, movie ->
                MovieCard(
                    movie = movie,
                    onClick = { onOpenMovie(movie.id) },
                    onFocused = {
                        onMovieFocused(movie)
                        onRowFocused()
                    },
                    modifier = if (index == 0 && firstItemFocusRequester != null) {
                        Modifier.focusRequester(firstItemFocusRequester)
                    } else {
                        Modifier
                    }
                )
            }

            if (isPaginating) {
                item {
                    Box(
                        modifier = Modifier
                            .width(120.dp)
                            .height(126.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Loading...",
                            color = AppSubtleText,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun MovieCard(
    movie: MovieData,
    onClick: () -> Unit,
    onFocused: () -> Unit = {},
    width: Dp = 232.dp,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.08f else 1.0f,
        label = "cardScale"
    )

    Card(
        onClick = onClick,
        modifier = modifier
            .width(width)
            .aspectRatio(16f / 9f)
            .scale(scale)
            .onFocusChanged {
                isFocused = it.isFocused
                if (it.isFocused) onFocused()
            },
        colors = CardDefaults.colors(containerColor = AppSurface),
        shape = CardDefaults.shape(shape = RoundedCornerShape(10.dp)),
        border = CardDefaults.border(
            focusedBorder = Border(
                border = BorderStroke(2.5.dp, AppAccent),
                shape = RoundedCornerShape(10.dp)
            )
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            val imageUrl = movie.posterUrl.ifBlank { movie.imageUrl }
            if (imageUrl.isNotBlank()) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = movie.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            // Corner rating pill when focused
            val rating = movie.rating.trim()
            if (isFocused && rating.isNotBlank() && rating != "0.0") {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.Black.copy(alpha = 0.72f))
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "★ $rating",
                        color = AppAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Bottom gradient + title & year
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.88f)
                            )
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 9.dp)
            ) {
                Column {
                    Text(
                        text = movie.title,
                        color = AppAccent,
                        fontSize = 13.sp,
                        fontWeight = if (isFocused) FontWeight.Bold else FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (movie.year.isNotBlank()) {
                        Text(
                            text = movie.year,
                            color = AppSubtleText,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
