package com.igniteapp.ignite.data.repository
import com.igniteapp.ignite.BuildConfig
import com.igniteapp.ignite.data.model.Skill
import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.json.Json

class SkillRepository(private val httpClient: HttpClient) {
    suspend fun getSkills(): List<Skill> {
        return try {
            val response = httpClient.get("${BuildConfig.SUPABASE_URL}/rest/v1/skills_master?select=*&order=name.asc") {
                headers {
                    append("apikey", BuildConfig.SUPABASE_ANON_KEY)
                }
            }
            Json.decodeFromString(response.bodyAsText())
        } catch (e: Exception) {
            println("Skill fetch error: ${e.message}")
            emptyList()
        }
    }
}