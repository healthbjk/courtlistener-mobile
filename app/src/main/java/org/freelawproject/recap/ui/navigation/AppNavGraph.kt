package org.freelawproject.recap.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.serialization.Serializable
import org.freelawproject.recap.ui.browser.BrowserScreen
import org.freelawproject.recap.ui.history.HistoryScreen
import org.freelawproject.recap.ui.settings.SettingsScreen
import org.freelawproject.recap.ui.theme.RecapTheme

@Serializable object BrowserRoute
@Serializable object HistoryRoute
@Serializable object SettingsRoute

data class NavItem(
    val label: String,
    val icon: ImageVector,
    val route: Any
)

val navItems = listOf(
    NavItem("Browse", Icons.Default.Language, BrowserRoute),
    NavItem("History", Icons.Default.History, HistoryRoute),
    NavItem("Settings", Icons.Default.Settings, SettingsRoute),
)

@Composable
fun RecapApp() {
    RecapTheme {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination

        Scaffold(
            bottomBar = {
                NavigationBar {
                    navItems.forEach { item ->
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            selected = currentDestination?.hasRoute(item.route::class) == true,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = BrowserRoute,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable<BrowserRoute> { BrowserScreen() }
                composable<HistoryRoute> { HistoryScreen() }
                composable<SettingsRoute> { SettingsScreen() }
            }
        }
    }
}
