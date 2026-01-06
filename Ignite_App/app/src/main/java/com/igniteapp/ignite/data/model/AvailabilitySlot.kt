package com.igniteapp.ignite.data.model

@kotlinx.serialization.Serializable
data class AvailabilitySlot(
    val day_of_week: String,
    val start_time: String,
    val end_time: String
)
