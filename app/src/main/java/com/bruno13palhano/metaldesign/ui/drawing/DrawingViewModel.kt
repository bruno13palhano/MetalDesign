package com.bruno13palhano.metaldesign.ui.drawing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruno13palhano.domain.model.Project
import com.bruno13palhano.domain.model.Shape
import com.bruno13palhano.domain.usecase.CalculateCostUseCase
import com.bruno13palhano.domain.usecase.ExportProjectUseCase
import com.bruno13palhano.domain.usecase.SaveProjectUseCase
import com.bruno13palhano.metaldesign.ui.shared.Container
import dagger.assisted.Assisted
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class DrawingViewModel @Inject constructor(
    private val saveProjectUseCase: SaveProjectUseCase,
    private val exportProjectUseCase: ExportProjectUseCase,
    private val calculateCostUseCase: CalculateCostUseCase,
    @Assisted private val initialState: DrawingState
) : ViewModel() {
    val container = Container<DrawingState, DrawingSideEffect>(
        initialSTATE = initialState,
        scope = viewModelScope
    )

    fun onEvent(event: DrawingEvent) {
        when (event) {
            is DrawingEvent.AddShape -> addShape(shape = event.shape)
            is DrawingEvent.RemoveShape -> removeShape(id = event.id)
            DrawingEvent.CalculateCost -> calculateCost()
            DrawingEvent.SaveProject -> saveProject()
            DrawingEvent.ExportProject -> exportProject()
        }
    }

    private fun addShape(shape: Shape) = container.intent {
        reduce { copy(shapes = state.value.shapes + shape) }
    }

    private fun removeShape(id: String) = container.intent {
        reduce { copy(shapes = state.value.shapes.filterNot { it.id == id }) }
    }

    private  fun calculateCost() = container.intent {
        val total = calculateCostUseCase(shapes = state.value.shapes)
        reduce { copy(totalCost = total) }
        postSideEffect(effect = DrawingSideEffect.ShowMessage(message = "Cost: R${"2.%f".format(total)}"))
    }

    private fun saveProject() = container.intent {
        val project = Project(
            id = UUID.randomUUID().toString(),
            name = "Project ${System.currentTimeMillis()}",
            shapes= state.value.shapes,
            createdAt = System.currentTimeMillis()
        )
        saveProjectUseCase(project = project)
        postSideEffect(effect = DrawingSideEffect.ShowMessage(message = "Project saved!"))

    }

    private fun exportProject() = container.intent {
        val project = Project(
            id = UUID.randomUUID().toString(),
            name = "project",
            shapes = state.value.shapes,
            createdAt = System.currentTimeMillis()
        )
        exportProjectUseCase(project = project)
    }
}