package com.cst3115.enterprise.fieldforce360.viewmodel

import com.cst3115.enterprise.fieldforce360.data.model.Ticket
import org.junit.Assert.assertEquals
import org.junit.Test

class TicketAnalyticsTest {

    // Verifies dashboard totals are zero when there are no tickets.
    @Test
    fun `empty ticket list yields zero total completed and in progress`() {
        val analytics = computeTicketAnalytics(emptyList())

        assertEquals(0, analytics.total)
        assertEquals(0, analytics.completed)
        assertEquals(0, analytics.inProgress)
    }

    // Verifies total size plus completed (completed or closed) and in-progress counts for a mixed-status list.
    @Test
    fun `mixed statuses produce correct total completed and in progress counts`() {
        val tickets = listOf(
            ticket(id = 1, status = "Open"),
            ticket(id = 2, status = "completed"),
            ticket(id = 3, status = "closed"),
            ticket(id = 4, status = "In Progress"),
            ticket(id = 5, status = "in progress"),
            ticket(id = 6, status = "Pending"),
        )

        val analytics = computeTicketAnalytics(tickets)

        assertEquals(6, analytics.total)
        assertEquals(2, analytics.completed)
        assertEquals(2, analytics.inProgress)
    }

    // Verifies status matching ignores case for completed, closed, and in-progress labels.
    @Test
    fun `completed closed and in progress matching is case insensitive`() {
        val tickets = listOf(
            ticket(id = 1, status = "COMPLETED"),
            ticket(id = 2, status = "Closed"),
            ticket(id = 3, status = "IN PROGRESS"),
            ticket(id = 4, status = "in progress"),
        )

        val analytics = computeTicketAnalytics(tickets)

        assertEquals(4, analytics.total)
        assertEquals(2, analytics.completed)
        assertEquals(2, analytics.inProgress)
    }

    private fun ticket(
        id: Int,
        status: String,
    ): Ticket = Ticket(
        id = id,
        title = "t",
        description = "d",
        location = "l",
        latitude = 0.0,
        longitude = 0.0,
        priority = "p",
        status = status,
    )
}
