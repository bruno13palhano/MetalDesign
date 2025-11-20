package com.bruno13palhano.metaldesign.ui.drawing

import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruno13palhano.data.model.Material
import com.bruno13palhano.data.model.Project
import com.bruno13palhano.data.model.Shape
import com.bruno13palhano.data.model.ShapeType
import com.bruno13palhano.data.usecase.CalculateCostUseCase
import com.bruno13palhano.data.usecase.ExportProjectUseCase
import com.bruno13palhano.data.usecase.SaveProjectUseCase
import com.bruno13palhano.metaldesign.ui.shared.Container
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import java.util.UUID
import kotlin.math.abs
import kotlin.math.hypot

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

    private val defaultMaterial = Material(
        id = "steel",
        name = "Steel",
        pricePerKg = 5.5,
        density = 7850.0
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
             DrawingEvent.OnCalculateCost -> calculateCost()
             DrawingEvent.OnExportProject -> exportProject()
             DrawingEvent.OnSaveProject -> saveProject()
             DrawingEvent.OnOpenMaterials -> openMaterials()
             DrawingEvent.OnOpenCostSummary -> openCostSummary()
             DrawingEvent.OnNavigateBack -> navigateBack()
         }
    }

    private fun calculateCost() = container.intent(dispatcher = Dispatchers.IO) {
        val state = state.value
        val shapes = state.shapes.map { it.toDomainShape() }

        val cost = calculateCostUseCase(shapes = shapes)
        postSideEffect(effect = DrawingSideEffect.ShowCost(cost))
    }

    private fun exportProject() = container.intent {
       val state = state.value
        state.currentProject?.let { p ->
            val shapes = state.shapes.map { it.toDomainShape() }
            val project = Project(
                id = p.id,
                name = p.name,
                shapes = shapes,
                createdAt = p.createdAt
            )

            val json = exportProjectUseCase(project)
            postSideEffect(effect = DrawingSideEffect.ExportJson(json))
        }
    }

    private fun saveProject() = container.intent {
        val shapes = state.value.shapes.map { it.toDomainShape() }

        val project = Project(
            id = state.value.currentProject?.id ?: UUID.randomUUID().toString(),
            name = state.value.currentProject?.name ?: "",
            shapes = shapes,
            createdAt = System.currentTimeMillis()
        )

        try {
            saveProjectUseCase(project)
            postSideEffect(effect = DrawingSideEffect.ShowMessage(message = "Success"))
        } catch (_: Exception) {
            postSideEffect(effect = DrawingSideEffect.ShowMessage(message = "Error"))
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

    private fun PresentationShape.toDomainShape(material: Material = defaultMaterial): Shape {
        val scale = 200.0

        return when (type) {
            DrawTool.Line -> {
                val widthMeters = hypot(
                    (endX - startX).toDouble(),
                    (endY - startY).toDouble()
                ) / scale

                Shape(
                    type = ShapeType.LINE,
                    width = widthMeters,
                    height = 0.0,
                    thickness = thicknessMeters,
                    material = material
                )
            }

            DrawTool.Rectangle -> {
                val widthMeters = abs(endX - startX) / scale
                val heightMeters = abs(endY - startY) / scale

                Shape(
                    type = ShapeType.RECTANGLE,
                    width = widthMeters,
                    height = heightMeters,
                    thickness = thicknessMeters,
                    material = material
                )
            }

            DrawTool.Freehand -> {
                if (pathPoints.isEmpty()) {
                    Shape(
                        type = ShapeType.FREEHAND,
                        width = 0.0,
                        height = 0.0,
                        thickness = thicknessMeters,
                        material = material
                    )
                } else {
                    val xs = pathPoints.map { it.x }
                    val ys = pathPoints.map { it.y }

                    val widthMeters = (xs.max() - xs.min()) / scale
                    val heightMeters = (ys.max() - ys.min()) / scale

                    Shape(
                        type = ShapeType.FREEHAND,
                        width = widthMeters,
                        height = heightMeters,
                        thickness = thicknessMeters,
                        material = material
                    )
                }
            }

            else -> throw IllegalArgumentException("The tool does not exist: $type")
        }
    }
}