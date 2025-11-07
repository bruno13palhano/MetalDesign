package com.bruno13palhano.metaldesign.ui.home

import com.bruno13palhano.domain.model.Project

data class HomeState(
    val projects: List<Project> = emptyList(),
    val isLoading: Boolean = false,
)

sealed interface HomeEvent {
    data object LoadProjects : HomeEvent
    data class OpenProject(val id: String) : HomeEvent
}

sealed interface HomeSideEffect {
    data class NavigateToProject(val id: String) : HomeSideEffect
    data object ShowError : HomeSideEffect
}