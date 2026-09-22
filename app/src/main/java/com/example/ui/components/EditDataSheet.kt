package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class EditDataItem(
  val title: String,
  val subtitle: String,
  val icon: ImageVector,
  val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditDataSheet(
  sheetState: SheetState,
  onDismiss: () -> Unit,
  onOpenAccounts: () -> Unit,
  onOpenCategories: () -> Unit,
  onOpenTitles: () -> Unit,
  onOpenBudgets: () -> Unit,
  onOpenGoals: () -> Unit,
  onOpenLoans: () -> Unit
) {
  val items = listOf(
    EditDataItem(
      title = "Accounts",
      subtitle = "Add, edit, reorder & delete wallets & bank accounts",
      icon = Icons.Default.AccountBalanceWallet,
      onClick = {
        onDismiss()
        onOpenAccounts()
      }
    ),
    EditDataItem(
      title = "Categories",
      subtitle = "Manage expense and income categories with icons & colors",
      icon = Icons.Default.Category,
      onClick = {
        onDismiss()
        onOpenCategories()
      }
    ),
    EditDataItem(
      title = "Titles",
      subtitle = "Frequently used transaction titles and tags",
      icon = Icons.Default.Title,
      onClick = {
        onDismiss()
        onOpenTitles()
      }
    ),
    EditDataItem(
      title = "Budgets",
      subtitle = "Category budgets and spending limit targets",
      icon = Icons.Default.PieChart,
      onClick = {
        onDismiss()
        onOpenBudgets()
      }
    ),
    EditDataItem(
      title = "Goals",
      subtitle = "Savings targets and milestone trackers",
      icon = Icons.Default.Flag,
      onClick = {
        onDismiss()
        onOpenGoals()
      }
    ),
    EditDataItem(
      title = "Long Term Loans",
      subtitle = "Track lent and borrowed loans with contact names",
      icon = Icons.Default.Handshake,
      onClick = {
        onDismiss()
        onOpenLoans()
      }
    )
  )

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .padding(bottom = 32.dp)
    ) {
      Text(
        text = "Edit, Delete, and Reorder Data",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "Select an area to configure and manage your financial records.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      Spacer(modifier = Modifier.height(16.dp))

      items.forEach { item ->
        Surface(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { item.onClick() },
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = item.icon,
              contentDescription = item.title,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = item.title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
              )
              Text(
                text = item.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.outline,
              modifier = Modifier.size(14.dp)
            )
          }
        }
      }
    }
  }
}
