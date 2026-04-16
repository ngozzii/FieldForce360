package com.cst3115.enterprise.fieldforce360.data.repository

import com.cst3115.enterprise.fieldforce360.data.local.TicketEntity
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TicketSyncBehaviorTest {

    // Verifies sample tickets inserted by the repository are flagged as not yet synced.
    @Test
    fun `sample tickets from addSampleTickets have isSynced false`() = runTest {
        val dao = FakeTicketDao()
        val repository = TicketRepository(dao)

        repository.addSampleTickets()

        val tickets = repository.getTickets()
        assertTrue(tickets.isNotEmpty())
        assertTrue(tickets.all { !it.isSynced })
    }

    // Verifies a new row inserted without an explicit isSynced field defaults to not synced.
    @Test
    fun `inserted ticket without explicit isSynced defaults to false`() = runTest {
        val dao = FakeTicketDao()
        val repository = TicketRepository(dao)

        dao.insertTicket(
            TicketEntity(
                id = 50,
                title = "New",
                description = "D",
                location = "L",
                latitude = 1.0,
                longitude = 2.0,
                priority = "Low",
                status = "Open",
            ),
        )

        val ticket = repository.getTicket(50)
        assertNotNull(ticket)
        assertFalse(ticket!!.isSynced)
    }

    // Verifies status update (check-in path) clears isSynced so the ticket is treated as pending sync again.
    @Test
    fun `after status update isSynced becomes false`() = runTest {
        val dao = FakeTicketDao()
        val repository = TicketRepository(dao)

        dao.insertTicket(
            TicketEntity(
                id = 7,
                title = "Check-in target",
                description = "D",
                location = "L",
                latitude = 0.0,
                longitude = 0.0,
                priority = "High",
                status = "Open",
                isSynced = true,
            ),
        )
        assertTrue(repository.getTicket(7)!!.isSynced)

        repository.updateTicketStatus(7, "In Progress")

        assertFalse(repository.getTicket(7)!!.isSynced)
    }

    // Verifies markTicketAsSynced flips the flag to true and removes the ticket from the unsynced list.
    @Test
    fun `markTicketAsSynced sets isSynced to true`() = runTest {
        val dao = FakeTicketDao()

        dao.insertTicket(
            TicketEntity(
                id = 8,
                title = "Pending sync",
                description = "D",
                location = "L",
                latitude = 0.0,
                longitude = 0.0,
                priority = "Medium",
                status = "Open",
                isSynced = false,
            ),
        )
        assertTrue(dao.getUnsyncedTickets().any { it.id == 8 })

        dao.markTicketAsSynced(8)

        val entity = dao.getTicketById(8)
        assertNotNull(entity)
        assertTrue(entity!!.isSynced)
        assertTrue(dao.getUnsyncedTickets().none { it.id == 8 })
    }
}
