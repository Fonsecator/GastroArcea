package com.unir.tfg.gastroarcea.data

import android.R.attr.password
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.exception.AuthWeakPasswordException
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.exceptions.RestException
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

object DsSupabase {
    //Una instancia por proyecto
    //La libreria de supabase almacena el JWT y lo adjunta en cada llamada a la bbdd
    //Ojo, sin persistencia

    private val supabaseClient = createSupabaseClient(
        /*
        * TODO: quitar el supabasekey de aqui??
        *  */
        supabaseUrl = "https://ebhoflrjjhirjbrqjsyh.supabase.co",
        supabaseKey = "sb_publishable_nAPfei4quCsnWNcp1wWX0g_fhs9bcaG"
    ) {
        //Login y creación de usuarios con API HTTPS REST
        //Conectar con la cadena postgrest expone las credenciales del usuario fijo de conex.
        //(y pierdes trazabilidad)
        install(Auth)
        //Consultas a la bbdd
        install(Postgrest)
        //Almacenar imagenes
        install(Storage)
    }

    /*
    Ojo suspend: no bloquea el hilo principal-> se invoca
    dentro de un lifecycleScope, viewModelScope o LaunchedEffect
    Login a partir del mail y contraseña*/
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
            println("Error el servidor de autenticacion no responde: ${e2.message}")
            return false
        }

    }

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