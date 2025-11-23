package com.bruno13palhano.metaldesign.ui.materials

import androidx.compose.runtime.Composable
import com.bruno13palhano.metaldesign.ui.factory.ViewModelFactoryEntryPoint
import com.bruno13palhano.metaldesign.ui.factory.assistedViewModel

@Composable
fun MaterialsScreen(
    viewModel: MaterialsViewModel =
        assistedViewModel(
            state = MaterialsState(),
            entryPoint = ViewModelFactoryEntryPoint::class.java,
            factorySelector = { entryPoint, state ->
                entryPoint.materialsViewModelFactory().create(state = state)
            },
        ),
    onBack: () -> Unit,
) {
}

@Composable
fun MaterialsContent() {
}
