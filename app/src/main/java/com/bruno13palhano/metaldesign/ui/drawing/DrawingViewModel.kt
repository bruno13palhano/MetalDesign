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
        container.intent {
            when (event) {
                is DrawingEvent.OnToolSelected -> reduce { copy(currentTool = event.tool) }

                is DrawingEvent.OnDragStart -> {
                    val st = state.value
                    val start = snapIfNeeded(event.position, st)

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

                is DrawingEvent.OnDrag -> {
                    val st = state.value
                    val current = st.preview ?: return@intent
                    val pos = snapIfNeeded(event.position, st)

                    when (current.type) {
                        DrawTool.Freehand -> reduce {
                            copy(preview = current.copy(pathPoints = current.pathPoints + pos))
                        }
                        else -> reduce { copy(preview = current.copy(endX = pos.x, endY = pos.y)) }
                    }
                }

                DrawingEvent.OnDragEnd -> {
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

                DrawingEvent.OnClear -> reduce { copy(shapes = emptyList(), preview = null) }

                DrawingEvent.OnToggleGrid -> { reduce { copy(gridEnabled = !gridEnabled) } }

                DrawingEvent.OnToggleSnap -> { reduce { copy(snapToGrid = !snapToGrid) } }

                DrawingEvent.OnToggleVertMenu -> { reduce { copy(isVertMenuVisible = !isVertMenuVisible) } }

                DrawingEvent.OnOpenMaterials -> {
                    postSideEffect(effect = DrawingSideEffect.NavigateToMaterials)
                }

                DrawingEvent.OnOpenCostSummary -> {
                    postSideEffect(effect = DrawingSideEffect.NavigateToCostSummary)
                }

                DrawingEvent.OnNavigateBack -> {
                    postSideEffect(effect = DrawingSideEffect.NavigateBack)
                }
            }
        }
    }

    private fun snapIfNeeded(point: Offset, st: DrawingState): Offset {
        if (st.currentTool == DrawTool.Freehand || !st.snapToGrid) return point

        val gx = st.gridSizePx
        val sx = (point.x / gx).toInt() * gx
        val sy = (point.y / gx).toInt() * gx

        return Offset(sx, sy)
    }
}