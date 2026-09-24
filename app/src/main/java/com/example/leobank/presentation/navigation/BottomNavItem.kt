package com.example.leobank.presentation.navigation

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Menu
import com.example.leobank.R

sealed class BottomNavItem(
    val route: Screens,
    val titleRes: Int,
    val icon: Any // Can be ImageVector or Int (drawable res)
) {
    object Home : BottomNavItem(
        route = Screens.HomeScreen,
        titleRes = R.string.nav_home,
        icon = Icons.Default.Home
    )

    object Savings : BottomNavItem(
        route = Screens.SavingsScreen,
        titleRes = R.string.nav_savings,
        icon = Icons.Default.AccountBalanceWallet
    )

    object Invest : BottomNavItem(
        route = Screens.InvestScreen,
        titleRes = R.string.nav_invest,
        icon = Icons.Default.ShowChart
    )

    object Cashback : BottomNavItem(
        route = Screens.CashbackScreen,
        titleRes = R.string.nav_cashback,
        icon = Icons.Default.ReceiptLong
    )

    object Menu : BottomNavItem(
        route = Screens.MenuScreen,
        titleRes = R.string.nav_menu,
        icon = Icons.Default.Menu
    )
}

val bottomNavItems = listOf(
    BottomNavItem.Home,
    BottomNavItem.Savings,
    BottomNavItem.Invest,
    BottomNavItem.Cashback,
    BottomNavItem.Menu
)
