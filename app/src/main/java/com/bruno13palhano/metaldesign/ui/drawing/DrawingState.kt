package com.bruno13palhano.metaldesign.ui.drawing

import com.bruno13palhano.domain.model.Shape

data class DrawingState(
    val shapes: List<Shape> = emptyList(),
    val totalCost: Double = 0.0,
    val message: String? = null,
)

sealed interface DrawingEvent {
    data class AddShape(val shape: Shape) : DrawingEvent
    data class RemoveShape(val id: String) : DrawingEvent
    data object CalculateCost : DrawingEvent
    data object SaveProject : DrawingEvent
    data object ExportProject : DrawingEvent
}

sealed interface DrawingSideEffect {
    data class ShowMessage(val message: String) : DrawingSideEffect
}