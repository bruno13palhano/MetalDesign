package com.bruno13palhano.domain.usecase

import com.bruno13palhano.domain.model.Shape
import com.bruno13palhano.domain.repository.ProjectRepository

class CalculateCostUseCase(
    private val repository: ProjectRepository
) {
    suspend operator fun invoke(shapes: List<Shape>): Double {
        return repository.calculateCost(shapes = shapes)
    }
}