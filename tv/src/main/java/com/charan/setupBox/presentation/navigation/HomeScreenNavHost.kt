package com.charan.setupBox.presentation.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.tv.material3.Border
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Icon
import androidx.tv.material3.Surface
import androidx.tv.material3.SurfaceDefaults
import androidx.tv.material3.Tab
import androidx.tv.material3.TabDefaults
import androidx.tv.material3.TabRow
import androidx.tv.material3.TabRowDefaults
import androidx.tv.material3.Text
import com.charan.setupBox.presentation.movies.MoviePlayerScreen
import com.charan.setupBox.presentation.movies.MoviesScreen
import com.charan.setupBox.presentation.search.SearchScreen

val AppAccent = Color.White
val AppBackground = Color(0xFF080808)
val AppSurface = Color(0xFF141414)
val AppSubtleText = Color(0xFFA8A8A8)

data class TabItem(
    val title: String,
    val icon: ImageVector,
    val route: Any
)

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun HomeScreen(
    navHostController: NavHostController = rememberNavController()
) {
    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }
    var activeMovieId by rememberSaveable { mutableStateOf<Long?>(null) }

    if (activeMovieId != null) {
        MoviePlayerScreen(
            movieId = activeMovieId!!,
            onExit = { activeMovieId = null }
        )
        return
    }

    val tabItems = remember {
        listOf(
            TabItem("Home", Icons.Default.Home, MoviesScreenRoute),
            TabItem("Search", Icons.Default.Search, SearchScreenRoute)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        HomeNavHost(
            navHostController = navHostController,
            onOpenMovie = { movieId -> activeMovieId = movieId }
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.88f),
                            Color.Black.copy(alpha = 0.42f),
                            Color.Transparent
                        )
                    )
                )
                .padding(horizontal = 40.dp, vertical = 18.dp)
        ) {
            Surface(
                modifier = Modifier.align(Alignment.Center),
                shape = RoundedCornerShape(999.dp),
                colors = SurfaceDefaults.colors(containerColor = Color(0xCC161616)),
                border = Border(
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                    shape = RoundedCornerShape(999.dp)
                )
            ) {
                TabRow(
                    selectedTabIndex = selectedTabIndex,
                    modifier = Modifier.padding(4.dp),
                    separator = { Spacer(modifier = Modifier.width(6.dp)) },
                    indicator = { tabPositions, doesTabRowHaveFocus ->
                        TabRowDefaults.PillIndicator(
                            currentTabPosition = tabPositions[selectedTabIndex],
                            doesTabRowHaveFocus = doesTabRowHaveFocus,
                            activeColor = AppAccent,
                            inactiveColor = Color.White.copy(alpha = 0.14f)
                        )
                    }
                ) {
                    tabItems.forEachIndexed { index, item ->
                        Tab(
                            selected = selectedTabIndex == index,
                            onFocus = {
                                if (selectedTabIndex != index) {
                                    selectedTabIndex = index
                                    navHostController.navigate(item.route) {
                                        popUpTo(navHostController.graph.startDestinationId) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            onClick = {
                                selectedTabIndex = index
                                navHostController.navigate(item.route) {
                                    popUpTo(navHostController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            colors = TabDefaults.pillIndicatorTabColors(
                                contentColor = AppSubtleText,
                                selectedContentColor = AppAccent,
                                focusedContentColor = Color.Black,
                                focusedSelectedContentColor = Color.Black
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.title,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = item.title,
                                    fontSize = 14.sp,
                                    fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HomeNavHost(
    navHostController: NavHostController,
    onOpenMovie: (Long) -> Unit
) {
    NavHost(
        navController = navHostController,
        startDestination = MoviesScreenRoute,
        modifier = Modifier
    ) {
        composable<MoviesScreenRoute> {
            MoviesScreen(onOpenMovie = onOpenMovie)
        }

        composable<SearchScreenRoute> {
            SearchScreen(onOpenMovie = onOpenMovie)
        }
    }
}
