package com.cst3115.enterprise.fieldforce360.ui.navigation

import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController

/**
 * Switches between root tabs (Dashboard, Tickets, Settings) using the same stack policy as
 * [FieldForceBottomNavigationBar]: one copy of each top-level destination, state saved/restored.
 */
fun NavHostController.navigateToTopLevel(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
