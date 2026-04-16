package com.cst3115.enterprise.fieldforce360.ui.screens

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cst3115.enterprise.fieldforce360.data.model.Ticket
import com.cst3115.enterprise.fieldforce360.data.local.AppDatabase
import com.cst3115.enterprise.fieldforce360.data.repository.TicketRepository
import com.cst3115.enterprise.fieldforce360.viewmodel.TicketViewModel
import com.cst3115.enterprise.fieldforce360.viewmodel.TicketViewModelFactory
import com.cst3115.enterprise.fieldforce360.viewmodel.computeTicketAnalytics

@Composable
fun DashboardScreen(
    onNavigateToTickets: () -> Unit,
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
    val analytics = computeTicketAnalytics(tickets)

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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                horizontal = ScreenDefaults.HorizontalPadding,
                vertical = ScreenDefaults.VerticalPadding,
            ),
        verticalArrangement = Arrangement.spacedBy(ScreenDefaults.SectionSpacing),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ScreenHeader(
            title = "Dashboard",
            subtitle = "Ticket overview",
            showDividerBelow = true,
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(ScreenDefaults.RelatedGroupSpacing),
        ) {
            AnalyticsStatCard(
                label = "Total tickets",
                value = analytics.total,
            )
            AnalyticsStatCard(
                label = "Completed",
                value = analytics.completed,
            )
            AnalyticsStatCard(
                label = "In progress",
                value = analytics.inProgress,
            )
        }

        StatusDistributionChart(tickets = tickets)

        Spacer(modifier = Modifier.height(ScreenDefaults.ItemSpacing))

        Button(
            onClick = onNavigateToTickets,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Go to Tickets")
        }
    }
}

@Composable
private fun AnalyticsStatCard(
    label: String,
    value: Int,
) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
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
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

private data class StatusDistributionCounts(
    val open: Int,
    val inProgress: Int,
    val completed: Int,
    val other: Int,
)

private fun statusDistributionCounts(tickets: List<Ticket>): StatusDistributionCounts {
    val open = tickets.count { it.status.equals("Open", ignoreCase = true) }
    val inProgress = tickets.count { it.status.equals("In Progress", ignoreCase = true) }
    val completed = tickets.count { ticket ->
        when (ticket.status.lowercase()) {
            "completed", "closed" -> true
            else -> false
        }
    }
    val assigned = open + inProgress + completed
    val other = (tickets.size - assigned).coerceAtLeast(0)
    return StatusDistributionCounts(open, inProgress, completed, other)
}

@Composable
private fun StatusDistributionChart(tickets: List<Ticket>) {
    val counts = remember(tickets) { statusDistributionCounts(tickets) }
    val total = tickets.size.coerceAtLeast(1)

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ScreenDefaults.CardContentPadding),
            verticalArrangement = Arrangement.spacedBy(ScreenDefaults.SectionSpacing),
        ) {
            Text(
                text = "Status distribution",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            StatusDistributionBar(label = "Open", count = counts.open, total = total)
            StatusDistributionBar(label = "In progress", count = counts.inProgress, total = total)
            StatusDistributionBar(label = "Completed", count = counts.completed, total = total)
            if (counts.other > 0) {
                StatusDistributionBar(label = "Other", count = counts.other, total = total)
            }
        }
    }
}

@Composable
private fun StatusDistributionBar(
    label: String,
    count: Int,
    total: Int,
) {
    val progress = count.toFloat() / total.toFloat()
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(ScreenDefaults.ItemSpacing),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        )
    }
}
