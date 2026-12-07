package com.unir.tfg.gastroarcea.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.unir.tfg.gastroarcea.domain.repository.BbddRepository
import com.unir.tfg.gastroarcea.domain.repository.BbddRepositoryInterface

class GestionGruposViewModelFactory(
    private val appContext: Context
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GestionGruposViewModel::class.java)) {
            return GestionGruposViewModel(appContext) as T
        }
        throw IllegalArgumentException("Clase ViewModel desconocida: ${modelClass.name}")
    }
}