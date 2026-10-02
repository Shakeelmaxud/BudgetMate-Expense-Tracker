package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DashboardCustomize
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.HomeScreenConfig

@Composable
fun CustomizeHomeScreenDialog(
  currentConfig: HomeScreenConfig,
  onDismiss: () -> Unit,
  onSaveConfig: (HomeScreenConfig) -> Unit,
  onResetToDefault: () -> Unit
) {
  var showNetWorth by remember(currentConfig) { mutableStateOf(currentConfig.showNetWorth) }
  var showAccounts by remember(currentConfig) { mutableStateOf(currentConfig.showAccounts) }
  var showSpendingGraph by remember(currentConfig) { mutableStateOf(currentConfig.showSpendingGraph) }
  var showIncomeExpenseStats by remember(currentConfig) { mutableStateOf(currentConfig.showIncomeExpenseStats) }
  var showBudgets by remember(currentConfig) { mutableStateOf(currentConfig.showBudgets) }
  var showRecentActivity by remember(currentConfig) { mutableStateOf(currentConfig.showRecentActivity) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
      ) {
        Box(
          modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.DashboardCustomize,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
          Text(
            text = "Edit Home Screen",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
          )
          Text(
            text = "Show or hide sections & widgets",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        // Specifically requested by user: Spending Trend Curve Chart
        CustomizeSectionItem(
          icon = Icons.Default.ShowChart,
          title = "Spending Trend Curve Chart",
          description = "Live cumulative balance curve and income/expense trend line",
          isChecked = showSpendingGraph,
          testTag = "toggle_spending_graph",
          onCheckedChange = { showSpendingGraph = it }
        )

        // Net Worth Card
        CustomizeSectionItem(
          icon = Icons.Default.AutoGraph,
          title = "Net Worth Overview Card",
          description = "All-time balance total, status badge & summary shortcut",
          isChecked = showNetWorth,
          testTag = "toggle_net_worth",
          onCheckedChange = { showNetWorth = it }
        )

        // Accounts Carousel
        CustomizeSectionItem(
          icon = Icons.Default.AccountBalanceWallet,
          title = "Wallets & Accounts Carousel",
          description = "Quick swipeable cards of your Cash, Bank & Wallets",
          isChecked = showAccounts,
          testTag = "toggle_accounts",
          onCheckedChange = { showAccounts = it }
        )

        // Quick Stats
        CustomizeSectionItem(
          icon = Icons.Default.PieChart,
          title = "Income & Expense Quick Stats",
          description = "Compact monthly income vs expense comparison badge",
          isChecked = showIncomeExpenseStats,
          testTag = "toggle_income_expense_stats",
          onCheckedChange = { showIncomeExpenseStats = it }
        )

        // Budgets Widget
        CustomizeSectionItem(
          icon = Icons.Default.PieChart,
          title = "Budgets Overview Widget",
          description = "Monthly spending budget limits and progress indicators",
          isChecked = showBudgets,
          testTag = "toggle_budgets",
          onCheckedChange = { showBudgets = it }
        )

        // Recent Activity
        CustomizeSectionItem(
          icon = Icons.Default.History,
          title = "Recent Transactions Activity",
          description = "Last logged transactions with category badges",
          isChecked = showRecentActivity,
          testTag = "toggle_recent_activity",
          onCheckedChange = { showRecentActivity = it }
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Reset to default button
        TextButton(
          onClick = {
            showNetWorth = true
            showAccounts = true
            showSpendingGraph = true
            showIncomeExpenseStats = true
            showBudgets = true
            showRecentActivity = true
            onResetToDefault()
          },
          modifier = Modifier
            .fillMaxWidth()
            .testTag("reset_home_layout_button")
        ) {
          Icon(
            imageVector = Icons.Default.Refresh,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.primary
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Reset All Sections to Visible",
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSaveConfig(
            HomeScreenConfig(
              showNetWorth = showNetWorth,
              showAccounts = showAccounts,
              showSpendingGraph = showSpendingGraph,
              showIncomeExpenseStats = showIncomeExpenseStats,
              showBudgets = showBudgets,
              showRecentActivity = showRecentActivity
            )
          )
          onDismiss()
        },
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.testTag("save_home_layout_button")
      ) {
        Icon(
          imageVector = Icons.Default.Check,
          contentDescription = null,
          modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text("Done")
      }
    },
    dismissButton = {
      OutlinedButton(
        onClick = onDismiss,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.testTag("cancel_home_layout_button")
      ) {
        Text("Cancel")
      }
    },
    shape = RoundedCornerShape(24.dp)
  )
}

@Composable
private fun CustomizeSectionItem(
  icon: ImageVector,
  title: String,
  description: String,
  isChecked: Boolean,
  testTag: String,
  onCheckedChange: (Boolean) -> Unit
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(
      containerColor = if (isChecked) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
      } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
      }
    )
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(36.dp)
          .clip(CircleShape)
          .background(
            if (isChecked) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
          ),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = if (isChecked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(20.dp)
        )
      }

      Spacer(modifier = Modifier.width(12.dp))

      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          fontWeight = FontWeight.SemiBold,
          fontSize = 14.sp,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = description,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          fontSize = 11.sp,
          lineHeight = 14.sp
        )
      }

      Spacer(modifier = Modifier.width(8.dp))

      Switch(
        checked = isChecked,
        onCheckedChange = onCheckedChange,
        modifier = Modifier.testTag(testTag)
      )
    }
  }
}
