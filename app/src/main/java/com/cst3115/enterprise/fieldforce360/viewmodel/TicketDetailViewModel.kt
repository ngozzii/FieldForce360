package com.cst3115.enterprise.fieldforce360.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.cst3115.enterprise.fieldforce360.data.model.Ticket
import com.cst3115.enterprise.fieldforce360.data.repository.TicketRepository
import com.cst3115.enterprise.fieldforce360.work.TicketSyncWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TicketDetailUiState(
    val isLoading: Boolean = true,
    val ticket: Ticket? = null,
)

class TicketDetailViewModel(
    application: Application,
    private val ticketId: Int,
    private val repository: TicketRepository,
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(TicketDetailUiState())
    val uiState: StateFlow<TicketDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val ticket = repository.getTicket(ticketId)
            _uiState.value = TicketDetailUiState(isLoading = false, ticket = ticket)
        }
    }

    fun applySuccessfulCheckIn() {
        viewModelScope.launch {
            repository.updateTicketStatus(ticketId, "In Progress")
            _uiState.value = TicketDetailUiState(
                isLoading = false,
                ticket = repository.getTicket(ticketId),
            )
            val context = getApplication<Application>().applicationContext
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val request = OneTimeWorkRequestBuilder<TicketSyncWorker>()
                .setConstraints(constraints)
                .build()
            WorkManager.getInstance(context).enqueue(request)
        }
    }
}

class TicketDetailViewModelFactory(
    private val application: Application,
    private val ticketId: Int,
    private val repository: TicketRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(TicketDetailViewModel::class.java)) {
            "Unknown ViewModel class: ${modelClass.name}"
        }
        return TicketDetailViewModel(application, ticketId, repository) as T
    }
}
