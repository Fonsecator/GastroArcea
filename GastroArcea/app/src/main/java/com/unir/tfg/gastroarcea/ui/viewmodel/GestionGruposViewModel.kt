package com.unir.tfg.gastroarcea.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.unir.tfg.gastroarcea.data.GrupoDO
import com.unir.tfg.gastroarcea.data.MiembroGrupoDO
import com.unir.tfg.gastroarcea.domain.repository.AuthRepository
import com.unir.tfg.gastroarcea.domain.repository.AuthRepositoryInterface
import com.unir.tfg.gastroarcea.domain.repository.BbddRepository
import com.unir.tfg.gastroarcea.domain.repository.BbddRepositoryInterface
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GestionGruposUiState(
    val grupos: List<GrupoDO> = emptyList(),
    val usuarioActualId: String = "",
    val cargando: Boolean = false,
    val miembrosPorGrupo: Map<Long, List<MiembroGrupoDO>> = emptyMap(),
    val cargandoMiembrosGrupoId: Long? = null,
    val mensajeError: String? = null,
    val mensajeExito: String? = null
)

class GestionGruposViewModel(
    private val appContext: Context,
    private val bbddRepository: BbddRepositoryInterface = BbddRepository(),
    private val authRepository: AuthRepositoryInterface = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(GestionGruposUiState())
    val uiState: StateFlow<GestionGruposUiState> = _uiState.asStateFlow()

    fun cargarGrupos() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensajeError = null) }

            val user = authRepository.getCurrentUser()
            _uiState.update {
                it.copy(
                    usuarioActualId = user ?: "",
                )
            }

            _uiState.update {
                it.copy(
                    miembrosPorGrupo = emptyMap()
                )
            }

            bbddRepository.obtenerMisGrupos()
                .onSuccess { listaGrupos ->
                    _uiState.update {
                        it.copy(
                            grupos = listaGrupos,
                            cargando = false
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            mensajeError = "Error al cargar los grupos: ${error.localizedMessage}"
                        )
                    }
                }
        }
    }

    fun eliminarGrupo(grupo: GrupoDO) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensajeError = null) }
            bbddRepository.eliminarGrupo(grupo.id)
                .onSuccess {
                    _uiState.update { it.copy(mensajeExito = "Grupo \"${grupo.nombre}\" eliminado") }
                    cargarGrupos()
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            mensajeError = "No se pudo eliminar el grupo: ${error.localizedMessage}"
                        )
                    }
                }
        }
    }

    fun salirDeGrupo(grupo: GrupoDO) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, mensajeError = null) }
            bbddRepository.salirDeGrupo(grupo.id, uiState.value.usuarioActualId)
                .onSuccess {
                    _uiState.update { it.copy(mensajeExito = "Has salido de \"${grupo.nombre}\"") }
                    cargarGrupos()
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            mensajeError = "No se pudo abandonar el grupo: ${error.localizedMessage}"
                        )
                    }
                }
        }
    }

    fun cargarMiembrosDeGrupo(grupoId: Long) {
        if (_uiState.value.miembrosPorGrupo.containsKey(grupoId)) return

        viewModelScope.launch {
            _uiState.update { it.copy(cargandoMiembrosGrupoId = grupoId) }
            bbddRepository.obtenerMiembrosGrupo(grupoId)
                .onSuccess { listaMiembros ->
                    _uiState.update { estado ->
                        estado.copy(
                            miembrosPorGrupo = estado.miembrosPorGrupo + (grupoId to listaMiembros),
                            cargandoMiembrosGrupoId = null
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            cargandoMiembrosGrupoId = null,
                            mensajeError = "Error al cargar miembros: ${error.localizedMessage}"
                        )
                    }
                }
        }
    }

    fun actualizarNombreGrupo(grupoId: Long, nuevoNombre: String) {
        val nombreLimpio = nuevoNombre.trim()
        if (nombreLimpio.isBlank()) {
            _uiState.update { it.copy(mensajeError = "El nombre del grupo no puede estar vacío") }
            return
        }

        viewModelScope.launch {
            bbddRepository.actualizarNombreGrupo(grupoId, nombreLimpio)
                .onSuccess {
                    _uiState.update { estado ->
                        estado.copy(
                            grupos = estado.grupos.map { grupo ->
                                if (grupo.id == grupoId) grupo.copy(nombre = nombreLimpio) else grupo
                            },
                            mensajeExito = "Nombre del grupo actualizado"
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(mensajeError = "No se pudo actualizar el nombre: ${error.localizedMessage}")
                    }
                }
        }
    }

    fun limpiarMensajes() {
        _uiState.update { it.copy(mensajeError = null, mensajeExito = null) }
    }
}