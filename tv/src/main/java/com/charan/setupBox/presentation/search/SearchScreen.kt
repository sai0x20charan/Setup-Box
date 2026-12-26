package com.charan.setupBox.presentation.search

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Border
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.Surface
import androidx.tv.material3.SurfaceDefaults
import androidx.tv.material3.Text
import com.charan.setupBox.presentation.movies.MovieCard
import com.charan.setupBox.presentation.movies.MoviePlayerScreen
import com.charan.setupBox.presentation.navigation.AppAccent
import com.charan.setupBox.presentation.navigation.AppBackground
import com.charan.setupBox.presentation.navigation.AppSurface

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun SearchScreen(
    onOpenMovie: (Long) -> Unit,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var isSearchBarFocused by remember { mutableStateOf(false) }
    var isEditingQuery by remember { mutableStateOf(false) }
    val textFieldFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(isEditingQuery) {
        if (isEditingQuery) {
            runCatching { textFieldFocusRequester.requestFocus() }
            keyboardController?.show()
        } else {
            keyboardController?.hide()
        }
    }

    val quickSuggestions = remember {
        listOf("Avengers", "Spider-Man", "Pushpa", "RRR", "Kalki", "Batman", "Inception", "Interstellar")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .padding(start = 36.dp, end = 36.dp, top = 76.dp, bottom = 28.dp)
    ) {
        Text(
            text = "Search",
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                onClick = { isEditingQuery = true },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .onFocusChanged {
                        isSearchBarFocused = it.isFocused || it.hasFocus
                        if (!it.hasFocus) isEditingQuery = false
                    },
                shape = androidx.tv.material3.ClickableSurfaceDefaults.shape(shape = RoundedCornerShape(8.dp)),
                scale = androidx.tv.material3.ClickableSurfaceDefaults.scale(
                    focusedScale = 1f,
                    pressedScale = 1f
                ),
                colors = androidx.tv.material3.ClickableSurfaceDefaults.colors(
                    containerColor = AppSurface,
                    focusedContainerColor = AppSurface
                ),
                border = androidx.tv.material3.ClickableSurfaceDefaults.border(
                    border = Border(
                        border = BorderStroke(1.dp, Color(0xFF2E2E2E)),
                        shape = RoundedCornerShape(8.dp)
                    ),
                    focusedBorder = Border(
                        border = BorderStroke(2.dp, Color.White),
                        shape = RoundedCornerShape(8.dp)
                    )
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = if (isSearchBarFocused) Color.White else Color(0xFF999999),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (isEditingQuery) {
                            BasicTextField(
                                value = state.query,
                                onValueChange = { viewModel.onQueryChange(it) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(
                                    onSearch = {
                                        isEditingQuery = false
                                        keyboardController?.hide()
                                    },
                                    onNext = {
                                        isEditingQuery = false
                                        keyboardController?.hide()
                                    },
                                    onDone = {
                                        isEditingQuery = false
                                        keyboardController?.hide()
                                    }
                                ),
                                textStyle = TextStyle(
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                cursorBrush = SolidColor(AppAccent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(textFieldFocusRequester)
                            )
                        } else {
                            Text(
                                text = state.query.ifEmpty { "Press OK to search movies..." },
                                color = if (state.query.isEmpty()) Color(0xFF808080) else Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            if (state.query.isNotEmpty()) {
                Button(
                    onClick = { viewModel.clearQuery() },
                    colors = ButtonDefaults.colors(
                        containerColor = AppSurface,
                        contentColor = AppAccent,
                        focusedContainerColor = AppAccent,
                        focusedContentColor = Color.Black
                    ),
                    shape = ButtonDefaults.shape(shape = RoundedCornerShape(8.dp)),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Clear", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(quickSuggestions) { suggestion ->
                Button(
                    onClick = { viewModel.onQueryChange(suggestion) },
                    colors = ButtonDefaults.colors(
                        containerColor = Color(0xFF1E1E1E),
                        contentColor = Color(0xFFD9D9D9),
                        focusedContainerColor = Color.White,
                        focusedContentColor = Color.Black
                    ),
                    shape = ButtonDefaults.shape(shape = RoundedCornerShape(20.dp)),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = suggestion,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(Modifier.height(22.dp))

        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Searching...",
                        color = Color(0xFFB3B3B3),
                        fontSize = 18.sp
                    )
                }
            }

            state.errorMessage != null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = state.errorMessage ?: "Search failed",
                        color = Color(0xFFD2D2D2),
                        fontSize = 16.sp
                    )
                }
            }

            state.hasSearched && state.results.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No results found for \"${state.query}\"",
                        color = Color(0xFF999999),
                        fontSize = 18.sp
                    )
                }
            }

            !state.hasSearched -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Type a movie name or pick a suggestion above",
                        color = Color(0xFF808080),
                        fontSize = 16.sp
                    )
                }
            }

            else -> {
                Text(
                    text = "Results for \"${state.query}\" (${state.results.size})",
                    color = Color(0xFFE5E5E5),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(22.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(
                        items = state.results,
                        key = { index, movie -> "${movie.id}-${movie.title}-$index" }
                    ) { _, movie ->
                        MovieCard(
                            movie = movie,
                            onClick = { onOpenMovie(movie.id) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
