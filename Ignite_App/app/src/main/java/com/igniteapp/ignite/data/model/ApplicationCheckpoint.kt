package com.igniteapp.ignite.data.model

data class ApplicationCheckpoint(
    val label: String,
    val timestamp: String,
    val status: Boolean,
    val highlight: Boolean = false
)