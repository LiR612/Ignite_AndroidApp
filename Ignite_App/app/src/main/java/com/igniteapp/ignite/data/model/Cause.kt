package com.igniteapp.ignite.data.model
import kotlinx.serialization.Serializable

@Serializable
data class Cause(
    val id: String,
    val name: String,
    val description: String? = null,
    val created_at: String? = null
)