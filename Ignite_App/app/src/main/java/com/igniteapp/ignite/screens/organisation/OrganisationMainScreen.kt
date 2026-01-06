package com.igniteapp.ignite.screens.organisation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.igniteapp.ignite.navigation.organisation.*
import com.igniteapp.ignite.state.AppState
import com.igniteapp.ignite.viewmodel.organisation.OrganisationViewModel
import com.igniteapp.ignite.viewmodel.organisation.OrganisationViewModelFactory

@Composable
fun OrganisationMainScreen(
    parentNavController: NavHostController,
    appState: AppState
) {
    val tabNavController = rememberNavController()
    val tabs = OrganisationTab.allTabs

    val navBackStackEntry by tabNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val hideBottomBarRoutes = listOf(
        OrganisationChatRoute,
        OrganisationAddOpportunity,
        OrganisationViewOpportunityRoute,
        OrganisationViewVolunteerProfileRoute ,
        OrganisationViewOpportunityApplicationRoute,
    )
    val showBottomBar = hideBottomBarRoutes.none { currentRoute?.startsWith(it) == true }

    val selectedColor = MaterialTheme.colorScheme.primary
    val unselectedColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
    val organisationViewModel: OrganisationViewModel = viewModel(
        factory = OrganisationViewModelFactory(appState)
    )

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    containerColor = MaterialTheme.colorScheme.background,
                    tonalElevation = 0.dp
                ) {
                    tabs.forEach { tab ->
                        val isSelected = currentRoute == tab.route
                        NavigationBarItem(
                            icon = {
                                tab.icon(isSelected, if (isSelected) selectedColor else unselectedColor)
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp)
                                )
                            },
                            selected = isSelected,
                            onClick = {
                                tabNavController.navigate(tab.route) {
                                    popUpTo(OrganisationTab.Home.route) { inclusive = false }
                                    launchSingleTop = true
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = selectedColor,
                                unselectedIconColor = unselectedColor,
                                selectedTextColor = selectedColor,
                                unselectedTextColor = unselectedColor,
                                indicatorColor = Color.Transparent
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = tabNavController,
            startDestination = OrganisationTab.Home.route,
            modifier = Modifier.padding(padding)
        ) {
            organisationMainNavGraph(
                navController = tabNavController,
                parentNavController = parentNavController,
                appState = appState,
                organisationViewModel = organisationViewModel
            )
        }
    }
}