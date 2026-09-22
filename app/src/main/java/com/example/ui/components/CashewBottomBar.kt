package com.example.ui.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Subscriptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.AppTab

fun getTabIcons(tab: AppTab): Pair<ImageVector, ImageVector> {
  return when (tab) {
    AppTab.HOME -> Pair(Icons.Filled.Home, Icons.Outlined.Home)
    AppTab.TRANSACTIONS -> Pair(Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong)
    AppTab.BUDGETS -> Pair(Icons.Filled.PieChart, Icons.Outlined.PieChart)
    AppTab.ACCOUNTS -> Pair(Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet)
    AppTab.GOALS -> Pair(Icons.Filled.Flag, Icons.Outlined.Flag)
    AppTab.SUMMARY -> Pair(Icons.Filled.Analytics, Icons.Outlined.Analytics)
    AppTab.CALENDAR -> Pair(Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth)
    AppTab.SUBSCRIPTIONS -> Pair(Icons.Filled.Subscriptions, Icons.Outlined.Subscriptions)
    AppTab.SCHEDULED -> Pair(Icons.Filled.EventRepeat, Icons.Outlined.EventRepeat)
    AppTab.LOANS -> Pair(Icons.Filled.Handshake, Icons.Outlined.Handshake)
    AppTab.MORE -> Pair(Icons.Filled.MoreHoriz, Icons.Outlined.MoreHoriz)
  }
}

@Composable
fun CashewBottomBar(
  currentTab: AppTab,
  activeTabs: List<AppTab>,
  onTabSelected: (AppTab) -> Unit
) {
  NavigationBar(
    modifier = Modifier
      .windowInsetsPadding(WindowInsets.navigationBars)
      .testTag("cashew_bottom_nav"),
    containerColor = MaterialTheme.colorScheme.surface,
    contentColor = MaterialTheme.colorScheme.onSurface
  ) {
    activeTabs.forEach { tab ->
      val isSelected = currentTab == tab
      val (selectedIcon, unselectedIcon) = getTabIcons(tab)

      NavigationBarItem(
        selected = isSelected,
        onClick = { onTabSelected(tab) },
        icon = {
          Icon(
            imageVector = if (isSelected) selectedIcon else unselectedIcon,
            contentDescription = tab.title
          )
        },
        label = {
          Text(
            text = tab.title,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
          )
        },
        modifier = Modifier.testTag("nav_tab_${tab.id}"),
        colors = NavigationBarItemDefaults.colors(
          selectedIconColor = MaterialTheme.colorScheme.primary,
          selectedTextColor = MaterialTheme.colorScheme.primary,
          indicatorColor = MaterialTheme.colorScheme.primaryContainer,
          unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
          unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
      )
    }
  }
}
