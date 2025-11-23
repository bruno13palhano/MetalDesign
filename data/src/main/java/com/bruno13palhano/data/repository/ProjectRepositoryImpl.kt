package com.bruno13palhano.data.repository

import com.bruno13palhano.data.local.dao.ProjectDao
import com.bruno13palhano.data.mapper.EntityMapper
import com.bruno13palhano.data.model.Project
import com.bruno13palhano.data.model.Shape
import jakarta.inject.Inject
import kotlinx.serialization.json.Json

internal class ProjectRepositoryImpl @Inject constructor(
    private val dao: ProjectDao
) : ProjectRepository {
    private val json = Json { prettyPrint = true }

    override suspend fun saveProject(project: Project) {
        dao.insert(project = EntityMapper.fromDomain(project = project))
    }

    override suspend fun getAllProjects(): List<Project> {
        return dao.getAll().map(EntityMapper::toDomain)
    }

    override suspend fun getProjectById(id: String): Project? {
        val project = dao.getById(id = id)
        return project?.let { EntityMapper.toDomain(entity = it) }
    }

    override suspend fun deleteProject(id: String) {
        dao.deleteById(id = id)
    }

    override suspend fun exportProject(project: Project): String {
        return json.encodeToString(project)
    }

    override suspend fun calculateCost(shapes: List<Shape>): Double {
        return shapes.sumOf { shape ->
            val volume = shape.width * shape.height * shape.thickness
            val weight = volume * shape.material.density
            weight * shape.material.pricePerKg
        }
    }
}