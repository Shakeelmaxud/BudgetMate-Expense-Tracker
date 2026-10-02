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
import androidx.compose.material.icons.filled.DashboardCustomize
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
  onCustomizeHomeScreen: () -> Unit = {},
  onExportCsv: () -> Unit = {},
  onOpenSettings: () -> Unit = {},
  onResetHomeLayout: () -> Unit = {},
  searchQuery: String,
  onSearchQueryChange: (String) -> Unit
) {
  var isSearchExpanded by remember { mutableStateOf(false) }
  var showOptionsMenu by remember { mutableStateOf(false) }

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
    AppTab.MORE -> "More Options"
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
          Text(
            text = screenTitle,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.onSurface
          )
        },
        actions = {
          // Search button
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

          // 3-Dot Overflow Menu on the right corner (only on Home screen as requested)
          if (currentTab == AppTab.HOME) {
            Box {
              IconButton(
                onClick = { showOptionsMenu = true },
                modifier = Modifier.testTag("home_three_dots_menu_button")
              ) {
                Icon(
                  imageVector = Icons.Default.MoreVert,
                  contentDescription = "More Options",
                  tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }

              DropdownMenu(
                expanded = showOptionsMenu,
                onDismissRequest = { showOptionsMenu = false },
                modifier = Modifier.testTag("topbar_dropdown_menu")
              ) {
                DropdownMenuItem(
                  text = { Text("Customize Home Screen") },
                  leadingIcon = {
                    Icon(
                      imageVector = Icons.Default.DashboardCustomize,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary
                    )
                  },
                  onClick = {
                    showOptionsMenu = false
                    onCustomizeHomeScreen()
                  },
                  modifier = Modifier.testTag("menu_item_customize_home")
                )

                DropdownMenuItem(
                  text = { Text("Export to CSV") },
                  leadingIcon = {
                    Icon(
                      imageVector = Icons.Default.FileDownload,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary
                    )
                  },
                  onClick = {
                    showOptionsMenu = false
                    onExportCsv()
                  },
                  modifier = Modifier.testTag("menu_item_export_csv")
                )

                DropdownMenuItem(
                  text = { Text("Manage Categories") },
                  leadingIcon = {
                    Icon(
                      imageVector = Icons.Default.Category,
                      contentDescription = null
                    )
                  },
                  onClick = {
                    showOptionsMenu = false
                    onManageCategories()
                  },
                  modifier = Modifier.testTag("menu_item_manage_categories")
                )

                DropdownMenuItem(
                  text = { Text("Settings") },
                  leadingIcon = {
                    Icon(
                      imageVector = Icons.Default.Settings,
                      contentDescription = null
                    )
                  },
                  onClick = {
                    showOptionsMenu = false
                    onOpenSettings()
                  },
                  modifier = Modifier.testTag("menu_item_settings")
                )

                DropdownMenuItem(
                  text = { Text("Reset Home Layout") },
                  leadingIcon = {
                    Icon(
                      imageVector = Icons.Default.Refresh,
                      contentDescription = null
                    )
                  },
                  onClick = {
                    showOptionsMenu = false
                    onResetHomeLayout()
                  },
                  modifier = Modifier.testTag("menu_item_reset_home_layout")
                )
              }
            }
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.surface
        )
      )
    }
  }
}
