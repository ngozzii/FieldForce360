package com.cst3115.enterprise.fieldforce360.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.cst3115.enterprise.fieldforce360.ui.navigation.FieldForceBottomNavigationBar
import com.cst3115.enterprise.fieldforce360.ui.navigation.NavGraph
import com.cst3115.enterprise.fieldforce360.ui.navigation.NavRoutes
import com.cst3115.enterprise.fieldforce360.ui.theme.FieldForce360Theme

@Composable
fun FieldForceApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = isTopLevelTabRoute(currentRoute)

    FieldForce360Theme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Scaffold(
                bottomBar = {
                    if (showBottomBar) {
                        FieldForceBottomNavigationBar(navController = navController)
                    }
                },
            ) { innerPadding ->
                NavGraph(
                    navController = navController,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                )
            }
        }
    }
}

private fun isTopLevelTabRoute(route: String?): Boolean {
    if (route == null) return false
    return route == NavRoutes.Dashboard.route ||
        route == NavRoutes.Tickets.route ||
        route == NavRoutes.Settings.route
}
