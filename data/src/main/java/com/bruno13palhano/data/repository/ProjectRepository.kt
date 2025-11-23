package com.bruno13palhano.data.repository

import com.bruno13palhano.data.model.Project
import com.bruno13palhano.data.model.Shape

interface ProjectRepository {
    suspend fun saveProject(project: Project)

    suspend fun getAllProjects(): List<Project>

    suspend fun getProjectById(id: String): Project?

    suspend fun deleteProject(id: String)

    suspend fun exportProject(project: Project): String

    suspend fun calculateCost(shapes: List<Shape>): Double
}
