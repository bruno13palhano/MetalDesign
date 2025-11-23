package com.bruno13palhano.metaldesign.ui.drawing

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Draw
import androidx.compose.material.icons.outlined.LinearScale
import androidx.compose.material.icons.outlined.Rectangle
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import com.bruno13palhano.data.model.Project
import com.bruno13palhano.metaldesign.R
import java.io.OutputStream
import kotlin.math.hypot

sealed class ToolItem(
    val icon: ImageVector,
    val drawTool: DrawTool,
    @param:StringRes val name: Int,
) {
    data object SelectItem : ToolItem(
        icon = Icons.Outlined.ArrowUpward,
        drawTool = DrawTool.Select,
        name = R.string.select,
    )

    data object LineItem : ToolItem(
        icon = Icons.Outlined.LinearScale,
        drawTool = DrawTool.Line,
        name = R.string.line,
    )

    data object FreehandItem : ToolItem(
        icon = Icons.Outlined.Draw,
        drawTool = DrawTool.Freehand,
        name = R.string.freehand,
    )

    data object RectangleItem : ToolItem(
        icon = Icons.Outlined.Rectangle,
        drawTool = DrawTool.Rectangle,
        name = R.string.rectangle,
    )
}

data class PresentationShape(
    val id: String,
    val type: DrawTool,
    val startX: Float = 0f,
    val startY: Float = 0f,
    val endX: Float = 0f,
    val endY: Float = 0f,
    val pathPoints: List<Offset> = emptyList(),
    val thicknessMeters: Double = 0.05,
) {
    fun lengthPx(): Float = hypot(endX - startX, endY - startY)
}

enum class DrawTool { Line, Freehand, Rectangle, Select, Clear }

data class DrawingState(
    val currentProject: Project? = null,
    val shapes: List<PresentationShape> = emptyList(),
    val preview: PresentationShape? = null,
    val selectedShapeId: String? = null,
    val tools: List<ToolItem> =
        listOf(
            ToolItem.SelectItem,
            ToolItem.FreehandItem,
            ToolItem.LineItem,
            ToolItem.RectangleItem,
        ),
    val currentTool: DrawTool = DrawTool.Select,
    val gridEnabled: Boolean = true,
    val snapToGrid: Boolean = true,
    val isVertMenuVisible: Boolean = false,
    val gridSizePx: Float = 40f,
    val scalePxPerMeter: Float = 200f,
)

sealed interface DrawingEvent {
    data class OnLoadCurrentProject(val id: String) : DrawingEvent

    data class OnDragStart(val position: Offset) : DrawingEvent

    data class OnDrag(val position: Offset) : DrawingEvent

    object OnDragEnd : DrawingEvent

    data class OnToolSelected(val tool: DrawTool) : DrawingEvent

    data object OnClear : DrawingEvent

    data object OnToggleGrid : DrawingEvent

    data object OnToggleSnap : DrawingEvent

    data object OnToggleVertMenu : DrawingEvent

    data object OnSaveProject : DrawingEvent

    data class OnExportProject(val stream: OutputStream) : DrawingEvent

    data object OnLaunchExportProject : DrawingEvent

    data object OnCalculateCost : DrawingEvent

    data object OnOpenMaterials : DrawingEvent

    data object OnOpenCostSummary : DrawingEvent

    data object OnNavigateBack : DrawingEvent
}

sealed interface DrawingSideEffect {
    data class ShowMessage(val message: String) : DrawingSideEffect

    data object ExportJson : DrawingSideEffect

    data class ShowCost(val value: Double) : DrawingSideEffect

    data object NavigateToMaterials : DrawingSideEffect

    data object NavigateToCostSummary : DrawingSideEffect

    data object NavigateBack : DrawingSideEffect
}

enum class DrawingVertMenuOptions {
    NAVIGATE_TO_MATERIALS,
    NAVIGATE_TO_COST_SUMMARY,
}
