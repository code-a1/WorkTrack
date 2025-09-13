package com.codea1.worktrack.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object Report

@Serializable
data class New(var id: Int? = null)

@Serializable
data object Home

@Serializable
data class Track(var id: Int? = null)

@Serializable
data object Settings