package com.charan.setupBox.presentation.navigation

import kotlinx.serialization.Serializable

@Serializable
object HomeScreenNav

@Serializable
object AuthScreenNav

@Serializable
object HomeScreenRoute

@Serializable
object LoginScreenRoute

@Serializable
data class OTPScreenRoute(val email: String)

@Serializable
data class OTPScreenNav(val email: String)

@Serializable
object SettingsScreenRoute

@Serializable
object ChannelsScreeRoute

@Serializable
object MoviesScreenRoute

@Serializable
object SearchScreenRoute
