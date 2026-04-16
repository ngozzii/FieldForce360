package com.cst3115.enterprise.fieldforce360.viewmodel

import com.cst3115.enterprise.fieldforce360.data.local.TicketEntity
import com.cst3115.enterprise.fieldforce360.data.repository.FakeTicketDao
import com.cst3115.enterprise.fieldforce360.data.repository.TicketRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.MainDispatcherRule
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TicketViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(testDispatcher)

    private fun createViewModel(dao: FakeTicketDao = FakeTicketDao()): TicketViewModel {
        val repository = TicketRepository(dao)
        return TicketViewModel(repository)
    }

    // Verifies refreshTickets pulls the current rows from the repository into tickets and clears loading.
    @Test
    fun `refreshTickets loads tickets when database is not empty`() = runTest(testDispatcher) {
        val dao = FakeTicketDao()
        val viewModel = createViewModel(dao)

        dao.insertTicket(sampleEntity(id = 42, title = "Pump inspection"))

        viewModel.refreshTickets()

        assertEquals(1, viewModel.tickets.value.size)
        assertEquals(42, viewModel.tickets.value.single().id)
        assertEquals("Pump inspection", viewModel.tickets.value.single().title)
        assertFalse(viewModel.isLoading.value)
    }

    // Verifies the tickets StateFlow emits initial empty list then updated id lists after each refresh.
    @Test
    fun `tickets StateFlow emits values on each refresh`() = runTest(testDispatcher) {
        val dao = FakeTicketDao()
        val viewModel = createViewModel(dao)

        val emissions = mutableListOf<List<Int>>()
        val collectJob = launch {
            viewModel.tickets.collect { tickets ->
                emissions.add(tickets.map { it.id })
            }
        }
        yield()

        assertEquals(listOf(emptyList()), emissions)

        dao.insertTicket(sampleEntity(id = 1, title = "A"))
        viewModel.refreshTickets()
        yield()

        dao.insertTicket(sampleEntity(id = 2, title = "B"))
        viewModel.refreshTickets()
        yield()

        collectJob.cancel()

        assertEquals(
            listOf(emptyList(), listOf(1), listOf(1, 2)),
            emissions,
        )
    }

    // Verifies an empty store triggers seeding of the three sample tickets on refresh.
    @Test
    fun `refreshTickets adds sample tickets when database is empty`() = runTest(testDispatcher) {
        val dao = FakeTicketDao()
        val viewModel = createViewModel(dao)

        assertTrue(viewModel.tickets.value.isEmpty())

        viewModel.refreshTickets()

        assertEquals(3, viewModel.tickets.value.size)
        assertEquals(
            setOf(1, 2, 3),
            viewModel.tickets.value.map { it.id }.toSet(),
        )
        assertEquals("HVAC filter replacement", viewModel.tickets.value.first { it.id == 1 }.title)
        assertFalse(viewModel.isLoading.value)
    }

    // Verifies a second refresh replaces the in-memory ticket list with a new collection instance.
    @Test
    fun `tickets StateFlow updates after refresh with different data`() = runTest(testDispatcher) {
        val dao = FakeTicketDao()
        val viewModel = createViewModel(dao)

        viewModel.refreshTickets()
        val firstSnapshot = viewModel.tickets.value
        assertEquals(3, firstSnapshot.size)

        dao.clearTickets()
        dao.insertTicket(sampleEntity(id = 7, title = "Only one"))
        viewModel.refreshTickets()

        assertEquals(1, viewModel.tickets.value.size)
        assertEquals(7, viewModel.tickets.value.single().id)
        assertNotSame(firstSnapshot, viewModel.tickets.value)
    }

    private fun sampleEntity(
        id: Int,
        title: String,
        isSynced: Boolean = false,
    ): TicketEntity = TicketEntity(
        id = id,
        title = title,
        description = "Description",
        location = "Location",
        latitude = 0.0,
        longitude = 0.0,
        priority = "Medium",
        status = "Open",
        isSynced = isSynced,
    )
}
