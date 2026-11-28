package com.example.leobank.presentation.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.leobank.ui.theme.LeoBankTheme
import com.example.leobank.ui.theme.LeoTheme

@Composable
fun LeoBottomNavigationBar(
    currentRoute: Screens?,
    onItemClick: (BottomNavItem) -> Unit
) {
    val barShape = RoundedCornerShape(64.dp)
    val navBarColor = LeoTheme.colors.navBar
    val activeColor = LeoTheme.colors.navBarActiveIcon
    val inactiveColor = LeoTheme.colors.navBarInactiveIcon

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp)
            .padding(bottom = 16.dp)
            .height(64.dp)
            .shadow(
                elevation = 16.dp,
                shape = barShape,
                ambientColor = Color.Black.copy(alpha = 0.2f),
                spotColor = Color.Black.copy(alpha = 0.2f)
            )
            .clip(barShape)
            .background(navBarColor, shape = barShape)
            .border(
                width = 1.dp,
                color = if (LeoTheme.colors.isDark) Color.White.copy(alpha = 0.12f) else Color(0xFFE5E5EA),
                shape = barShape
            )
            .padding(horizontal = 4.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            bottomNavItems.forEach { item ->
                val isSelected = currentRoute == item.route
                val itemShape = RoundedCornerShape(50.dp)

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(itemShape)
                        .background(
                            if (isSelected) {
                                if (LeoTheme.colors.isDark) Color.White.copy(alpha = 0.1f) else Color.Black.copy(alpha = 0.06f)
                            } else Color.Transparent
                        )
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) {
                            onItemClick(item)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        when (val icon = item.icon) {
                            is ImageVector -> Icon(
                                imageVector = icon,
                                contentDescription = stringResource(item.titleRes),
                                tint = if (isSelected) activeColor else inactiveColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(1.dp))

                        Text(
                            text = stringResource(item.titleRes),
                            color = if (isSelected) activeColor else inactiveColor,
                            fontSize = 10.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun LeoBottomNavigationBarPreview() {
    LeoBankTheme {
        LeoBottomNavigationBar(
            currentRoute = Screens.HomeScreen,
            onItemClick = {}
        )
    }
}
