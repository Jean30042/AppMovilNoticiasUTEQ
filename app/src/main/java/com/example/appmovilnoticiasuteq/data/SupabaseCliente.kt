package com.example.appmovilnoticiasuteq.data

import com.example.appmovilnoticiasuteq.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest

object SupabaseCliente {
    // Las credenciales vienen de local.properties (SUPABASE_URL y SUPABASE_KEY)
    // a través de BuildConfig, para no subirlas al repositorio.
    val cliente: SupabaseClient by lazy {
        createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_KEY
        ) {
            install(Postgrest)
        }
    }
}
