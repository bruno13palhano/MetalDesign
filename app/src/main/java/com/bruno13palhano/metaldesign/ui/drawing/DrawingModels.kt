package com.bruno13palhano.metaldesign.ui.drawing

import androidx.compose.ui.geometry.Offset
import com.bruno13palhano.data.model.Material
import com.bruno13palhano.data.model.Shape
import com.bruno13palhano.data.model.ShapeType

data class DrawingState(
    val shapes: List<Shape> = emptyList(),
    val selectedShape: Shape? = null,
    val currentTool: ShapeType = ShapeType.RECTANGLE,
    val materials: List<Material> = emptyList(),
    val selectedMaterial: Material? = null,
    val isDrawing: Boolean = false,
    val startPoint: Offset? = null,
    val currentPoint: Offset? = null,
    val totalCost: Double = 0.0,
    val message: String? = null,
    val showMaterialDialog: Boolean = false
)

sealed interface DrawingEvent {
    data class StartDrawing(val point: Offset) : DrawingEvent
    data class MoveDrawing(val point: Offset) : DrawingEvent
    data class EndDrawing(val point: Offset) : DrawingEvent
    data class SelectTool(val tool: ShapeType) : DrawingEvent
    data class SelectMaterial(val material: Material) : DrawingEvent
    data object OpenMaterialDialog : DrawingEvent
    data object CloseMaterialDialog : DrawingEvent
    data object ClearCanvas : DrawingEvent
    data class AddShape(val shape: Shape) : DrawingEvent
    data class RemoveShape(val id: String) : DrawingEvent
    data object CalculateCost : DrawingEvent
    data object SaveProject : DrawingEvent
    data object ExportProject : DrawingEvent
}

sealed interface DrawingSideEffect {
    data class ShowMessage(val message: String) : DrawingSideEffect
}