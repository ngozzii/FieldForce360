package com.cst3115.enterprise.fieldforce360.data.repository

import com.cst3115.enterprise.fieldforce360.data.local.TicketDao
import com.cst3115.enterprise.fieldforce360.data.local.TicketEntity

/**
 * Minimal in-memory [TicketDao] for unit tests (no Room).
 * Mirrors Room behavior used by [TicketRepository]: replace on insert, status + isSynced on update.
 */
class FakeTicketDao : TicketDao {

    private val ticketsById = LinkedHashMap<Int, TicketEntity>()

    override suspend fun getAllTickets(): List<TicketEntity> = ticketsById.values.toList()

    override suspend fun getTicketById(id: Int): TicketEntity? = ticketsById[id]

    override suspend fun getUnsyncedTickets(): List<TicketEntity> =
        ticketsById.values.filter { !it.isSynced }

    override suspend fun markTicketAsSynced(id: Int) {
        val current = ticketsById[id] ?: return
        ticketsById[id] = current.copy(isSynced = true)
    }

    override suspend fun insertTicket(ticket: TicketEntity) {
        ticketsById[ticket.id] = ticket
    }

    override suspend fun insertAll(tickets: List<TicketEntity>) {
        for (ticket in tickets) {
            ticketsById[ticket.id] = ticket
        }
    }

    override suspend fun clearTickets() {
        ticketsById.clear()
    }

    override suspend fun updateTicketStatus(id: Int, status: String) {
        val current = ticketsById[id] ?: return
        ticketsById[id] = current.copy(status = status, isSynced = false)
    }
}
