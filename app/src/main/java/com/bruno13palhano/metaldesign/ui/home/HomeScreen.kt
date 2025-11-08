package com.bruno13palhano.metaldesign.ui.home

import androidx.compose.runtime.Composable
import com.bruno13palhano.metaldesign.ui.factory.ViewModelFactoryEntryPoint
import com.bruno13palhano.metaldesign.ui.factory.assistedViewModel

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = assistedViewModel(
        state = HomeState(),
        entryPoint = ViewModelFactoryEntryPoint::class.java,
        factorySelector = { entryPoint, state ->
            entryPoint.homeViewModelFactory().create(state = state)
        }
    ),
    onOpenProject: (id: String) -> Unit
) {

}

@Composable
fun HomeContent() {

}