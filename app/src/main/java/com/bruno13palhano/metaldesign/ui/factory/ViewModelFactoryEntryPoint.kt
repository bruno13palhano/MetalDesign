package com.bruno13palhano.metaldesign.ui.factory

import com.bruno13palhano.metaldesign.ui.cost.CostSummaryViewModelFactory
import com.bruno13palhano.metaldesign.ui.drawing.DrawingViewModelFactory
import com.bruno13palhano.metaldesign.ui.home.HomeViewModelFactory
import com.bruno13palhano.metaldesign.ui.materials.MaterialsViewModelFactory
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface ViewModelFactoryEntryPoint {
    fun homeViewModelFactory(): HomeViewModelFactory

    fun drawingViewModelFactory(): DrawingViewModelFactory

    fun materialsViewModelFactory(): MaterialsViewModelFactory

    fun costSummaryViewModelFactory(): CostSummaryViewModelFactory
}
