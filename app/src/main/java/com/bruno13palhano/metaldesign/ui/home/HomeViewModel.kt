package com.bruno13palhano.metaldesign.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruno13palhano.domain.usecase.GetProjectUseCase
import com.bruno13palhano.metaldesign.ui.shared.Container
import dagger.assisted.Assisted
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getProjects: GetProjectUseCase,
    @Assisted private val initialState: HomeState
) : ViewModel() {
    val container = Container<HomeState, HomeSideEffect>(
        initialSTATE = initialState,
        scope = viewModelScope,
    )

    fun onEvent(event: HomeEvent) {
        when (event) {
            HomeEvent.LoadProjects -> loadProjects()

            is HomeEvent.OpenProject -> openProjects(id = event.id)
        }
    }

    private fun loadProjects() = container.intent {
        reduce { copy(isLoading = true) }
        try {
            val list = getProjects()
            reduce { copy(projects = list, isLoading = false) }
        } catch (e: Exception) {
            reduce { copy(isLoading = false) }
            postSideEffect(effect = HomeSideEffect.ShowError)
        }
    }

    private fun openProjects(id: String) = container.intent {
        postSideEffect(effect = HomeSideEffect.NavigateToProject(id = id))
    }
}