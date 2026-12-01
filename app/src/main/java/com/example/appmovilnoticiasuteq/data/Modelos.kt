package com.example.appmovilnoticiasuteq.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Fila de la tabla `noticias`. `color` sale de datos_api->objCategoriaNotc->>gtColorIdentf */
@Serializable
data class Noticia(
    val id: Long,
    val titulo: String? = null,
    val categoria: String? = null,
    @SerialName("fecha_publicacion") val fechaPublicacion: String? = null,
    val url: String? = null,
    val imagen: String? = null,
    val color: String? = null
)

/** Fila de la tabla `videos_youtube` */
@Serializable
data class VideoYoutube(
    val id: Long,
    val titulo: String? = null,
    @SerialName("fecha_publicacion") val fechaPublicacion: String? = null,
    val url: String? = null,
    val imagen: String? = null
)

/** Fila de la tabla `revistas` */
@Serializable
data class Revista(
    val id: Long,
    val titulo: String? = null,
    val anio: Int? = null,
    val mes: Int? = null,
    val url: String? = null,
    val imagen: String? = null
)
