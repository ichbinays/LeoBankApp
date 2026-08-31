package com.example.leobank.presentation.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.leobank.R
import com.example.leobank.presentation.screens.onboarding.OnboardingScreen

@Composable
fun LeoBankApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    
    // Get the current route, defaulting to onboarding
    val currentRoute = navBackStackEntry?.destination?.route ?: AppDestinations.ONBOARDING.route

    // Check if the current destination should show the navigation bar
    val currentDestination = AppDestinations.entries.find { it.route == currentRoute }
    val showNavBar = currentDestination?.showInNavBar ?: false

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        if (showNavBar) {
            NavigationSuiteScaffold(
                navigationSuiteItems = {
                    AppDestinations.entries.filter { it.showInNavBar }.forEach { item ->
                        item(
                            icon = {
                                Icon(
                                    painterResource(item.icon),
                                    contentDescription = item.label,
                                )
                            },
                            label = { Text(item.label) },
                            selected = currentRoute == item.route,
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
            ) {
                Scaffold { innerPadding ->
                    AppNavHost(
                        navController = navController,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        } else {
            // Full screen content without Navigation bar (e.g., Onboarding)
            AppNavHost(
                navController = navController,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = AppDestinations.ONBOARDING.route,
        modifier = modifier
    ) {
        composable(AppDestinations.ONBOARDING.route) {
            OnboardingScreen(onFinish = {
                navController.navigate(AppDestinations.HOME.route) {
                    popUpTo(AppDestinations.ONBOARDING.route) { inclusive = true }
                }
            })
        }
        composable(AppDestinations.HOME.route) {
            GreetingScreen("Home")
        }
        composable(AppDestinations.FAVORITES.route) {
            GreetingScreen("Favorites")
        }
        composable(AppDestinations.PROFILE.route) {
            GreetingScreen("Profile")
        }
    }
}

@Composable
fun GreetingScreen(name: String) {
    Text(text = "Hello $name!")
}

enum class AppDestinations(
    val label: String,
    val icon: Int,
    val route: String,
    val showInNavBar: Boolean = true
) {
    ONBOARDING("Onboarding", R.drawable.ic_launcher_foreground, "onboarding", false),
    HOME("Home", R.drawable.ic_home, "home"),
    FAVORITES("Favorites", R.drawable.ic_favorite, "favorites"),
    PROFILE("Profile", R.drawable.ic_account_box, "profile"),
}
