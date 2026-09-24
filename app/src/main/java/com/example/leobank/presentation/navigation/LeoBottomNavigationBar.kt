package com.example.leobank.presentation.navigation

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.leobank.ui.theme.DarkAccentPurple
import com.example.leobank.ui.theme.DarkTextSecondary

@Composable
fun LeoBottomNavigationBar(
    currentRoute: Screens?,
    onItemClick: (BottomNavItem) -> Unit
) {
    NavigationBar(
        containerColor = Color.Black,
        tonalElevation = 8.dp
    ) {
        bottomNavItems.forEach { item ->
            val selected = currentRoute == item.route
            
            NavigationBarItem(
                selected = selected,
                onClick = { onItemClick(item) },
                icon = {
                    when (val icon = item.icon) {
                        is ImageVector -> Icon(
                            imageVector = icon,
                            contentDescription = stringResource(item.titleRes)
                        )
                    }
                },
                label = {
                    Text(
                        text = stringResource(item.titleRes),
                        fontSize = 10.sp
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = DarkAccentPurple,
                    selectedTextColor = DarkAccentPurple,
                    unselectedIconColor = DarkTextSecondary,
                    unselectedTextColor = DarkTextSecondary,
                    indicatorColor = Color.Transparent
                )
            )
        }
    }
}
