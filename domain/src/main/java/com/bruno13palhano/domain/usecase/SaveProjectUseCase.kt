package com.bruno13palhano.domain.usecase

import com.bruno13palhano.domain.model.Project
import com.bruno13palhano.domain.repository.ProjectRepository

class SaveProjectUseCase(
    private val repository: ProjectRepository
) {
    suspend operator fun invoke(project: Project) {
        repository.saveProject(project = project)
    }
}