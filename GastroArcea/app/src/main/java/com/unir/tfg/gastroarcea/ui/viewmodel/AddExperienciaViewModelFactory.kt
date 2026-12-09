package com.unir.tfg.gastroarcea.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import kotlin.jvm.java

/*
*  ViewModelFactory para el AddExperienciaViewModel
*
*  */
class AddExperienciaViewModelFactory(
    private val appContext: Context,
    private val experienciaId: Long? = null
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AddExperienciaViewModel::class.java)) {
            return AddExperienciaViewModel(appContext, experienciaId) as T
        }
        throw IllegalArgumentException("modelClass desconocido: ${modelClass.name}")
    }
}