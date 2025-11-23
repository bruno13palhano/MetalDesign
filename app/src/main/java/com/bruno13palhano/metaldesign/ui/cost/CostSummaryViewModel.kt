package com.bruno13palhano.metaldesign.ui.cost

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruno13palhano.data.model.Shape
import com.bruno13palhano.data.usecase.CalculateCostUseCase
import com.bruno13palhano.metaldesign.ui.shared.Container
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

class CostSummaryViewModel
@AssistedInject
constructor(
    private val calculateCostUseCase: CalculateCostUseCase,
    @Assisted private val initialState: CostSummaryState,
) : ViewModel() {
    val container =
        Container<CostSummaryState, Unit>(
            initialSTATE = initialState,
            scope = viewModelScope,
        )

    fun onEvent(event: CostSummaryEvent) {
        when (event) {
            is CostSummaryEvent.Calculate -> calculate(shapes = event.shapes)
        }
    }

    private fun calculate(shapes: List<Shape>) = container.intent {
        val total = calculateCostUseCase(shapes = shapes)
        reduce { copy(total = total) }
    }
}
