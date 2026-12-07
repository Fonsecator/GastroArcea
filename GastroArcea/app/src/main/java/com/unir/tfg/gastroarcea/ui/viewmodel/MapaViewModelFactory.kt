package com.unir.tfg.gastroarcea.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import kotlin.jvm.java

/*
* Para que Android instancie y destruya los ViewModel.
* En principio si no tiene parametros no es necesario.
*  */
class MapaViewModelFactory : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MapaViewModel::class.java)) {
            return MapaViewModel() as T
        }
        throw IllegalArgumentException("modelClass desconocido: ${modelClass.name}")
    }
}