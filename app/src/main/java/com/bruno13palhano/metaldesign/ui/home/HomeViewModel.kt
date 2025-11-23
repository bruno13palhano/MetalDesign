package com.bruno13palhano.metaldesign.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruno13palhano.data.model.Project
import com.bruno13palhano.data.usecase.GetProjectsUseCase
import com.bruno13palhano.data.usecase.SaveProjectUseCase
import com.bruno13palhano.metaldesign.ui.di.DispatcherIO
import com.bruno13palhano.metaldesign.ui.shared.Container
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

class HomeViewModel
@AssistedInject
constructor(
    private val getProjectsUseCase: GetProjectsUseCase,
    private val saveProjectUseCase: SaveProjectUseCase,
    @param:DispatcherIO private val dispatcherIO: CoroutineDispatcher,
    @Assisted private val initialState: HomeState,
) : ViewModel() {
    val container =
        Container<HomeState, HomeSideEffect>(
            initialSTATE = initialState,
            scope = viewModelScope,
        )

    fun onEvent(event: HomeEvent) {
        when (event) {
            HomeEvent.LoadProjects -> loadProjects()

            is HomeEvent.UpdateNewProjectName -> updateNewProjectName(name = event.name)

            HomeEvent.ToggleNewProjectDialog -> toggleNewProjectDialog()

            HomeEvent.NewProject -> newProject()

            is HomeEvent.OpenProject -> openProject(id = event.id)

            HomeEvent.HideKeyboardAndClearFocus -> hideKeyboardAndClearFocus()
        }
    }

    private fun loadProjects() = container.intent(dispatcher = Dispatchers.IO) {
        reduce { copy(isLoading = true) }
        try {
            val list = getProjectsUseCase()
            reduce { copy(projects = list, isLoading = false) }
        } catch (_: Exception) {
            reduce { copy(isLoading = false) }
            postSideEffect(effect = HomeSideEffect.ShowError)
        }
    }

    private fun updateNewProjectName(name: String) = container.intent {
        val isInvalid = name.isBlank()
        reduce { copy(newProjectName = name, isNewProjectNameInvalid = isInvalid) }
    }

    private fun toggleNewProjectDialog() = container.intent {
        reduce { copy(isNewProjectDialogVisible = !isNewProjectDialogVisible) }
    }

    private fun newProject() = container.intent(dispatcher = dispatcherIO) {
        val project =
            Project(
                id = "${state.value.newProjectName}_${System.currentTimeMillis()}",
                name = state.value.newProjectName,
                shapes = emptyList(),
                createdAt = System.currentTimeMillis(),
            )

        saveProjectUseCase(project = project)

        postSideEffect(effect = HomeSideEffect.NavigateToProject(id = project.id))

        reduce { copy(isNewProjectDialogVisible = false, newProjectName = "") }
    }

    private fun openProject(id: String) = container.intent {
        postSideEffect(effect = HomeSideEffect.NavigateToProject(id = id))
    }

    private fun hideKeyboardAndClearFocus() = container.intent {
        postSideEffect(effect = HomeSideEffect.HideKeyboardAndClearFocus)
    }
}
