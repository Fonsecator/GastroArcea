package com.unir.tfg.gastroarcea.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.unir.tfg.gastroarcea.data.ExperienciaFeedDO
import com.unir.tfg.gastroarcea.domain.repository.ExperienciasRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MapaViewModel : ViewModel() {

    val experiencias: StateFlow<List<ExperienciaFeedDO>> = ExperienciasRepository.experiencias

    init {
        if (experiencias.value.isEmpty()) {
            viewModelScope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        ExperienciasRepository.recargarExperiencias()
                    }
                } catch (_: Exception) {
                }
            }
        }
    }
}