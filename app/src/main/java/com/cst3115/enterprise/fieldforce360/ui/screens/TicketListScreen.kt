package com.cst3115.enterprise.fieldforce360.ui.screens

import androidx.activity.ComponentActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cst3115.enterprise.fieldforce360.data.local.AppDatabase
import com.cst3115.enterprise.fieldforce360.data.repository.TicketRepository
import com.cst3115.enterprise.fieldforce360.viewmodel.TicketViewModel
import com.cst3115.enterprise.fieldforce360.viewmodel.TicketViewModelFactory

@Composable
fun TicketListScreen(
    onOpenTicketDetail: (String) -> Unit,
) {
    val applicationContext = LocalContext.current.applicationContext
    val activity = LocalContext.current as ComponentActivity
    val viewModel: TicketViewModel = viewModel(
        viewModelStoreOwner = activity,
        factory = remember(applicationContext) {
            TicketViewModelFactory(
                TicketRepository(AppDatabase.getInstance(applicationContext).ticketDao()),
            )
        },
    )
    val tickets by viewModel.tickets.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val lifecycle = lifecycleOwner.lifecycle
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshTickets()
            }
        }
        lifecycle.addObserver(observer)
        if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            viewModel.refreshTickets()
        }
        onDispose {
            lifecycle.removeObserver(observer)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                horizontal = ScreenDefaults.HorizontalPadding,
                vertical = ScreenDefaults.VerticalPadding,
            ),
        verticalArrangement = Arrangement.spacedBy(ScreenDefaults.RelatedGroupSpacing),
    ) {
        item {
            ScreenHeader(
                title = "Tickets",
                subtitle = "Open a ticket for details and check-in",
                showDividerBelow = true,
            )
        }
        if (isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = ScreenDefaults.SectionSpacing * 2),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(ScreenDefaults.SectionSpacing),
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = "Loading...",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else if (tickets.isEmpty()) {
            item {
                Text(
                    text = "No tickets available",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = ScreenDefaults.SectionSpacing * 2),
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            items(
                items = tickets,
                key = { it.id },
            ) { ticket ->
                OutlinedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenTicketDetail(ticket.id.toString()) },
                    colors = CardDefaults.outlinedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(ScreenDefaults.CardContentPadding),
                        verticalArrangement = Arrangement.spacedBy(ScreenDefaults.ItemSpacing),
                    ) {
                        Text(
                            text = ticket.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Priority · ${ticket.priority}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "Status · ${ticket.status}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
