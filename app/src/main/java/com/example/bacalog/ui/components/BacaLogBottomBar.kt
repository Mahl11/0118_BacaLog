package com.example.bacalog.ui.components

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.bacalog.R
import com.example.bacalog.ui.navigation.Screen
import com.example.bacalog.ui.theme.BlueBadgeSoft
import com.example.bacalog.ui.theme.NavyBrand
import com.example.bacalog.ui.theme.RoyalBlue

data class BottomNavItem(
    val titleRes: Int,
    val icon: ImageVector,
    val route: String
)

@Composable
fun BacaLogBottomBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val items = listOf(
        BottomNavItem(R.string.nav_beranda, Icons.Default.Home, Screen.Home.route),
        BottomNavItem(R.string.nav_bacaan, Icons.AutoMirrored.Filled.MenuBook, Screen.Bacaan.route),
        BottomNavItem(R.string.nav_progres, Icons.Default.Timeline, Screen.Progres.route),
        BottomNavItem(R.string.nav_profil, Icons.Default.Person, Screen.Profil.route)
    )

    val selectedColor = if (isDark) MaterialTheme.colorScheme.secondary else RoyalBlue
    val indicatorColor = if (isDark) MaterialTheme.colorScheme.primaryContainer else BlueBadgeSoft
    val unselectedColor = if (isDark) MaterialTheme.colorScheme.onSurfaceVariant else NavyBrand.copy(alpha = 0.72f)

    Column(modifier = modifier) {
        HorizontalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
        )
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp
        ) {
            items.forEach { item ->
                val isSelected = currentRoute == item.route
                NavigationBarItem(
                    selected = isSelected,
                    onClick = {
                        if (!isSelected) {
                            onNavigate(item.route)
                        }
                    },
                    icon = {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = stringResource(item.titleRes)
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(item.titleRes),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = selectedColor,
                        selectedTextColor = selectedColor,
                        indicatorColor = indicatorColor,
                        unselectedIconColor = unselectedColor,
                        unselectedTextColor = unselectedColor
                    )
                )
            }
        }
    }
}
