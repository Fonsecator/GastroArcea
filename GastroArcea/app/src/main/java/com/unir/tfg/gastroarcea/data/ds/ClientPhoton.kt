package com.unir.tfg.gastroarcea.data.ds

import com.unir.tfg.gastroarcea.data.SugerenciaUbicacionDO
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.collections.mapNotNull

/**
 * Libreria de georeferenciación con autocompletado.
 */
object ClientPhoton {

    private const val BASE_URL = "https://photon.komoot.io/api/"

    private val httpClient = HttpClient {
        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                }
            )
        }
    }

    /**
     * Busca sugerencias con la API de Photon (OpenStreetMap).
     * query: ubicación a consultar.
     * limite: número máximo de sugerencias.
     * latBase: latitud del centro de la búsqueda para priorizar resultados (defecto: cerca de Madrid).
     * lonBase: longitud del centro de la búsqueda para priorizar resultados (defecto: cerca de Madrid).
     * Devuelve una lista de SugerenciaUbicacionDO.
     */
    suspend fun buscarDirecciones(
        pQuery: String,
        pLimite: Int = 4,
        pLatBase: Double = 40.4168,
        pLonBase: Double = -3.7038
    ): List<SugerenciaUbicacionDO> {
        if (pQuery.trim().length < 3) return emptyList()

        return try {
            val respuesta: PhotonRespDTO = httpClient.get(BASE_URL) {
                header("User-Agent", "GastroArcea-TFG-UNIR/1.0")
                parameter("q", pQuery.trim())
                parameter("limit", pLimite)
                parameter("lat", pLatBase)
                parameter("lon", pLonBase)
            }.body()

            respuesta.sugerencias.mapNotNull { sugerencia ->
                val coordenadas = sugerencia.georeferencia.coordenadas
                if (coordenadas.size < 2) return@mapNotNull null

                val longitud = coordenadas[0]
                val latitud = coordenadas[1]

                val propiedades = sugerencia.propiedades

                val numero = propiedades.housenumber ?: Regex("""\b(\d+[a-zA-Z]?)\b""").find(pQuery.trim())?.value
                val calle = listOfNotNull(propiedades.street, numero)
                    .joinToString(" ")
                    .ifBlank { null }

                val titulo = propiedades.name
                    ?: calle
                    ?: propiedades.city
                    ?: return@mapNotNull null

                val detalles = listOfNotNull(
                    if (propiedades.name != null) calle else null,
                    propiedades.postcode,
                    propiedades.city ?: propiedades.town ?: propiedades.village,
                    propiedades.country
                ).distinct().joinToString(", ")

                val direccionCompleta = if (detalles.isNotBlank()) {
                    "$titulo, $detalles"
                } else {
                    titulo
                }

                SugerenciaUbicacionDO(
                    titulo = titulo,
                    subtitulo = detalles,
                    direccionCompleta = direccionCompleta,
                    latitud = latitud,
                    longitud = longitud
                )
            }.distinctBy { it.direccionCompleta }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}

/**
 * Respuesta de la consulta a Photon:lista
 */
@Serializable
private data class PhotonRespDTO(
    @SerialName("features")
    val sugerencias: List<PhotonSugerenciaDTO> = emptyList()
)

/**
 * Respuesta de la consulta a Photon: elemento (coordenadas + datos auxiliares)
 */
@Serializable
private data class PhotonSugerenciaDTO(
    @SerialName("geometry")
    val georeferencia: PhotonGeorefDTO,
    @SerialName("properties")
    val propiedades: PhotonPropDTO
)

/**
 * Respuesta de la consulta a Photon:coordenadas de un elemento
 */
@Serializable
private data class PhotonGeorefDTO(
    @SerialName("coordinates")
    val coordenadas: List<Double> = emptyList()
)

/**
 * Respuesta de la consulta a Photon: datos auxiliares de un elemento
 */
@Serializable
private data class PhotonPropDTO(
    val name: String? = null,
    val street: String? = null,
    val housenumber: String? = null,
    val postcode: String? = null,
    val city: String? = null,
    val town: String? = null,
    val village: String? = null,
    val country: String? = null
)