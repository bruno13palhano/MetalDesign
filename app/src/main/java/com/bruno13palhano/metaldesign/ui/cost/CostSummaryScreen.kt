package com.bruno13palhano.metaldesign.ui.cost

import androidx.compose.runtime.Composable
import com.bruno13palhano.metaldesign.ui.factory.ViewModelFactoryEntryPoint
import com.bruno13palhano.metaldesign.ui.factory.assistedViewModel

@Composable
fun CostSummaryScreen(
    viewModel: CostSummaryViewModel =
        assistedViewModel(
            state = CostSummaryState(),
            entryPoint = ViewModelFactoryEntryPoint::class.java,
            factorySelector = { entryPoint, state ->
                entryPoint.costSummaryViewModelFactory().create(state = state)
            },
        ),
    onBack: () -> Unit,
) {
}

@Composable
fun CostSummaryContent() {
}
