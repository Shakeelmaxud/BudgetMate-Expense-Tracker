package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.Brightness7
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.ThemeMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CashewTopBar(
  currentTab: AppTab,
  themeMode: ThemeMode,
  onToggleTheme: () -> Unit,
  onManageCategories: () -> Unit = {},
  searchQuery: String,
  onSearchQueryChange: (String) -> Unit
) {
  var isSearchExpanded by remember { mutableStateOf(false) }

  val screenTitle = when (currentTab) {
    AppTab.HOME -> "BudgetMate"
    AppTab.TRANSACTIONS -> "Activity"
    AppTab.BUDGETS -> "Budgets"
    AppTab.ACCOUNTS -> "Accounts"
    AppTab.GOALS -> "Goals"
    AppTab.SUMMARY -> "Summary"
    AppTab.CALENDAR -> "Calendar"
    AppTab.SUBSCRIPTIONS -> "Subscriptions"
    AppTab.SCHEDULED -> "Scheduled"
    AppTab.LOANS -> "Loans"
    AppTab.MORE -> "More"
  }

  Surface(
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 2.dp
  ) {
    if (isSearchExpanded && (currentTab == AppTab.HOME || currentTab == AppTab.TRANSACTIONS)) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        TextField(
          value = searchQuery,
          onValueChange = onSearchQueryChange,
          modifier = Modifier
            .weight(1f)
            .testTag("search_text_field"),
          placeholder = { Text("Search transactions, notes...") },
          leadingIcon = {
            Icon(Icons.Default.Search, contentDescription = "Search Icon")
          },
          trailingIcon = {
            if (searchQuery.isNotEmpty()) {
              IconButton(
                onClick = { onSearchQueryChange("") },
                modifier = Modifier.testTag("clear_search_button")
              ) {
                Icon(Icons.Default.Close, contentDescription = "Clear search")
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(24.dp),
          colors = TextFieldDefaults.colors(
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
          )
        )

        Spacer(modifier = Modifier.width(8.dp))

        IconButton(
          onClick = {
            isSearchExpanded = false
            onSearchQueryChange("")
          },
          modifier = Modifier.testTag("close_search_button")
        ) {
          Icon(Icons.Default.Close, contentDescription = "Close search")
        }
      }
    } else {
      TopAppBar(
        title = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.Eco,
                contentDescription = "Cashew Logo",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = screenTitle,
              fontWeight = FontWeight.Bold,
              fontSize = 20.sp,
              color = MaterialTheme.colorScheme.onSurface
            )
          }
        },
        actions = {
          if (currentTab == AppTab.HOME || currentTab == AppTab.TRANSACTIONS) {
            IconButton(
              onClick = { isSearchExpanded = true },
              modifier = Modifier.testTag("search_button")
            ) {
              Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search transactions",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }

          // Manage Expense & Income Types
          IconButton(
            onClick = onManageCategories,
            modifier = Modifier.testTag("manage_categories_button")
          ) {
            Icon(
              imageVector = Icons.Default.Category,
              contentDescription = "Manage Types & Categories",
              tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }

          // Dark / Light / System Mode Toggle
          IconButton(
            onClick = onToggleTheme,
            modifier = Modifier.testTag("theme_toggle_button")
          ) {
            val (icon, desc) = when (themeMode) {
              ThemeMode.SYSTEM -> Icons.Default.BrightnessAuto to "System theme mode (click to toggle)"
              ThemeMode.DARK -> Icons.Default.Brightness4 to "Dark theme mode (click to toggle)"
              ThemeMode.LIGHT -> Icons.Default.Brightness7 to "Light theme mode (click to toggle)"
            }
            Icon(
              imageVector = icon,
              contentDescription = desc,
              tint = MaterialTheme.colorScheme.primary
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.surface
        )
      )
    }
  }
}
