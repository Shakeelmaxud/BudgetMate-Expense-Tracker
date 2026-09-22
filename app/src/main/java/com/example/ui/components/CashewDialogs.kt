package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AccountEntity
import com.example.data.model.CategoryEntity
import com.example.data.model.TransactionEntity
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.TransferBlue

@Composable
fun AddAccountDialog(
  onDismiss: () -> Unit,
  onSave: (name: String, balance: Double, type: String, colorHex: Long) -> Unit
) {
  var name by remember { mutableStateOf("") }
  var balanceText by remember { mutableStateOf("") }
  var selectedType by remember { mutableStateOf("Bank") }
  val accountTypes = listOf("Cash", "Bank", "Savings", "Credit")

  val typeColors = mapOf(
    "Cash" to 0xFF10B981L,
    "Bank" to 0xFF00796BL,
    "Savings" to 0xFFF59E0BL,
    "Credit" to 0xFF8B5CF6L
  )

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Add New Account", fontWeight = FontWeight.Bold) },
    text = {
      Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("Account Name") },
          placeholder = { Text("e.g. Daily Checking") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("account_name_input"),
          shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
          value = balanceText,
          onValueChange = { balanceText = it },
          label = { Text("Current Balance") },
          prefix = { Text("$ ") },
          placeholder = { Text("0.00") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("account_balance_input"),
          shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text("Account Type", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        Spacer(modifier = Modifier.height(6.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          accountTypes.forEach { type ->
            FilterChip(
              selected = selectedType == type,
              onClick = { selectedType = type },
              label = { Text(type, fontSize = 12.sp) },
              modifier = Modifier.testTag("chip_account_type_$type")
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val balance = balanceText.toDoubleOrNull() ?: 0.0
          if (name.isNotBlank()) {
            onSave(name.trim(), balance, selectedType, typeColors[selectedType] ?: 0xFF00796BL)
          }
        },
        modifier = Modifier.testTag("confirm_add_account_button"),
        shape = RoundedCornerShape(10.dp)
      ) {
        Text("Create")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, modifier = Modifier.testTag("cancel_add_account_button")) {
        Text("Cancel")
      }
    }
  )
}

@Composable
fun AddBudgetDialog(
  categories: List<CategoryEntity>,
  onDismiss: () -> Unit,
  onSave: (name: String, limit: Double, categoryId: Long?, period: String) -> Unit
) {
  var name by remember { mutableStateOf("") }
  var limitText by remember { mutableStateOf("") }
  var selectedCategoryId by remember { mutableStateOf<Long?>(null) }
  var period by remember { mutableStateOf("MONTHLY") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Create Budget", fontWeight = FontWeight.Bold) },
    text = {
      Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("Budget Name") },
          placeholder = { Text("e.g. Dining Out Budget") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("budget_name_input"),
          shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
          value = limitText,
          onValueChange = { limitText = it },
          label = { Text("Limit Amount") },
          prefix = { Text("$ ") },
          placeholder = { Text("500.00") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("budget_limit_input"),
          shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text("Link to Category (optional)", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        Spacer(modifier = Modifier.height(6.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          FilterChip(
            selected = selectedCategoryId == null,
            onClick = { selectedCategoryId = null },
            label = { Text("All Spending", fontSize = 12.sp) }
          )

          categories.filter { !it.isIncome }.take(3).forEach { cat ->
            FilterChip(
              selected = selectedCategoryId == cat.id,
              onClick = { selectedCategoryId = cat.id },
              label = { Text(cat.name, fontSize = 12.sp) }
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val limit = limitText.toDoubleOrNull()
          if (name.isNotBlank() && limit != null && limit > 0) {
            onSave(name.trim(), limit, selectedCategoryId, period)
          }
        },
        modifier = Modifier.testTag("confirm_add_budget_button"),
        shape = RoundedCornerShape(10.dp)
      ) {
        Text("Save")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, modifier = Modifier.testTag("cancel_add_budget_button")) {
        Text("Cancel")
      }
    }
  )
}

@Composable
fun AddGoalDialog(
  onDismiss: () -> Unit,
  onSave: (name: String, target: Double, initial: Double, colorHex: Long) -> Unit
) {
  var name by remember { mutableStateOf("") }
  var targetText by remember { mutableStateOf("") }
  var initialText by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("New Savings Goal", fontWeight = FontWeight.Bold) },
    text = {
      Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("Goal Name") },
          placeholder = { Text("e.g. New Electric Car") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("goal_name_input"),
          shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
          value = targetText,
          onValueChange = { targetText = it },
          label = { Text("Target Amount") },
          prefix = { Text("$ ") },
          placeholder = { Text("5000.00") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("goal_target_input"),
          shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
          value = initialText,
          onValueChange = { initialText = it },
          label = { Text("Initial Saved (optional)") },
          prefix = { Text("$ ") },
          placeholder = { Text("0.00") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("goal_initial_input"),
          shape = RoundedCornerShape(12.dp)
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val target = targetText.toDoubleOrNull()
          val initial = initialText.toDoubleOrNull() ?: 0.0
          if (name.isNotBlank() && target != null && target > 0) {
            onSave(name.trim(), target, initial, 0xFF00796BL)
          }
        },
        modifier = Modifier.testTag("confirm_add_goal_button"),
        shape = RoundedCornerShape(10.dp)
      ) {
        Text("Create Goal")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, modifier = Modifier.testTag("cancel_add_goal_button")) {
        Text("Cancel")
      }
    }
  )
}

@Composable
fun ContributeGoalDialog(
  goalName: String,
  accounts: List<AccountEntity>,
  onDismiss: () -> Unit,
  onContribute: (amount: Double, accountId: Long) -> Unit
) {
  var amountText by remember { mutableStateOf("") }
  var selectedAccountId by remember(accounts) {
    mutableLongStateOf(accounts.firstOrNull()?.id ?: 1L)
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Add Funds to $goalName", fontWeight = FontWeight.Bold) },
    text = {
      Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
          value = amountText,
          onValueChange = { amountText = it },
          label = { Text("Contribution Amount") },
          prefix = { Text("$ ") },
          placeholder = { Text("100.00") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("contribute_amount_input"),
          shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text("Deduct from Account", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        Spacer(modifier = Modifier.height(6.dp))

        accounts.forEach { account ->
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { selectedAccountId = account.id }
              .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(if (selectedAccountId == account.id) MaterialTheme.colorScheme.primary else Color.Gray)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "${account.name} (${CategoryIconHelper.formatCurrency(account.balance)})",
              fontSize = 14.sp,
              fontWeight = if (selectedAccountId == account.id) FontWeight.Bold else FontWeight.Normal
            )
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val amount = amountText.toDoubleOrNull()
          if (amount != null && amount > 0) {
            onContribute(amount, selectedAccountId)
          }
        },
        modifier = Modifier.testTag("confirm_contribute_button"),
        shape = RoundedCornerShape(10.dp)
      ) {
        Text("Contribute")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss, modifier = Modifier.testTag("cancel_contribute_button")) {
        Text("Cancel")
      }
    }
  )
}

@Composable
fun TransactionDetailDialog(
  transaction: TransactionEntity,
  category: CategoryEntity?,
  account: AccountEntity?,
  toAccount: AccountEntity?,
  onDismiss: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit
) {
  val typeColor = when (transaction.type) {
    "EXPENSE" -> ExpenseRed
    "INCOME" -> IncomeGreen
    else -> TransferBlue
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(transaction.title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(
          text = if (transaction.type == "EXPENSE") "-${CategoryIconHelper.formatCurrency(transaction.amount)}"
          else "+${CategoryIconHelper.formatCurrency(transaction.amount)}",
          fontWeight = FontWeight.Bold,
          color = typeColor,
          fontSize = 18.sp
        )
      }
    },
    text = {
      Column(modifier = Modifier.fillMaxWidth()) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text("Type", color = MaterialTheme.colorScheme.onSurfaceVariant)
          Text(transaction.type, fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (transaction.type != "TRANSFER" && category != null) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text("Category", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(category.name, fontWeight = FontWeight.SemiBold)
          }
          Spacer(modifier = Modifier.height(8.dp))
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(if (transaction.type == "TRANSFER") "From" else "Account", color = MaterialTheme.colorScheme.onSurfaceVariant)
          Text(account?.name ?: "Unknown Account", fontWeight = FontWeight.SemiBold)
        }

        if (transaction.type == "TRANSFER" && toAccount != null) {
          Spacer(modifier = Modifier.height(8.dp))
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text("To", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(toAccount.name, fontWeight = FontWeight.SemiBold)
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text("Date & Time", color = MaterialTheme.colorScheme.onSurfaceVariant)
          Text(
            "${CategoryIconHelper.formatDateGroup(transaction.timestamp)} at ${CategoryIconHelper.formatTime(transaction.timestamp)}",
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp
          )
        }

        if (transaction.note.isNotBlank()) {
          Spacer(modifier = Modifier.height(12.dp))
          Text("Note", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
          Text(transaction.note, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onDismiss()
          onEdit()
        },
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.testTag("edit_tx_button")
      ) {
        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("Edit")
      }
    },
    dismissButton = {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        OutlinedButton(
          onClick = onDelete,
          colors = ButtonDefaults.outlinedButtonColors(contentColor = ExpenseRed),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.testTag("delete_tx_button")
        ) {
          Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Delete")
        }
        TextButton(onClick = onDismiss) {
          Text("Close")
        }
      }
    }
  )
}
