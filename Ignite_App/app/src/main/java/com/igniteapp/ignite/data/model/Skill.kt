package com.igniteapp.ignite.data.model
import kotlinx.serialization.Serializable

@Serializable
data class Skill(
    val id: String,
    val name: String,
    val category: String? = null,
    val created_at: String? = null
)