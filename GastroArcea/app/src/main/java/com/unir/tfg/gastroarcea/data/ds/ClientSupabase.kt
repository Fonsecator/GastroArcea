package com.unir.tfg.gastroarcea.data.ds

import com.unir.tfg.gastroarcea.BuildConfig
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.serializer.KotlinXSerializer
import io.github.jan.supabase.storage.Storage
import kotlinx.serialization.json.Json
import kotlin.time.Duration.Companion.seconds

/**
 * Inicializa Supabase: base de datos, autorización y storage.
 */
object ClientSupabase {
    public val supabaseClient = createSupabaseClient(
        supabaseUrl = BuildConfig.SUPABASE_URL,
        supabaseKey = BuildConfig.SUPABASE_KEY,
    ) {
        requestTimeout = 60.seconds

        defaultSerializer = KotlinXSerializer(
            Json {
                ignoreUnknownKeys = true
            }
        )

        install(Auth)
        //Consultas a la bbdd
        install(Postgrest)
        //Almacenar imagenes
        install(Storage)
    }

}