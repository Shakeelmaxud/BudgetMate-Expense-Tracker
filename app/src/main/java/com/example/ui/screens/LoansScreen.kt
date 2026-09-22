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
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Handshake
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.model.LoanEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoansScreen(
  loans: List<LoanEntity>,
  currencySymbol: String,
  onBack: () -> Unit,
  onAddLoan: (contact: String, amount: Double, type: String, loanType: String, dueDate: Long, note: String) -> Unit,
  onSettleLoan: (LoanEntity) -> Unit,
  onDeleteLoan: (LoanEntity) -> Unit
) {
  var selectedTab by remember { mutableIntStateOf(0) } // 0: One Time, 1: Long Term
  var filterType by remember { mutableStateOf("ALL") } // ALL, LENT, BORROWED
  var showAddDialog by remember { mutableStateOf(false) }

  val targetLoanType = if (selectedTab == 0) "ONE_TIME" else "LONG_TERM"
  val loansForTab = loans.filter { it.loanType.equals(targetLoanType, ignoreCase = true) }

  val filteredLoans = when (filterType) {
    "LENT" -> loansForTab.filter { it.type.equals("LENT", ignoreCase = true) }
    "BORROWED" -> loansForTab.filter { it.type.equals("BORROWED", ignoreCase = true) }
    else -> loansForTab
  }

  val totalLent = loansForTab.filter { !it.isSettled && it.type.equals("LENT", ignoreCase = true) }.sumOf { it.amount }
  val totalBorrowed = loansForTab.filter { !it.isSettled && it.type.equals("BORROWED", ignoreCase = true) }.sumOf { it.amount }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Loans", fontWeight = FontWeight.Bold) },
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
        Icon(imageVector = Icons.Default.Add, contentDescription = "Add Loan")
      }
    }
  ) { padding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
    ) {
      // Tab row: One Time vs Long Term
      TabRow(
        selectedTabIndex = selectedTab,
        containerColor = MaterialTheme.colorScheme.surface
      ) {
        Tab(
          selected = selectedTab == 0,
          onClick = { selectedTab = 0 },
          text = { Text("One Time", fontWeight = FontWeight.Bold) }
        )
        Tab(
          selected = selectedTab == 1,
          onClick = { selectedTab = 1 },
          text = { Text("Long Term", fontWeight = FontWeight.Bold) }
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Lent / Borrowed summary cards
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Surface(
          shape = RoundedCornerShape(16.dp),
          color = Color(0xFF10B981).copy(alpha = 0.12f),
          modifier = Modifier.weight(1f)
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(imageVector = Icons.Default.ArrowUpward, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Total Lent", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "$currencySymbol${String.format(Locale.getDefault(), "%,.0f", totalLent)}",
              fontWeight = FontWeight.Black,
              fontSize = 17.sp,
              color = Color(0xFF10B981)
            )
            Text(
              text = "Owed to you",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(16.dp),
          color = Color(0xFFEF4444).copy(alpha = 0.12f),
          modifier = Modifier.weight(1f)
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(imageVector = Icons.Default.ArrowDownward, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Total Borrowed", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "$currencySymbol${String.format(Locale.getDefault(), "%,.0f", totalBorrowed)}",
              fontWeight = FontWeight.Black,
              fontSize = 17.sp,
              color = Color(0xFFEF4444)
            )
            Text(
              text = "You owe others",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Filter chips
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        listOf("ALL" to "All", "LENT" to "Lent", "BORROWED" to "Borrowed").forEach { (code, label) ->
          FilterChip(
            selected = filterType == code,
            onClick = { filterType = code },
            label = { Text(label) }
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      if (filteredLoans.isEmpty()) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
          contentAlignment = Alignment.Center
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
              imageVector = Icons.Default.Handshake,
              contentDescription = null,
              modifier = Modifier.size(54.dp),
              tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
              text = "No loans recorded",
              fontWeight = FontWeight.Bold,
              style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Keep track of money lent to friends or borrowed debts.",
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
          items(filteredLoans) { loan ->
            val isLent = loan.type.equals("LENT", ignoreCase = true)
            val dateFormat = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
            val dueStr = dateFormat.format(Date(loan.dueDate))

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
                      if (loan.isSettled) Color(0xFF10B981).copy(alpha = 0.2f)
                      else if (isLent) Color(0xFF10B981).copy(alpha = 0.15f)
                      else Color(0xFFEF4444).copy(alpha = 0.15f)
                    ),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = if (loan.isSettled) Icons.Default.CheckCircle else Icons.Default.Handshake,
                    contentDescription = null,
                    tint = if (loan.isSettled) Color(0xFF10B981) else if (isLent) Color(0xFF10B981) else Color(0xFFEF4444),
                    modifier = Modifier.size(20.dp)
                  )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = loan.contactName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                  )
                  Text(
                    text = "${if (isLent) "Lent" else "Borrowed"} • Due: $dueStr",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                  if (loan.note.isNotBlank()) {
                    Text(
                      text = loan.note,
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                  }
                }

                Column(horizontalAlignment = Alignment.End) {
                  Text(
                    text = "$currencySymbol${String.format(Locale.getDefault(), "%,.0f", loan.amount)}",
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    color = if (isLent) Color(0xFF10B981) else Color(0xFFEF4444)
                  )

                  Spacer(modifier = Modifier.height(4.dp))

                  if (!loan.isSettled) {
                    Button(
                      onClick = { onSettleLoan(loan) },
                      shape = RoundedCornerShape(8.dp)
                    ) {
                      Text("Settle", fontSize = 11.sp)
                    }
                  } else {
                    Surface(
                      shape = RoundedCornerShape(6.dp),
                      color = Color(0xFF10B981).copy(alpha = 0.15f)
                    ) {
                      Text(
                        text = "Settled",
                        color = Color(0xFF059669),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                      )
                    }
                  }
                }

                IconButton(onClick = { onDeleteLoan(loan) }) {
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

  // Add Loan Dialog
  if (showAddDialog) {
    var contact by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("LENT") } // LENT or BORROWED
    var note by remember { mutableStateOf("") }

    AlertDialog(
      onDismissRequest = { showAddDialog = false },
      title = { Text("Record Loan", fontWeight = FontWeight.Bold) },
      text = {
        Column(modifier = Modifier.fillMaxWidth()) {
          OutlinedTextField(
            value = contact,
            onValueChange = { contact = it },
            label = { Text("Contact Name (Friend, Relative, Bank)") },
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
          Spacer(modifier = Modifier.height(10.dp))
          OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text("Note (Optional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
          Spacer(modifier = Modifier.height(12.dp))

          Text("Loan Direction:", style = MaterialTheme.typography.labelMedium)
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            FilterChip(
              selected = type == "LENT",
              onClick = { type = "LENT" },
              label = { Text("I Lent (Owed to me)") }
            )
            FilterChip(
              selected = type == "BORROWED",
              onClick = { type = "BORROWED" },
              label = { Text("I Borrowed (I owe)") }
            )
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            val amt = amountText.toDoubleOrNull() ?: 0.0
            if (contact.isNotBlank() && amt > 0) {
              onAddLoan(
                contact.trim(),
                amt,
                type,
                targetLoanType,
                System.currentTimeMillis() + 30L * 86400000L,
                note.trim()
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
