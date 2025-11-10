package com.bruno13palhano.data.usecase

import com.bruno13palhano.data.repository.ProjectRepository

class GetProjectsUseCase(
    private val repository: ProjectRepository
) {
    suspend operator fun invoke() = repository.getAllProjects()
}