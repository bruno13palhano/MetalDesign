package com.bruno13palhano.metaldesign.ui.home

import androidx.compose.runtime.Immutable
import com.bruno13palhano.data.model.Project

@Immutable
data class HomeState(
    val projects: List<Project> = emptyList(),
    val newProjectName: String = "",
    val isNewProjectNameInvalid: Boolean = false,
    val isLoading: Boolean = false,
    val isNewProjectDialogVisible: Boolean = false,
)

@Immutable
sealed interface HomeEvent {
    data object LoadProjects : HomeEvent

    data class UpdateNewProjectName(val name: String) : HomeEvent

    data object ToggleNewProjectDialog : HomeEvent

    data object NewProject : HomeEvent

    data class OpenProject(val id: String) : HomeEvent

    data object HideKeyboardAndClearFocus : HomeEvent
}

@Immutable
sealed interface HomeSideEffect {
    data class NavigateToProject(val id: String) : HomeSideEffect

    data object ShowError : HomeSideEffect

    data object HideKeyboardAndClearFocus : HomeSideEffect
}
