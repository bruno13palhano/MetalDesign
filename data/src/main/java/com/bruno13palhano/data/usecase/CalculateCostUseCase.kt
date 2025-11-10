package com.bruno13palhano.data.usecase

import com.bruno13palhano.data.model.Shape
import com.bruno13palhano.data.repository.ProjectRepository

class CalculateCostUseCase(
    private val repository: ProjectRepository
) {
    suspend operator fun invoke(shapes: List<Shape>): Double {
        return repository.calculateCost(shapes = shapes)
    }
}