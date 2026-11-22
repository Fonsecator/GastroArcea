package com.unir.tfg.gastroarcea.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import kotlin.jvm.java

/*
* Para que Android instancie y destruya los ViewModel.
* En principio si no tiene parametros no es necesario.
*  */
class AddExperienciaViewModelFactory (private val appContext: Context) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AddExperienciaViewModel::class.java)) {
            return AddExperienciaViewModel(appContext) as T
        }
        throw IllegalArgumentException("modelClass desconocido: ${modelClass.name}")
    }
}