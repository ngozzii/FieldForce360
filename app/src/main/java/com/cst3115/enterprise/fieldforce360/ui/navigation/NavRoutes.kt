package com.cst3115.enterprise.fieldforce360.ui.navigation

import android.net.Uri

/**
 * Type-safe route definitions for the app graph. Use [route] for static destinations and
 * [TicketDetail.createRoute] when navigating with a dynamic [ticketId].
 */
sealed class NavRoutes(val route: String) {
    data object Dashboard : NavRoutes("dashboard")
    data object Tickets : NavRoutes("tickets")
    data object Settings : NavRoutes("settings")

    /** In-app browser for maintenance manuals (sample URL). */
    data object WebView : NavRoutes("webview")

    data object TicketDetail : NavRoutes("ticket_detail/{ticketId}") {
        const val ARG_TICKET_ID = "ticketId"

        fun createRoute(ticketId: String): String {
            val encoded = Uri.encode(ticketId)
            return "ticket_detail/$encoded"
        }
    }
}
