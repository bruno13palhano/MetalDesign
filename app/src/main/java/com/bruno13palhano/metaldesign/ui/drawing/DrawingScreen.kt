package com.bruno13palhano.metaldesign.ui.drawing

import androidx.compose.runtime.Composable
import com.bruno13palhano.metaldesign.ui.factory.ViewModelFactoryEntryPoint
import com.bruno13palhano.metaldesign.ui.factory.assistedViewModel

@Composable
fun DrawingScreen(
    viewModel: DrawingViewModel = assistedViewModel(
        state = DrawingState(),
        entryPoint = ViewModelFactoryEntryPoint::class.java,
        factorySelector = { entryPoint, state ->
            entryPoint.drawingViewModelFactory().create(state = state)
        }
    )
) {

}

@Composable
fun DrawingContent() {

}