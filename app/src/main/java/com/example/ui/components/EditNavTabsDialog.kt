package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.AppTab

fun getTabIcon(tab: AppTab): ImageVector {
  return when (tab) {
    AppTab.HOME -> Icons.Default.Home
    AppTab.TRANSACTIONS -> Icons.Default.ReceiptLong
    AppTab.BUDGETS -> Icons.Default.PieChart
    AppTab.ACCOUNTS -> Icons.Default.AccountBalanceWallet
    AppTab.GOALS -> Icons.Default.Flag
    AppTab.SUMMARY -> Icons.Default.Analytics
    AppTab.CALENDAR -> Icons.Default.CalendarMonth
    AppTab.SUBSCRIPTIONS -> Icons.Default.Subscriptions
    AppTab.SCHEDULED -> Icons.Default.EventRepeat
    AppTab.LOANS -> Icons.Default.Handshake
    AppTab.MORE -> Icons.Default.MoreHoriz
  }
}

@Composable
fun EditNavTabsDialog(
  activeTabs: List<AppTab>,
  onDismiss: () -> Unit,
  onSave: (List<AppTab>) -> Unit
) {
  var selectedTabs by remember { mutableStateOf(activeTabs.toSet()) }

  val allAvailableTabs = listOf(
    AppTab.HOME,
    AppTab.TRANSACTIONS,
    AppTab.BUDGETS,
    AppTab.ACCOUNTS,
    AppTab.GOALS,
    AppTab.SUMMARY,
    AppTab.CALENDAR,
    AppTab.SUBSCRIPTIONS,
    AppTab.SCHEDULED,
    AppTab.LOANS,
    AppTab.MORE
  )

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Column {
        Text(
          text = "Edit Navigation Tabs",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = "Choose 3 to 5 tabs to display on your bottom navigation bar.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    },
    text = {
      LazyColumn(
        modifier = Modifier
          .fillMaxWidth()
          .height(350.dp)
      ) {
        items(allAvailableTabs) { tab ->
          val isChecked = selectedTabs.contains(tab)
          val isMore = tab == AppTab.MORE

          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 4.dp)
              .clickable(enabled = !isMore) {
                if (isChecked) {
                  if (selectedTabs.size > 3) {
                    selectedTabs = selectedTabs - tab
                  }
                } else {
                  if (selectedTabs.size < 5) {
                    selectedTabs = selectedTabs + tab
                  }
                }
              },
            shape = RoundedCornerShape(12.dp),
            color = if (isChecked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = getTabIcon(tab),
                  contentDescription = tab.title,
                  tint = if (isChecked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                  Text(
                    text = tab.title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                  )
                  if (isMore) {
                    Text(
                      text = "Always included",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.primary
                    )
                  }
                }
              }

              Checkbox(
                checked = isChecked || isMore,
                onCheckedChange = { checked ->
                  if (!isMore) {
                    if (checked && selectedTabs.size < 5) {
                      selectedTabs = selectedTabs + tab
                    } else if (!checked && selectedTabs.size > 3) {
                      selectedTabs = selectedTabs - tab
                    }
                  }
                },
                enabled = !isMore
              )
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(
        onClick = {
          // Maintain logical order
          val ordered = allAvailableTabs.filter { selectedTabs.contains(it) || it == AppTab.MORE }
          onSave(ordered)
          onDismiss()
        }
      ) {
        Text("Save (${selectedTabs.size}/5)", fontWeight = FontWeight.Bold)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel")
      }
    }
  )
}
