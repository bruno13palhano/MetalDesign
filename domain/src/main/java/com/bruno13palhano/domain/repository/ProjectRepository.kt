package com.bruno13palhano.domain.repository

import com.bruno13palhano.domain.model.Project
import com.bruno13palhano.domain.model.Shape

interface ProjectRepository {
    suspend fun saveProject(project: Project)
    suspend fun getAllProjects(): List<Project>
    suspend fun deleteProject(id: String)
    suspend fun exportProject(project: Project): String
    suspend fun calculateCost(shapes: List<Shape>): Double
}