package com.cst3115.enterprise.fieldforce360.data.repository

import com.cst3115.enterprise.fieldforce360.data.local.TicketEntity
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

class TicketRepositoryTest {

    private lateinit var fakeDao: FakeTicketDao
    private lateinit var repository: TicketRepository

    @Before
    fun setup() {
        fakeDao = FakeTicketDao()
        repository = TicketRepository(fakeDao)
    }

    // Verifies addSampleTickets inserts three distinct sample rows with expected titles.
    @Test
    fun `addSampleTickets inserts three sample tickets`() = runTest {
        assertEquals(0, repository.getTickets().size)

        repository.addSampleTickets()

        val tickets = repository.getTickets()
        assertEquals(3, tickets.size)
        assertEquals("HVAC filter replacement", tickets.first { it.id == 1 }.title)
        assertEquals("Emergency exit lighting test", tickets.first { it.id == 2 }.title)
        assertEquals("Parking lot pothole patch", tickets.first { it.id == 3 }.title)
    }

    // Verifies getTickets reflects empty store, populated store, and empty again after clear.
    @Test
    fun `getTickets returns correct count after insert and clear`() = runTest {
        assertEquals(0, repository.getTickets().size)

        repository.addSampleTickets()
        assertEquals(3, repository.getTickets().size)

        fakeDao.clearTickets()
        assertEquals(0, repository.getTickets().size)
    }

    // Verifies updateTicketStatus persists the new status on the ticket row.
    @Test
    fun `updateTicketStatus updates status field`() = runTest {
        repository.addSampleTickets()

        repository.updateTicketStatus(1, "Completed")

        val updated = repository.getTicket(1)
        assertNotNull(updated)
        assertEquals("Completed", updated!!.status)
    }

    // Verifies updateTicketStatus clears isSynced alongside updating status.
    @Test
    fun `updateTicketStatus sets isSynced to false`() = runTest {
        fakeDao.insertTicket(
            TicketEntity(
                id = 99,
                title = "Synced task",
                description = "Was synced",
                location = "Lab",
                latitude = 0.0,
                longitude = 0.0,
                priority = "Low",
                status = "Open",
                isSynced = true,
            ),
        )

        repository.updateTicketStatus(99, "In Progress")

        val after = repository.getTicket(99)
        assertNotNull(after)
        assertEquals("In Progress", after!!.status)
        assertFalse(after.isSynced)
    }
}
