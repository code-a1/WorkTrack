package com.codea1.worktrack.ui.navigation

import kotlinx.serialization.Serializable

open class Destination

@Serializable
data object Report : Destination()

@Serializable
data class Work(var id: Int? = null) : Destination()

@Serializable
data object Home : Destination()

@Serializable
data class Track(var id: Int? = null) : Destination()

@Serializable
data object Settings : Destination()

@Serializable
data object Onboarding : Destination()