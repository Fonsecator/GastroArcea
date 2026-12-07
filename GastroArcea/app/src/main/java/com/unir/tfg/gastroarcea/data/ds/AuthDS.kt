package com.unir.tfg.gastroarcea.data.ds

import com.unir.tfg.gastroarcea.data.ds.ClientSupabase.supabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.exception.AuthWeakPasswordException
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.exceptions.RestException
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * DataSource de autenticación: Supabase Auth.
 */
class AuthDS {
    /**
     * Login a partir del mail y contraseña
     */
    suspend fun login(pEmail: String, pPassword: String): Boolean {
        try {
            supabaseClient.auth.signInWith(Email) {
                email = pEmail
                password = pPassword
            }
            return true
        } catch (e: RestException) {
            println("Error de autenticación: ${e.message}")
            return false
        } catch (e2: Exception) {
            println("Error, el servidor de autenticacion no responde: ${e2.message}")
            return false
        }

    }

    /**
     * Devuelve el id del usuario autenticado o null si no hay usuario autenticado
     */
    suspend fun getCurrentUser(): String? {
        try {
            return supabaseClient.auth.currentUserOrNull()?.id
        } catch (e: IllegalStateException) {
            println("No hay ningún usuario autenticado: ${e.message}")
            return null
        }
    }


    /**
     * Cierra la sesion del usuario actual
     */
    suspend fun logout(): Boolean {
        try {
            supabaseClient.auth.signOut()
            return true
        } catch (e: RestException) {
            println("Error al cerrar sesion: ${e.message}")
            return false
        } catch (e2: Exception) {
            println("Error al cerrar sesion. El servidor de autenticacion no responde: ${e2.message}")
            return false
        }

    }

    /**
     * Registra un usuario con el email y contraseña. Establece el nombre de usuario.
     */
    suspend fun registrar(pEmail: String, pPassword: String, pName: String): Boolean {
        try {
            supabaseClient.auth.signUpWith(Email) {
                email = pEmail
                password = pPassword
                data = buildJsonObject {
                    put("display_name", pName)
                }
            }
            return true
        } catch (e: RestException) {
            println("Error en el registro: ${e.message}")
            return false
        } catch (e2: Exception) {
            println("Error el servidor de autenticacion no responde: ${e2.message}")
            return false
        } catch (e3: AuthWeakPasswordException) {
            println("Error la contraseña es demasiado debil: ${e3.reasons.joinToString(separator = ", ")}")
            return false
        }
    }
}