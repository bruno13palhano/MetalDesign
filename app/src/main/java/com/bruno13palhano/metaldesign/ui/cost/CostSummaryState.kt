package com.bruno13palhano.metaldesign.ui.cost

import androidx.compose.runtime.Immutable
import com.bruno13palhano.domain.model.Shape

@Immutable
data class CostSummaryState(
    val total: Double = 0.0
)

@Immutable
sealed interface CostSummaryEvent {
    data class Calculate(val shapes: List<Shape>) : CostSummaryEvent
}