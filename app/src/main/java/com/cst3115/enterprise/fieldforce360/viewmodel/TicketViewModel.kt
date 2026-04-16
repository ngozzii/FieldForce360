package com.cst3115.enterprise.fieldforce360.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.cst3115.enterprise.fieldforce360.data.model.Ticket
import com.cst3115.enterprise.fieldforce360.data.repository.TicketRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class TicketDashboardAnalytics(
    val total: Int,
    val completed: Int,
    val inProgress: Int,
)

fun computeTicketAnalytics(tickets: List<Ticket>): TicketDashboardAnalytics {
    return TicketDashboardAnalytics(
        total = tickets.size,
        completed = tickets.count { ticket ->
            when (ticket.status.lowercase()) {
                "completed", "closed" -> true
                else -> false
            }
        },
        inProgress = tickets.count { ticket ->
            ticket.status.equals("In Progress", ignoreCase = true)
        },
    )
}

class TicketViewModel(
    private val repository: TicketRepository,
) : ViewModel() {

    private val _tickets = MutableStateFlow<List<Ticket>>(emptyList())
    val tickets: StateFlow<List<Ticket>> = _tickets.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val loadMutex = Mutex()

    fun refreshTickets() {
        viewModelScope.launch {
            loadTicketsIfNeeded()
        }
    }

    private suspend fun loadTicketsIfNeeded() {
        loadMutex.withLock {
            _isLoading.value = true
            try {
                var list = repository.getTickets()
                if (list.isEmpty()) {
                    repository.addSampleTickets()
                    list = repository.getTickets()
                }
                _tickets.value = list
            } finally {
                _isLoading.value = false
            }
        }
    }
}

class TicketViewModelFactory(
    private val repository: TicketRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(TicketViewModel::class.java)) {
            "Unknown ViewModel class: ${modelClass.name}"
        }
        return TicketViewModel(repository) as T
    }
}

