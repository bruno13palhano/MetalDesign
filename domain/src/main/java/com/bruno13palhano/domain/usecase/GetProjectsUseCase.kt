package com.bruno13palhano.domain.usecase

import com.bruno13palhano.domain.repository.ProjectRepository

class GetProjectsUseCase(
    private val repository: ProjectRepository
) {
    suspend operator fun invoke() = repository.getAllProjects()
}