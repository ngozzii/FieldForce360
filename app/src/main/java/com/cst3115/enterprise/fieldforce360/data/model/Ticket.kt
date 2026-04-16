package com.cst3115.enterprise.fieldforce360.data.model

/**
 * Represents a facility maintenance task: work to be performed at a site, including location,
 * priority, and current workflow status.
 */
data class Ticket(
    val id: Int,
    val title: String,
    val description: String,
    val location: String,
    val latitude: Double,
    val longitude: Double,
    val priority: String,
    val status: String,
    val isSynced: Boolean = false,
)
