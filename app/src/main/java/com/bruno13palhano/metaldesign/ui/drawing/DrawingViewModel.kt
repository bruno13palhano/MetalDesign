package com.bruno13palhano.metaldesign.ui.drawing

import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruno13palhano.data.model.Material
import com.bruno13palhano.data.model.Project
import com.bruno13palhano.data.model.Shape
import com.bruno13palhano.data.model.ShapeType
import com.bruno13palhano.data.repository.ProjectRepository
import com.bruno13palhano.data.usecase.CalculateCostUseCase
import com.bruno13palhano.data.usecase.ExportProjectUseCase
import com.bruno13palhano.data.usecase.SaveProjectUseCase
import com.bruno13palhano.metaldesign.ui.shared.Container
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.io.OutputStream
import java.util.UUID
import kotlin.math.abs
import kotlinx.coroutines.Dispatchers

class DrawingViewModel
@AssistedInject
constructor(
    private val saveProjectUseCase: SaveProjectUseCase,
    private val exportProjectUseCase: ExportProjectUseCase,
    private val calculateCostUseCase: CalculateCostUseCase,
    private val projectRepository: ProjectRepository,
    @Assisted private val initialState: DrawingState,
) : ViewModel() {
    val container =
        Container<DrawingState, DrawingSideEffect>(
            initialSTATE = initialState,
            scope = viewModelScope,
        )

    private val defaultMaterial =
        Material(
            id = "steel",
            name = "Steel",
            pricePerKg = 5.5,
            density = 7850.0,
        )

    fun onEvent(event: DrawingEvent) {
        when (event) {
            is DrawingEvent.OnLoadCurrentProject -> loadCurrentProject(id = event.id)
            is DrawingEvent.OnToolSelected -> toolSelected(tool = event.tool)
            is DrawingEvent.OnDragStart -> dragStart(position = event.position)
            is DrawingEvent.OnDrag -> drag(position = event.position)
            DrawingEvent.OnDragEnd -> dragEnd()
            DrawingEvent.OnClear -> clear()
            DrawingEvent.OnToggleGrid -> toggleGrid()
            DrawingEvent.OnToggleSnap -> toggleSnap()
            DrawingEvent.OnToggleVertMenu -> toggleVertMenu()
            DrawingEvent.OnCalculateCost -> calculateCost()
            is DrawingEvent.OnExportProject -> exportProject(stream = event.stream)
            DrawingEvent.OnSaveProject -> saveProject()
            DrawingEvent.OnOpenMaterials -> openMaterials()
            DrawingEvent.OnOpenCostSummary -> openCostSummary()
            DrawingEvent.OnNavigateBack -> navigateBack()
            DrawingEvent.OnLaunchExportProject ->
                container.intent {
                    postSideEffect(effect = DrawingSideEffect.ExportJson)
                }
        }
    }

    private fun loadCurrentProject(id: String) = container.intent(dispatcher = Dispatchers.IO) {
        val project = projectRepository.getProjectById(id = id)

        project?.let {
            reduce {
                copy(
                    currentProject = project,
                    shapes =
                    it.shapes.map { shape ->
                        shape.toPresentationShape(scalePxPerMeter = scalePxPerMeter)
                    },
                    preview = null,
                    selectedShapeId = null,
                )
            }
        }
    }

    private fun calculateCost() = container.intent(dispatcher = Dispatchers.IO) {
        val state = state.value
        val shapes = state.shapes.map { it.toDomainShape() }

        val cost = calculateCostUseCase(shapes = shapes)
        postSideEffect(effect = DrawingSideEffect.ShowCost(cost))
    }

    private fun exportProject(stream: OutputStream) = container.intent {
        val state = state.value
        state.currentProject?.let { p ->
            val shapes = state.shapes.map { it.toDomainShape() }
            val project =
                Project(
                    id = p.id,
                    name = p.name,
                    shapes = shapes,
                    createdAt = p.createdAt,
                )

            val json = exportProjectUseCase(project)
            stream.bufferedWriter().use { it.write(json) }
//            postSideEffect(effect = DrawingSideEffect.ExportJson(json))
        }
    }

    private fun saveProject() = container.intent {
        val shapes = state.value.shapes.map { it.toDomainShape() }

        state.value.currentProject?.let { project ->
            val updatedProject = project.copy(shapes = shapes)

            try {
                saveProjectUseCase(updatedProject)
                postSideEffect(effect = DrawingSideEffect.ShowMessage(message = "Success"))
            } catch (_: Exception) {
                postSideEffect(effect = DrawingSideEffect.ShowMessage(message = "Error"))
            }
        }
    }

    private fun toolSelected(tool: DrawTool) = container.intent {
        reduce { copy(currentTool = tool) }
    }

    private fun dragStart(position: Offset) = container.intent {
        val st = state.value
        val start = snapIfNeeded(position, st)

        val newShape =
            when (st.currentTool) {
                DrawTool.Freehand ->
                    PresentationShape(
                        id = UUID.randomUUID().toString(),
                        type = DrawTool.Freehand,
                        pathPoints = listOf(start),
                    )
                else ->
                    PresentationShape(
                        id = UUID.randomUUID().toString(),
                        type = st.currentTool,
                        startX = start.x,
                        startY = start.y,
                        endX = start.x,
                        endY = start.y,
                    )
            }

        reduce { copy(preview = newShape) }
    }

    private fun drag(position: Offset) = container.intent {
        val st = state.value
        val current = st.preview ?: return@intent
        val pos = snapIfNeeded(position, st)

        when (current.type) {
            DrawTool.Freehand ->
                reduce {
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
                    preview = null,
                )
            }
        }
    }

    private fun clear() = container.intent {
        reduce { copy(shapes = emptyList(), preview = null) }
        saveProject()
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

    private fun PresentationShape.toDomainShape(
        scalePxPerMeter: Float = 200f,
        material: Material = defaultMaterial,
    ): Shape = when (type) {
        DrawTool.Line -> {
            Shape(
                id = id,
                type = ShapeType.LINE,
                startX = (startX / scalePxPerMeter).toDouble(),
                startY = (startY / scalePxPerMeter).toDouble(),
                endX = (endX / scalePxPerMeter).toDouble(),
                endY = (endY / scalePxPerMeter).toDouble(),
                width = (abs(endX - startX) / scalePxPerMeter).toDouble(),
                height = thicknessMeters,
                thickness = thicknessMeters,
                material = material,
            )
        }

        DrawTool.Rectangle -> {
            Shape(
                id = id,
                type = ShapeType.RECTANGLE,
                startX = (startX / scalePxPerMeter).toDouble(),
                startY = (startY / scalePxPerMeter).toDouble(),
                width = (abs(endX - startX) / scalePxPerMeter).toDouble(),
                height = (abs(endY - startY) / scalePxPerMeter).toDouble(),
                thickness = thicknessMeters,
                material = material,
            )
        }

        DrawTool.Freehand -> {
            val ptsMeters =
                pathPoints.map { p ->
                    (p.x / scalePxPerMeter).toDouble() to (p.y / scalePxPerMeter).toDouble()
                }

            val w = ptsMeters.maxOf { it.first } - ptsMeters.minOf { it.first }
            val h = ptsMeters.maxOf { it.second } - ptsMeters.minOf { it.second }

            Shape(
                id = id,
                type = ShapeType.FREEHAND,
                pathPoints = ptsMeters,
                width = w,
                height = h,
                thickness = thicknessMeters,
                material = material,
            )
        }

        else -> throw IllegalArgumentException("The tool does not exist: $type")
    }

    private fun Shape.toPresentationShape(scalePxPerMeter: Float): PresentationShape = when (type) {
        ShapeType.LINE ->
            PresentationShape(
                id = id,
                type = DrawTool.Line,
                startX = (startX * scalePxPerMeter).toFloat(),
                startY = (startY * scalePxPerMeter).toFloat(),
                endX = (endX * scalePxPerMeter).toFloat(),
                endY = (endY * scalePxPerMeter).toFloat(),
                thicknessMeters = thickness,
            )

        ShapeType.RECTANGLE ->
            PresentationShape(
                id = id,
                type = DrawTool.Rectangle,
                startX = (startX * scalePxPerMeter).toFloat(),
                startY = (startY * scalePxPerMeter).toFloat(),
                endX = ((startX + width) * scalePxPerMeter).toFloat(),
                endY = ((startY + height) * scalePxPerMeter).toFloat(),
                thicknessMeters = thickness,
            )

        ShapeType.FREEHAND ->
            PresentationShape(
                id = id,
                type = DrawTool.Freehand,
                pathPoints =
                pathPoints.map { (x, y) ->
                    Offset(
                        (x * scalePxPerMeter).toFloat(),
                        (y * scalePxPerMeter).toFloat(),
                    )
                },
                thicknessMeters = thickness,
            )

        else -> throw IllegalArgumentException("The tool does not exist: $type")
    }
}
