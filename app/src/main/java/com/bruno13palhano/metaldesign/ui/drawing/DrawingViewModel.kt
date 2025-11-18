package com.bruno13palhano.metaldesign.ui.drawing

import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruno13palhano.data.usecase.CalculateCostUseCase
import com.bruno13palhano.data.usecase.ExportProjectUseCase
import com.bruno13palhano.data.usecase.SaveProjectUseCase
import com.bruno13palhano.metaldesign.ui.shared.Container
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.UUID

class DrawingViewModel @AssistedInject constructor(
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
             is DrawingEvent.OnToolSelected -> toolSelected(tool = event.tool)
             is DrawingEvent.OnDragStart -> dragStart(position = event.position)
             is DrawingEvent.OnDrag -> drag(position = event.position)
             DrawingEvent.OnDragEnd -> dragEnd()
             DrawingEvent.OnClear -> clear()
             DrawingEvent.OnToggleGrid -> toggleGrid()
             DrawingEvent.OnToggleSnap -> toggleSnap()
             DrawingEvent.OnToggleVertMenu -> toggleVertMenu()
             DrawingEvent.OnOpenMaterials -> openMaterials()
             DrawingEvent.OnOpenCostSummary -> openCostSummary()
             DrawingEvent.OnNavigateBack -> navigateBack()
         }
    }

    private fun toolSelected(tool: DrawTool) = container.intent {
        reduce { copy(currentTool = tool) }
    }

    private fun dragStart(position: Offset) = container.intent {
        val st = state.value
        val start = snapIfNeeded(position, st)

        val newShape = when (st.currentTool) {
            DrawTool.Freehand -> PresentationShape(
                id = UUID.randomUUID().toString(),
                type = DrawTool.Freehand,
                pathPoints = listOf(start)
            )
            else -> PresentationShape(
                id = UUID.randomUUID().toString(),
                type = st.currentTool,
                startX = start.x,
                startY = start.y,
                endX = start.x,
                endY = start.y
            )
        }

        reduce { copy(preview = newShape) }
    }

    private fun drag(position: Offset) = container.intent {
        val st = state.value
        val current = st.preview ?: return@intent
        val pos = snapIfNeeded(position, st)

        when (current.type) {
            DrawTool.Freehand -> reduce {
                copy(preview = current.copy(pathPoints = current.pathPoints + pos))
            }
            else -> reduce { copy(preview = current.copy(endX = pos.x, endY = pos.y)) }
        }
    }

    private fun dragEnd() = container.intent {
        val st = state.value
        st.preview?.let { p ->
            reduce {
                copy(
                    shapes = shapes + p,
                    preview = null
                )
            }
        }
    }

    private fun clear() = container.intent {
        reduce { copy(shapes = emptyList(), preview = null) }
    }

    private fun toggleGrid() = container.intent {
        reduce { copy(gridEnabled = !gridEnabled) }
    }

    private fun toggleSnap() = container.intent {
        reduce { copy(snapToGrid = !snapToGrid) }
    }

    private fun toggleVertMenu() = container.intent {
        reduce { copy(isVertMenuVisible = !isVertMenuVisible) }
    }

    private fun openMaterials() = container.intent {
        postSideEffect(effect = DrawingSideEffect.NavigateToMaterials)
    }

    private fun openCostSummary() = container.intent {
        postSideEffect(effect = DrawingSideEffect.NavigateToCostSummary)
    }

    private fun navigateBack() = container.intent {
        postSideEffect(effect = DrawingSideEffect.NavigateBack)
    }

    private fun snapIfNeeded(point: Offset, st: DrawingState): Offset {
        if (st.currentTool == DrawTool.Freehand || !st.snapToGrid) return point

        val gx = st.gridSizePx
        val sx = (point.x / gx).toInt() * gx
        val sy = (point.y / gx).toInt() * gx

        return Offset(sx, sy)
    }
}