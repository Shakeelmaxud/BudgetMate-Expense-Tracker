package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AccountEntity
import com.example.data.model.CategoryEntity
import com.example.data.model.ScheduledEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduledScreen(
  scheduledList: List<ScheduledEntity>,
  accounts: List<AccountEntity>,
  categories: List<CategoryEntity>,
  currencySymbol: String,
  onBack: () -> Unit,
  onAddScheduled: (title: String, amount: Double, type: String, dueDate: Long, accountId: Long, categoryId: Long) -> Unit,
  onPayScheduled: (ScheduledEntity) -> Unit,
  onDeleteScheduled: (ScheduledEntity) -> Unit
) {
  var filterStatus by remember { mutableStateOf("ALL") }
  var showAddDialog by remember { mutableStateOf(false) }

  val now = System.currentTimeMillis()
  val filteredList = when (filterStatus) {
    "UPCOMING" -> scheduledList.filter { !it.isPaid && it.dueDate >= now }
    "OVERDUE" -> scheduledList.filter { !it.isPaid && it.dueDate < now }
    else -> scheduledList
  }

  val totalUpcomingAmount = scheduledList.filter { !it.isPaid }.sumOf { it.amount }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Scheduled Transactions", fontWeight = FontWeight.Bold) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        }
      )
    },
    floatingActionButton = {
      FloatingActionButton(
        onClick = { showAddDialog = true },
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = Color.White
      ) {
        Icon(imageVector = Icons.Default.Add, contentDescription = "Add Scheduled")
      }
    }
  ) { padding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
    ) {
      // Header Card
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
          containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        )
      ) {
        Column(modifier = Modifier.padding(18.dp)) {
          Text(
            text = "Total Pending Scheduled Bills",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Text(
            text = "$currencySymbol${String.format(Locale.getDefault(), "%,.0f", totalUpcomingAmount)}",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.primary
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "${scheduledList.count { !it.isPaid }} bills pending payment",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      // Filter chips
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        listOf("ALL" to "All", "UPCOMING" to "Upcoming", "OVERDUE" to "Overdue").forEach { (code, label) ->
          FilterChip(
            selected = filterStatus == code,
            onClick = { filterStatus = code },
            label = { Text(label) }
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      if (filteredList.isEmpty()) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
          contentAlignment = Alignment.Center
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
              imageVector = Icons.Default.EventRepeat,
              contentDescription = null,
              modifier = Modifier.size(54.dp),
              tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
              text = "No scheduled transactions",
              fontWeight = FontWeight.Bold,
              style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Schedule upcoming bills, salary payouts, or rent reminders.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          items(filteredList) { item ->
            val account = accounts.find { it.id == item.accountId }
            val dateFormat = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
            val dueStr = dateFormat.format(Date(item.dueDate))
            val isOverdue = !item.isPaid && item.dueDate < now

            Surface(
              shape = RoundedCornerShape(16.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
              modifier = Modifier.fillMaxWidth()
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Box(
                  modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                      if (item.isPaid) Color(0xFF10B981).copy(alpha = 0.2f)
                      else if (isOverdue) Color(0xFFEF4444).copy(alpha = 0.2f)
                      else MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                    ),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = if (item.isPaid) Icons.Default.CheckCircle else Icons.Default.EventRepeat,
                    contentDescription = null,
                    tint = if (item.isPaid) Color(0xFF10B981) else if (isOverdue) Color(0xFFEF4444) else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                  )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = item.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                  )
                  Text(
                    text = "Due: $dueStr ${if (isOverdue) "• OVERDUE" else ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isOverdue) Color(0xFFEF4444) else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (isOverdue) FontWeight.Bold else FontWeight.Normal
                  )
                  if (account != null) {
                    Text(
                      text = "Account: ${account.name}",
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.primary
                    )
                  }
                }

                Column(horizontalAlignment = Alignment.End) {
                  Text(
                    text = "$currencySymbol${String.format(Locale.getDefault(), "%,.0f", item.amount)}",
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                  )

                  Spacer(modifier = Modifier.height(6.dp))

                  if (!item.isPaid) {
                    Button(
                      onClick = { onPayScheduled(item) },
                      shape = RoundedCornerShape(8.dp)
                    ) {
                      Text("Pay", fontSize = 12.sp)
                    }
                  } else {
                    Surface(
                      shape = RoundedCornerShape(6.dp),
                      color = Color(0xFF10B981).copy(alpha = 0.15f)
                    ) {
                      Text(
                        text = "Paid",
                        color = Color(0xFF059669),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                      )
                    }
                  }
                }

                IconButton(onClick = { onDeleteScheduled(item) }) {
                  Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                    modifier = Modifier.size(18.dp)
                  )
                }
              }
            }
          }
        }
      }
    }
  }

  // Add Dialog
  if (showAddDialog) {
    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("EXPENSE") }
    var selectedAccountId by remember { mutableStateOf(accounts.firstOrNull()?.id ?: 0L) }

    AlertDialog(
      onDismissRequest = { showAddDialog = false },
      title = { Text("Add Scheduled Transaction", fontWeight = FontWeight.Bold) },
      text = {
        Column(modifier = Modifier.fillMaxWidth()) {
          OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Title (e.g. Electricity Bill, Rent)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
          Spacer(modifier = Modifier.height(10.dp))
          OutlinedTextField(
            value = amountText,
            onValueChange = { amountText = it },
            label = { Text("Amount ($currencySymbol)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
          Spacer(modifier = Modifier.height(12.dp))

          Text("Transaction Type:", style = MaterialTheme.typography.labelMedium)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            FilterChip(
              selected = type == "EXPENSE",
              onClick = { type = "EXPENSE" },
              label = { Text("Expense") }
            )
            FilterChip(
              selected = type == "INCOME",
              onClick = { type = "INCOME" },
              label = { Text("Income") }
            )
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            val amt = amountText.toDoubleOrNull() ?: 0.0
            if (title.isNotBlank() && amt > 0) {
              onAddScheduled(
                title.trim(),
                amt,
                type,
                System.currentTimeMillis() + 7L * 86400000L,
                selectedAccountId,
                0L
              )
              showAddDialog = false
            }
          }
        ) {
          Text("Save")
        }
      },
      dismissButton = {
        TextButton(onClick = { showAddDialog = false }) {
          Text("Cancel")
        }
      }
    )
  }
}
