package com.unir.tfg.gastroarcea.domain.repository;

import android.net.Uri
import com.unir.tfg.gastroarcea.data.ImagenSubida
import com.unir.tfg.gastroarcea.data.ds.StorageDS
import android.content.Context


interface StorageRepositoryInterface {
    suspend fun uploadImagenesExperiencia( appContext: Context, uris: List<Uri>): List<ImagenSubida>
    suspend fun eliminarImagenes(fileNames: List<String>)

}

public class StorageRepository (private val storageDS: StorageDS = StorageDS()) : StorageRepositoryInterface{
    override suspend fun uploadImagenesExperiencia(appContext: Context ,uris: List<Uri>): List<ImagenSubida> {
        return storageDS.uploadImagenesExperiencia(appContext, uris)
    }
    override suspend fun eliminarImagenes(fileNames: List<String>) {
        storageDS.eliminarImagenes(fileNames)
    }
}

