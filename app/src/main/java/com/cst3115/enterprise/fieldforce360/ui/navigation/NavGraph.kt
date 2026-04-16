package com.cst3115.enterprise.fieldforce360.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.cst3115.enterprise.fieldforce360.ui.screens.DashboardScreen
import com.cst3115.enterprise.fieldforce360.ui.screens.SettingsScreen
import com.cst3115.enterprise.fieldforce360.ui.screens.TicketDetailScreen
import com.cst3115.enterprise.fieldforce360.ui.screens.TicketListScreen
import com.cst3115.enterprise.fieldforce360.ui.screens.WebViewScreen

/**
 * Root navigation graph: single [NavHost] wiring all destinations and shared navigation callbacks.
 */
@Composable
fun NavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = NavRoutes.Dashboard.route,
        modifier = modifier,
    ) {
        composable(NavRoutes.Dashboard.route) {
            DashboardScreen(
                onNavigateToTickets = {
                    navController.navigateToTopLevel(NavRoutes.Tickets.route)
                },
            )
        }
        composable(NavRoutes.Tickets.route) {
            TicketListScreen(
                onOpenTicketDetail = { ticketId ->
                    navController.navigate(NavRoutes.TicketDetail.createRoute(ticketId))
                },
            )
        }
        composable(
            route = NavRoutes.TicketDetail.route,
            arguments = listOf(
                navArgument(NavRoutes.TicketDetail.ARG_TICKET_ID) { type = NavType.StringType },
            ),
        ) { entry ->
            val ticketId = entry.arguments?.getString(NavRoutes.TicketDetail.ARG_TICKET_ID).orEmpty()
            TicketDetailScreen(
                ticketId = ticketId,
                onNavigateBack = { navController.popBackStack() },
                onViewManual = { navController.navigate(NavRoutes.WebView.route) },
            )
        }
        composable(NavRoutes.WebView.route) {
            WebViewScreen(
                onNavigateBack = { navController.popBackStack() },
            )
        }
        composable(NavRoutes.Settings.route) {
            SettingsScreen()
        }
    }
}
