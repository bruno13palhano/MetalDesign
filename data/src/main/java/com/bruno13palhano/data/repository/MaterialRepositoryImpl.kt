package com.bruno13palhano.data.repository

import com.bruno13palhano.data.local.dao.MaterialDao
import com.bruno13palhano.data.local.entity.MaterialEntity
import com.bruno13palhano.data.model.Material
import jakarta.inject.Inject

internal class MaterialRepositoryImpl @Inject constructor(
    private val dao: MaterialDao
) : MaterialRepository {
    override suspend fun getAllMaterials(): List<Material> {
        return dao.getAll().map {
            Material(
                id = it.id,
                name = it.name,
                pricePerKg = it.pricePerKg,
                density = it.density,
            )
        }
    }

    override suspend fun insertMaterial(material: Material) {
        dao.insert(
            MaterialEntity(
                id = material.id,
                name = material.name,
                pricePerKg = material.pricePerKg,
                density = material.density,
            )
        )
    }

    override suspend fun updateMaterial(material: Material) {
        dao.update(
            MaterialEntity(
                id = material.id,
                name = material.name,
                pricePerKg = material.pricePerKg,
                density = material.density,
            )
        )
    }

    override suspend fun deleteMaterial(id: String) {
        dao.deleteById(id = id)
    }
}