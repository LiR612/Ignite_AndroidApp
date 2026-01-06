package com.igniteapp.ignite.ui.screens.volunteer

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
import com.igniteapp.ignite.navigation.volunteer.*
import com.igniteapp.ignite.state.AppState
import com.igniteapp.ignite.viewmodel.volunteer.VolunteerViewModel
import com.igniteapp.ignite.viewmodel.volunteer.VolunteerViewModelFactory

@Composable
fun VolunteerMainScreen(
    parentNavController: NavHostController,
    appState: AppState
) {
    val tabNavController = rememberNavController()
    val tabs = VolunteerTab.allTabs

    val navBackStackEntry by tabNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val hideBottomBarRoutes = listOf(
        VolunteerFilterRoute,
        VolunteerViewOrganisationsRoute,
        OrganisationDetailRoute,
        VolunteerChatRoute,
        VolunteerEditSkills,
        VolunteerEditCauses,
        VolunteerEditCommitmentAndModality,
        VolunteerEditPersonalDetails,
        VolunteerEditLocation,
        VolunteerEditAvailability,
        VolunteerViewOpportunityRoute,
        VolunteerViewOpportunityApplication
    )
    val showBottomBar = hideBottomBarRoutes.none { currentRoute?.startsWith(it) == true }

    val selectedColor = MaterialTheme.colorScheme.primary
    val unselectedColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
    val volunteerViewModel: VolunteerViewModel = viewModel(
        factory = VolunteerViewModelFactory(appState)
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
                                    popUpTo(VolunteerTab.Home.route) { inclusive = false }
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
            startDestination = VolunteerTab.Home.route,
            modifier = Modifier.padding(padding)
        ) {
            volunteerMainNavGraph(
                navController = tabNavController,
                parentNavController = parentNavController,
                appState = appState,
                volunteerViewModel = volunteerViewModel
            )
        }
    }
}