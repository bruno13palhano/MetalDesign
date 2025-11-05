package com.bruno13palhano.domain.usecase

import com.bruno13palhano.domain.repository.ProjectRepository

class GetProjectUseCase(
    private val repository: ProjectRepository
) {
    suspend operator fun invoke() = repository.getAllProjects()
}