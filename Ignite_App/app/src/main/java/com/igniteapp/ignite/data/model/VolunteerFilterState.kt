package com.igniteapp.ignite.data.model

data class VolunteerFilterState(
    val skills: List<String>,
    val causes: List<String>,
    val commitment: String,
    val mode: String,
)