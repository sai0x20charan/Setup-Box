package com.charan.setupBox.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

@Composable
fun NavAppHost(
    navHostController: NavHostController
) {
    NavHost(
        navController = navHostController,
        startDestination = HomeScreenNav
    ) {
        composable<HomeScreenNav> {
            HomeScreen()
        }
    }
}
