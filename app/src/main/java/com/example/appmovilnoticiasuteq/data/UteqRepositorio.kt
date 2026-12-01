package com.example.appmovilnoticiasuteq.data

import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order

/** Consultas a Supabase con el SDK de Kotlin (Postgrest). */
object UteqRepositorio {

    private const val LIMITE = 10L

    /** Últimas 10 noticias, más recientes primero. */
    suspend fun obtenerNoticias(): List<Noticia> =
        SupabaseCliente.cliente.from("noticias")
            .select(
                Columns.raw(
                    "id,titulo,categoria,fecha_publicacion,url,imagen," +
                        "color:datos_api->objCategoriaNotc->>gtColorIdentf"
                )
            ) {
                order("fecha_publicacion", Order.DESCENDING)
                limit(LIMITE)
            }
            .decodeList<Noticia>()

    /** Últimos 10 videos de resúmenes semanales, más recientes primero. */
    suspend fun obtenerVideos(): List<VideoYoutube> =
        SupabaseCliente.cliente.from("videos_youtube")
            .select(Columns.list("id", "titulo", "fecha_publicacion", "url", "imagen")) {
                order("fecha_publicacion", Order.DESCENDING)
                limit(LIMITE)
            }
            .decodeList<VideoYoutube>()

    /** Últimas 10 revistas, ordenadas por año y mes descendente. */
    suspend fun obtenerRevistas(): List<Revista> =
        SupabaseCliente.cliente.from("revistas")
            .select(Columns.list("id", "titulo", "anio", "mes", "url", "imagen")) {
                order("anio", Order.DESCENDING)
                order("mes", Order.DESCENDING)
                limit(LIMITE)
            }
            .decodeList<Revista>()
}
