package com.bruno13palhano.metaldesign.ui.materials

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bruno13palhano.domain.model.Material
import com.bruno13palhano.domain.repository.MaterialRepository
import com.bruno13palhano.metaldesign.ui.shared.Container
import dagger.assisted.Assisted
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MaterialsViewModel @Inject constructor(
    private val repository: MaterialRepository,
    @Assisted private val initialState: MaterialsState
) : ViewModel() {
    val container = Container<MaterialsState, Unit>(
        initialSTATE = initialState,
        scope = viewModelScope
    )

    fun onEvent(event: MaterialsEvent) {
        when (event) {
            MaterialsEvent.Load -> load()
            is MaterialsEvent.Add -> add(material = event.material)
            is MaterialsEvent.Delete -> delete(id = event.id)
        }
    }

    private fun load() = container.intent {
        reduce { copy(materials = repository.getAllMaterials()) }
    }

    private fun add(material: Material) = container.intent {
        repository.insertMaterial(material = material)
        reduce { copy(materials = repository.getAllMaterials()) }
    }

    private fun delete(id: String) = container.intent {
        repository.deleteMaterial(id = id)
        reduce { copy(materials = repository.getAllMaterials()) }
    }
}