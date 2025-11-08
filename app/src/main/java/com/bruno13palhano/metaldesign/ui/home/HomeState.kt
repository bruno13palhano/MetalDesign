package com.bruno13palhano.metaldesign.ui.home

import androidx.compose.runtime.Immutable
import com.bruno13palhano.domain.model.Project

@Immutable
data class HomeState(
    val projects: List<Project> = emptyList(),
    val isLoading: Boolean = false,
)

@Immutable
sealed interface HomeEvent {
    data object LoadProjects : HomeEvent
    data class OpenProject(val id: String) : HomeEvent
}

@Immutable
sealed interface HomeSideEffect {
    data class NavigateToProject(val id: String) : HomeSideEffect
    data object ShowError : HomeSideEffect
}