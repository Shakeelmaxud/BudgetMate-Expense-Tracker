package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AccountEntity
import com.example.ui.components.AddAccountDialog
import com.example.ui.components.CategoryIconHelper
import com.example.ui.theme.ExpenseRed

@Composable
fun AccountsScreen(
  accounts: List<AccountEntity>,
  onAddAccount: (name: String, balance: Double, type: String, colorHex: Long) -> Unit,
  onDeleteAccount: (AccountEntity) -> Unit,
  onResetAllData: () -> Unit,
  onAccountClick: (AccountEntity) -> Unit = {}
) {
  var showAddDialog by remember { mutableStateOf(false) }
  var accountToDelete by remember { mutableStateOf<AccountEntity?>(null) }
  var showResetConfirmationDialog by remember { mutableStateOf(false) }

  val totalBalance = accounts.sumOf { it.balance }

  Scaffold(
    floatingActionButton = {
      FloatingActionButton(
        onClick = { showAddDialog = true },
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier.testTag("fab_add_account")
      ) {
        Icon(Icons.Default.Add, contentDescription = "Add Account")
      }
    },
    containerColor = MaterialTheme.colorScheme.background
  ) { paddingValues ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues),
      contentPadding = PaddingValues(bottom = 80.dp)
    ) {
      // 1. Total Net Worth Card
      item {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .testTag("accounts_total_card"),
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
          ),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
          Column(modifier = Modifier.padding(20.dp)) {
            Text(
              text = "Total Net Worth",
              fontSize = 13.sp,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = CategoryIconHelper.formatCurrency(totalBalance),
              fontSize = 32.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = "${accounts.size} Active accounts & wallets",
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }

      // Accounts List Header
      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Wallets & Accounts",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurface
          )

          TextButton(
            onClick = { showResetConfirmationDialog = true },
            modifier = Modifier.testTag("reset_all_data_button")
          ) {
            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(4.dp))
            Text("Reset to Zero", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
          }
        }
      }

      if (accounts.isEmpty()) {
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(40.dp),
            contentAlignment = Alignment.Center
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Box(
                modifier = Modifier
                  .size(64.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  Icons.Default.AccountBalanceWallet,
                  contentDescription = null,
                  modifier = Modifier.size(32.dp),
                  tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
              Spacer(modifier = Modifier.height(16.dp))
              Text(
                text = "No accounts or wallets",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "Tap the + button to add an account or wallet",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
      } else {
        items(accounts, key = { it.id }) { account ->
          val accountColor = Color(account.colorHex)
          val icon = when (account.accountType.lowercase()) {
            "cash" -> Icons.Default.Wallet
            "bank" -> Icons.Default.AccountBalance
            "savings" -> Icons.Default.Savings
            "credit" -> Icons.Default.CreditCard
            else -> Icons.Default.AccountBalance
          }

          Card(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 6.dp)
              .clickable { onAccountClick(account) }
              .testTag("account_card_${account.id}"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(46.dp)
                  .clip(CircleShape)
                  .background(accountColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = icon,
                  contentDescription = null,
                  tint = accountColor,
                  modifier = Modifier.size(24.dp)
                )
              }

              Spacer(modifier = Modifier.width(14.dp))

              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = account.name,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 16.sp,
                  color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = "${account.accountType} • Tap to view transactions",
                  fontSize = 12.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }

              Text(
                text = CategoryIconHelper.formatCurrency(account.balance),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurface
              )

              Spacer(modifier = Modifier.width(8.dp))

              // Delete button is ALWAYS visible for EVERY account!
              IconButton(
                onClick = { accountToDelete = account },
                modifier = Modifier.testTag("delete_account_${account.id}")
              ) {
                Icon(
                  Icons.Default.DeleteOutline,
                  contentDescription = "Delete Account ${account.name}",
                  tint = ExpenseRed
                )
              }
            }
          }
        }
      }
    }

    // Delete Account Confirmation Dialog
    accountToDelete?.let { account ->
      AlertDialog(
        onDismissRequest = { accountToDelete = null },
        title = { Text("Delete Account", fontWeight = FontWeight.Bold) },
        text = {
          Text("Are you sure you want to delete \"${account.name}\"? Any transactions associated with this account will also be removed.")
        },
        confirmButton = {
          Button(
            onClick = {
              onDeleteAccount(account)
              accountToDelete = null
            },
            colors = ButtonDefaults.buttonColors(containerColor = ExpenseRed),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.testTag("confirm_delete_account_button")
          ) {
            Text("Delete")
          }
        },
        dismissButton = {
          TextButton(
            onClick = { accountToDelete = null },
            modifier = Modifier.testTag("cancel_delete_account_button")
          ) {
            Text("Cancel")
          }
        }
      )
    }

    // Reset All Data Confirmation Dialog
    if (showResetConfirmationDialog) {
      AlertDialog(
        onDismissRequest = { showResetConfirmationDialog = false },
        title = { Text("Reset to Zero", fontWeight = FontWeight.Bold) },
        text = {
          Text("This will clear all transactions, budgets, goals, and accounts, leaving a single clean wallet with $0.00 balance. Are you sure?")
        },
        confirmButton = {
          Button(
            onClick = {
              onResetAllData()
              showResetConfirmationDialog = false
            },
            colors = ButtonDefaults.buttonColors(containerColor = ExpenseRed),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.testTag("confirm_reset_all_data_button")
          ) {
            Text("Reset Everything")
          }
        },
        dismissButton = {
          TextButton(onClick = { showResetConfirmationDialog = false }) {
            Text("Cancel")
          }
        }
      )
    }

    if (showAddDialog) {
      AddAccountDialog(
        onDismiss = { showAddDialog = false },
        onSave = { name, balance, type, colorHex ->
          onAddAccount(name, balance, type, colorHex)
          showAddDialog = false
        }
      )
    }
  }
}
