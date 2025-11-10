package com.bruno13palhano.data.usecase

import com.bruno13palhano.data.model.Project
import com.bruno13palhano.data.repository.ProjectRepository

class SaveProjectUseCase(
    private val repository: ProjectRepository
) {
    suspend operator fun invoke(project: Project) {
        repository.saveProject(project = project)
    }
}