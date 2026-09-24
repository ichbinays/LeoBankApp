package com.example.leobank.presentation.screens.main

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.leobank.presentation.navigation.LeoBottomNavigationBar
import com.example.leobank.presentation.navigation.Screens
import com.example.leobank.presentation.navigation.bottomNavItems
import com.example.leobank.presentation.screens.home.HomeScreen

@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val currentRoute = bottomNavItems.find { item ->
        currentDestination?.hierarchy?.any { it.hasRoute(item.route::class) } == true
    }?.route

    Scaffold(
        bottomBar = {
            LeoBottomNavigationBar(
                currentRoute = currentRoute,
                onItemClick = { item ->
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screens.HomeScreen,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<Screens.HomeScreen> {
                HomeScreen()
            }
            composable<Screens.SavingsScreen> {
                // Placeholder
            }
            composable<Screens.InvestScreen> {
                // Placeholder
            }
            composable<Screens.CashbackScreen> {
                // Placeholder
            }
            composable<Screens.MenuScreen> {
                // Placeholder
            }
        }
    }
}
