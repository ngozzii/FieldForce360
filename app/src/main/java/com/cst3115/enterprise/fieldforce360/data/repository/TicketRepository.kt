package com.cst3115.enterprise.fieldforce360.data.repository

import com.cst3115.enterprise.fieldforce360.data.local.TicketDao
import com.cst3115.enterprise.fieldforce360.data.local.TicketEntity
import com.cst3115.enterprise.fieldforce360.data.model.Ticket

class TicketRepository(
    private val ticketDao: TicketDao,
) {

    suspend fun getTickets(): List<Ticket> {
        return ticketDao.getAllTickets().map { it.toTicket() }
    }

    suspend fun getTicket(id: Int): Ticket? {
        return ticketDao.getTicketById(id)?.toTicket()
    }

    suspend fun updateTicketStatus(id: Int, status: String) {
        ticketDao.updateTicketStatus(id, status)
    }

    suspend fun addSampleTickets() {
        val samples = listOf(
            Ticket(
                id = 1,
                title = "HVAC filter replacement",
                description = "Replace MERV-13 filters in the main air handler.",
                location = "Building A — Mechanical room",
                latitude = 43.6532,
                longitude = -79.3832,
                priority = "Medium",
                status = "Open",
            ),
            Ticket(
                id = 2,
                title = "Emergency exit lighting test",
                description = "Monthly test of battery-backed exit signs on floor 2.",
                location = "Building B — Floor 2 east wing",
                latitude = 43.6540,
                longitude = -79.3845,
                priority = "High",
                status = "In progress",
            ),
            Ticket(
                id = 3,
                title = "Parking lot pothole patch",
                description = "Temporary cold patch in visitor lot section C until paving crew arrives.",
                location = "Visitor parking — Section C",
                latitude = 43.6525,
                longitude = -79.3820,
                priority = "Low",
                status = "Open",
            ),
        )
        ticketDao.insertAll(samples.map { it.toEntity() })
    }
}

private fun TicketEntity.toTicket(): Ticket = Ticket(
    id = id,
    title = title,
    description = description,
    location = location,
    latitude = latitude,
    longitude = longitude,
    priority = priority,
    status = status,
    isSynced = isSynced,
)

private fun Ticket.toEntity(): TicketEntity = TicketEntity(
    id = id,
    title = title,
    description = description,
    location = location,
    latitude = latitude,
    longitude = longitude,
    priority = priority,
    status = status,
    isSynced = isSynced,
)
