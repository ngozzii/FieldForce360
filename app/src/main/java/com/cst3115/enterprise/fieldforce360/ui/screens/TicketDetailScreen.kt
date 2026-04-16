package com.cst3115.enterprise.fieldforce360.ui.screens

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cst3115.enterprise.fieldforce360.data.local.AppDatabase
import com.cst3115.enterprise.fieldforce360.data.repository.TicketRepository
import com.cst3115.enterprise.fieldforce360.utils.LocationHelper
import com.cst3115.enterprise.fieldforce360.utils.calculateDistance
import com.cst3115.enterprise.fieldforce360.viewmodel.TicketDetailViewModel
import com.cst3115.enterprise.fieldforce360.viewmodel.TicketDetailViewModelFactory

@Composable
fun TicketDetailScreen(
    ticketId: String,
    onNavigateBack: () -> Unit,
    onViewManual: () -> Unit,
) {
    val parsedId = remember(ticketId) {
        Uri.decode(ticketId).toIntOrNull()
    }

    if (parsedId == null) {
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
            Text(
                text = "Invalid ticket id",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Check the link or return to the ticket list.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
            )
            OutlinedButton(onClick = onNavigateBack, modifier = Modifier.fillMaxWidth()) {
                Text("Back")
            }
        }
        return
    }

    val applicationContext = LocalContext.current.applicationContext
    val application = applicationContext as Application
    val viewModel: TicketDetailViewModel = viewModel(
        key = parsedId.toString(),
        factory = remember(parsedId, applicationContext) {
            TicketDetailViewModelFactory(
                application = application,
                ticketId = parsedId,
                TicketRepository(AppDatabase.getInstance(applicationContext).ticketDao()),
            )
        },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = ScreenDefaults.HorizontalPadding,
                vertical = ScreenDefaults.VerticalPadding,
            ),
        verticalArrangement = Arrangement.spacedBy(ScreenDefaults.SectionSpacing),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ScreenHeader(
            title = "Ticket detail",
            subtitle = "Work order information",
            showDividerBelow = true,
        )

        when {
            uiState.isLoading -> {
                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.outlinedCardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = ScreenDefaults.CardContentPadding,
                                vertical = ScreenDefaults.SectionSpacing * 2,
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(ScreenDefaults.SectionSpacing),
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(48.dp),
                            strokeWidth = 4.dp,
                        )
                        Text(
                            text = "Loading...",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
            uiState.ticket == null -> {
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
                            text = "Ticket not found.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Start,
                        )
                        OutlinedButton(onClick = onNavigateBack, modifier = Modifier.fillMaxWidth()) {
                            Text("Back")
                        }
                    }
                }
            }
            else -> {
                val ticket = checkNotNull(uiState.ticket)
                val context = LocalContext.current
                var checkInFeedback by remember(ticket.id) { mutableStateOf<String?>(null) }
                val alreadyCheckedIn = ticket.status.equals("In Progress", ignoreCase = true)

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(ScreenDefaults.SectionSpacing),
                    horizontalAlignment = Alignment.Start,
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
                            verticalArrangement = Arrangement.spacedBy(ScreenDefaults.SectionSpacing),
                            horizontalAlignment = Alignment.Start,
                        ) {
                            Text(
                                text = ticket.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            DetailSection(label = "Description", value = ticket.description)
                            DetailSection(label = "Location", value = ticket.location)
                            DetailSection(label = "Priority", value = ticket.priority)
                            DetailSection(label = "Status", value = ticket.status)

                            FilledTonalButton(
                                onClick = onViewManual,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("View Manual")
                            }

                            if (alreadyCheckedIn) {
                                Text(
                                    text = "Already checked in.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }

                            Button(
                                onClick = {
                                    val fineGranted =
                                        ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                        ) == PackageManager.PERMISSION_GRANTED
                                    if (!fineGranted) {
                                        checkInFeedback = "Location permission is required to check in."
                                        return@Button
                                    }
                                    checkInFeedback = "Getting location…"
                                    LocationHelper.getCurrentLocation(
                                        context = context,
                                        onLocationReceived = { lat, lng ->
                                            val meters = calculateDistance(
                                                lat,
                                                lng,
                                                ticket.latitude,
                                                ticket.longitude,
                                            )
                                            if (meters <= 100) {
                                                checkInFeedback = "Check-in successful."
                                                viewModel.applySuccessfulCheckIn()
                                            } else {
                                                checkInFeedback = "You are not at the location."
                                            }
                                        },
                                        onUnavailable = {
                                            checkInFeedback = "Unable to get current location."
                                        },
                                    )
                                },
                                enabled = !alreadyCheckedIn,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text("Check In")
                            }
                            checkInFeedback?.let { message ->
                                Text(
                                    text = message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = when (message) {
                                        "Check-in successful." -> MaterialTheme.colorScheme.primary
                                        "You are not at the location." -> MaterialTheme.colorScheme.error
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                    OutlinedButton(onClick = onNavigateBack, modifier = Modifier.fillMaxWidth()) {
                        Text("Back")
                    }
                }
            }
        }

        OutlinedCard(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.outlinedCardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
        ) {
            TicketDetailLocationSection(
                modifier = Modifier.padding(ScreenDefaults.CardContentPadding),
            )
        }
    }
}

@Composable
private fun TicketDetailLocationSection(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val permission = Manifest.permission.ACCESS_FINE_LOCATION

    var permissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED,
        )
    }
    var permissionDenied by remember { mutableStateOf(false) }
    var lastLocationText by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        permissionGranted = granted
        if (!granted) {
            permissionDenied = true
        }
    }

    LaunchedEffect(Unit) {
        if (!permissionGranted) {
            permissionLauncher.launch(permission)
        }
    }

    LaunchedEffect(permissionGranted) {
        if (!permissionGranted) {
            lastLocationText = null
            return@LaunchedEffect
        }
        LocationHelper.getCurrentLocation(
            context = context,
            onLocationReceived = { lat, lng ->
                lastLocationText = "Lat $lat, Lng $lng"
            },
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(ScreenDefaults.ItemSpacing),
        horizontalAlignment = Alignment.Start,
    ) {
        Text(
            text = "Device location",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        when {
            permissionDenied -> {
                Text(
                    text = "Location permission denied.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            !permissionGranted -> {
                Text(
                    text = "Requesting location permission…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            lastLocationText == null -> {
                Text(
                    text = "Getting current location…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            else -> {
                Text(
                    text = checkNotNull(lastLocationText),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun DetailSection(
    label: String,
    value: String,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(ScreenDefaults.ItemSpacing),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
