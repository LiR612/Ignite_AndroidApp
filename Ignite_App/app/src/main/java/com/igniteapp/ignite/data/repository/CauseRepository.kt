package com.igniteapp.ignite.data.repository

import com.igniteapp.ignite.BuildConfig
import com.igniteapp.ignite.data.model.Cause
import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.call.*
import io.ktor.client.statement.bodyAsText

class CauseRepository(private val httpClient: HttpClient) {
    suspend fun getCauses(): List<Cause> {
        return try {
            val response = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/causes_master?select=*&order=name.asc") {
                headers {
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                }
            }
            val rawJson = response.bodyAsText()
            kotlinx.serialization.json.Json.decodeFromString(rawJson)
        } catch (e: Exception) {
            println("Cause fetch error: ${e.message}")
            emptyList()
        }
    }
}

