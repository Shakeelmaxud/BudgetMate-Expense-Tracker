package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SyncAlt
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AccountEntity
import com.example.data.model.CategoryEntity
import com.example.data.model.TransactionEntity
import com.example.ui.components.CategoryIconHelper
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.IncomeGreen
import com.example.util.CsvExportHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountDetailScreen(
  account: AccountEntity,
  allAccounts: List<AccountEntity>,
  categories: List<CategoryEntity>,
  transactions: List<TransactionEntity>,
  currencySymbol: String,
  onBack: () -> Unit,
  onEditTransaction: (TransactionEntity) -> Unit,
  onDeleteTransaction: (TransactionEntity) -> Unit,
  onAddTransactionForAccount: (accountId: Long) -> Unit
) {
  BackHandler { onBack() }

  val context = LocalContext.current
  var searchQuery by remember { mutableStateOf("") }
  var isSearchVisible by remember { mutableStateOf(false) }
  var filterType by remember { mutableStateOf("ALL") } // ALL, EXPENSE, INCOME, TRANSFER
  var transactionToDelete by remember { mutableStateOf<TransactionEntity?>(null) }

  // Filter transactions belonging to this account:
  // Source account is this account, OR destination account is this account (transfers)
  val accountTransactions = remember(transactions, account.id) {
    transactions.filter { tx ->
      tx.accountId == account.id || tx.toAccountId == account.id
    }.sortedByDescending { it.timestamp }
  }

  // Calculate detailed totals specifically for this account
  var totalIncome = 0.0
  var totalExpense = 0.0
  var totalTransferIn = 0.0
  var totalTransferOut = 0.0

  accountTransactions.forEach { tx ->
    when {
      tx.type.equals("INCOME", ignoreCase = true) -> {
        if (tx.accountId == account.id) totalIncome += tx.amount
      }
      tx.type.equals("EXPENSE", ignoreCase = true) -> {
        if (tx.accountId == account.id) totalExpense += tx.amount
      }
      tx.type.equals("TRANSFER", ignoreCase = true) -> {
        if (tx.accountId == account.id) {
          totalTransferOut += tx.amount
        } else if (tx.toAccountId == account.id) {
          totalTransferIn += tx.amount
        }
      }
    }
  }

  // Filtered by search and chip
  val displayedTransactions = remember(accountTransactions, searchQuery, filterType) {
    accountTransactions.filter { tx ->
      val matchesType = when (filterType) {
        "ALL" -> true
        "EXPENSE" -> tx.type.equals("EXPENSE", ignoreCase = true)
        "INCOME" -> tx.type.equals("INCOME", ignoreCase = true)
        "TRANSFER" -> tx.type.equals("TRANSFER", ignoreCase = true)
        else -> true
      }
      val matchesSearch = if (searchQuery.isBlank()) true else {
        tx.title.contains(searchQuery, ignoreCase = true) || tx.note.contains(searchQuery, ignoreCase = true)
      }
      matchesType && matchesSearch
    }
  }

  val accountColor = Color(account.colorHex)
  val accountIcon = when (account.accountType.lowercase()) {
    "cash" -> Icons.Default.Wallet
    "bank" -> Icons.Default.AccountBalance
    "savings" -> Icons.Default.Savings
    "credit" -> Icons.Default.CreditCard
    else -> Icons.Default.AccountBalanceWallet
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(accountColor.copy(alpha = 0.2f)),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = accountIcon,
                contentDescription = null,
                tint = accountColor,
                modifier = Modifier.size(20.dp)
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = account.name,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                maxLines = 1
              )
              Text(
                text = "${account.accountType} • ${accountTransactions.size} transactions",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        },
        navigationIcon = {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("account_detail_back_button")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back"
            )
          }
        },
        actions = {
          IconButton(
            onClick = { isSearchVisible = !isSearchVisible },
            modifier = Modifier.testTag("toggle_account_search_button")
          ) {
            Icon(
              imageVector = Icons.Default.Search,
              contentDescription = "Search",
              tint = if (isSearchVisible) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
          IconButton(
            onClick = {
              if (accountTransactions.isEmpty()) {
                Toast.makeText(context, "No transactions to export for ${account.name}.", Toast.LENGTH_SHORT).show()
                return@IconButton
              }
              val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
              val safeName = account.name.replace(" ", "_").lowercase()
              val fileName = "budgetmate_${safeName}_transactions_$dateStr.csv"
              val csvData = CsvExportHelper.generateCsv(
                transactions = accountTransactions,
                categories = categories,
                accounts = allAccounts,
                currencySymbol = currencySymbol
              )
              val (ok, location) = CsvExportHelper.saveCsvToDownloads(context, csvData, fileName)
              if (ok) {
                Toast.makeText(context, "${account.name} transactions saved to $location!", Toast.LENGTH_LONG).show()
              } else {
                CsvExportHelper.shareCsv(context, csvData, fileName)
              }
            },
            modifier = Modifier.testTag("export_account_csv_button")
          ) {
            Icon(
              imageVector = Icons.Default.FileDownload,
              contentDescription = "Export Account CSV",
              tint = MaterialTheme.colorScheme.primary
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.surface
        )
      )
    },
    floatingActionButton = {
      FloatingActionButton(
        onClick = { onAddTransactionForAccount(account.id) },
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = Color.White,
        modifier = Modifier.testTag("add_account_transaction_fab")
      ) {
        Icon(Icons.Default.Add, contentDescription = "Add Transaction to ${account.name}")
      }
    }
  ) { paddingValues ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues),
      contentPadding = PaddingValues(bottom = 90.dp)
    ) {
      // 1. Account Summary & Balance Card
      item {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .testTag("account_balance_card"),
          shape = RoundedCornerShape(24.dp),
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
          )
        ) {
          Column(modifier = Modifier.padding(20.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "Current Balance",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = accountColor.copy(alpha = 0.15f)
              ) {
                Text(
                  text = account.accountType.uppercase(),
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = accountColor
                )
              }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val accSign = if (account.balance < 0) "-" else if (account.balance > 0) "+" else ""
            val accAbs = kotlin.math.abs(account.balance)
            val formattedBalance = String.format(Locale.getDefault(), "%,.2f", accAbs)

            Text(
              text = "$accSign$currencySymbol$formattedBalance",
              style = MaterialTheme.typography.headlineLarge,
              fontWeight = FontWeight.Black,
              color = if (account.balance < 0) ExpenseRed else if (account.balance > 0) IncomeGreen else MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Income / Expense / Transfer mini breakdown
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              // Income
              Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                color = IncomeGreen.copy(alpha = 0.1f)
              ) {
                Column(modifier = Modifier.padding(10.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      imageVector = Icons.Default.ArrowDownward,
                      contentDescription = null,
                      tint = IncomeGreen,
                      modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = "Income",
                      fontSize = 11.sp,
                      fontWeight = FontWeight.SemiBold,
                      color = IncomeGreen
                    )
                  }
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = "$currencySymbol${String.format(Locale.getDefault(), "%,.0f", totalIncome)}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = IncomeGreen
                  )
                }
              }

              // Expense
              Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                color = ExpenseRed.copy(alpha = 0.1f)
              ) {
                Column(modifier = Modifier.padding(10.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      imageVector = Icons.Default.ArrowUpward,
                      contentDescription = null,
                      tint = ExpenseRed,
                      modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = "Expense",
                      fontSize = 11.sp,
                      fontWeight = FontWeight.SemiBold,
                      color = ExpenseRed
                    )
                  }
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = "$currencySymbol${String.format(Locale.getDefault(), "%,.0f", totalExpense)}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = ExpenseRed
                  )
                }
              }

              // Transfers
              val netTransfers = totalTransferIn - totalTransferOut
              Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF3B82F6).copy(alpha = 0.1f)
              ) {
                Column(modifier = Modifier.padding(10.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      imageVector = Icons.Default.SyncAlt,
                      contentDescription = null,
                      tint = Color(0xFF3B82F6),
                      modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = "Transfers",
                      fontSize = 11.sp,
                      fontWeight = FontWeight.SemiBold,
                      color = Color(0xFF3B82F6)
                    )
                  }
                  Spacer(modifier = Modifier.height(4.dp))
                  val sign = if (netTransfers > 0) "+" else if (netTransfers < 0) "-" else ""
                  Text(
                    text = "$sign$currencySymbol${String.format(Locale.getDefault(), "%,.0f", kotlin.math.abs(netTransfers))}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Color(0xFF3B82F6)
                  )
                }
              }
            }
          }
        }
      }

      // Search Field (if toggled)
      if (isSearchVisible) {
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 4.dp)
          ) {
            TextField(
              value = searchQuery,
              onValueChange = { searchQuery = it },
              modifier = Modifier
                .fillMaxWidth()
                .testTag("account_search_input"),
              placeholder = { Text("Search transactions in ${account.name}...") },
              leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null)
              },
              trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                  IconButton(onClick = { searchQuery = "" }) {
                    Icon(Icons.Default.Close, contentDescription = "Clear")
                  }
                }
              },
              singleLine = true,
              shape = RoundedCornerShape(16.dp),
              colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
              )
            )
          }
        }
      }

      // Filter Chips (All, Expenses, Income, Transfers)
      item {
        LazyRow(
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          item {
            FilterChip(
              selected = filterType == "ALL",
              onClick = { filterType = "ALL" },
              label = { Text("All (${accountTransactions.size})") },
              modifier = Modifier.testTag("filter_account_all")
            )
          }
          item {
            FilterChip(
              selected = filterType == "EXPENSE",
              onClick = { filterType = "EXPENSE" },
              label = { Text("Expenses") },
              modifier = Modifier.testTag("filter_account_expense"),
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = ExpenseRed.copy(alpha = 0.15f),
                selectedLabelColor = ExpenseRed
              )
            )
          }
          item {
            FilterChip(
              selected = filterType == "INCOME",
              onClick = { filterType = "INCOME" },
              label = { Text("Income") },
              modifier = Modifier.testTag("filter_account_income"),
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = IncomeGreen.copy(alpha = 0.15f),
                selectedLabelColor = IncomeGreen
              )
            )
          }
          item {
            FilterChip(
              selected = filterType == "TRANSFER",
              onClick = { filterType = "TRANSFER" },
              label = { Text("Transfers") },
              modifier = Modifier.testTag("filter_account_transfer"),
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = Color(0xFF3B82F6).copy(alpha = 0.15f),
                selectedLabelColor = Color(0xFF3B82F6)
              )
            )
          }
        }
      }

      // Section Header
      item {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Transaction History",
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium
          )
          Text(
            text = "${displayedTransactions.size} shown",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      // Empty State
      if (displayedTransactions.isEmpty()) {
        item {
          Card(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
              containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
            )
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Box(
                modifier = Modifier
                  .size(56.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.AccountBalanceWallet,
                  contentDescription = null,
                  modifier = Modifier.size(28.dp),
                  tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
              Spacer(modifier = Modifier.height(12.dp))
              Text(
                text = if (searchQuery.isNotEmpty()) "No matching transactions" else "No transactions for ${account.name}",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = if (searchQuery.isNotEmpty()) "Try a different search query" else "Tap the + button to record a transaction for this account.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
      } else {
        items(displayedTransactions, key = { it.id }) { tx ->
          val isIncome = tx.type.equals("INCOME", ignoreCase = true)
          val isTransfer = tx.type.equals("TRANSFER", ignoreCase = true)
          val isIncomingTransfer = isTransfer && tx.toAccountId == account.id
          val isOutgoingTransfer = isTransfer && tx.accountId == account.id

          val category = categories.find { it.id == tx.categoryId }
          val otherAccount = when {
            isIncomingTransfer -> allAccounts.find { it.id == tx.accountId }
            isOutgoingTransfer -> allAccounts.find { it.id == tx.toAccountId }
            else -> null
          }

          val dateFormat = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault())
          val formattedDate = dateFormat.format(Date(tx.timestamp))

          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 4.dp)
              .clickable { onEditTransaction(tx) }
              .testTag("account_tx_${tx.id}"),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              // Icon Badge
              val badgeBg = when {
                isIncome -> IncomeGreen.copy(alpha = 0.15f)
                isIncomingTransfer -> IncomeGreen.copy(alpha = 0.15f)
                isOutgoingTransfer -> Color(0xFF3B82F6).copy(alpha = 0.15f)
                category != null -> Color(category.colorHex).copy(alpha = 0.15f)
                else -> ExpenseRed.copy(alpha = 0.15f)
              }

              val badgeTint = when {
                isIncome -> IncomeGreen
                isIncomingTransfer -> IncomeGreen
                isOutgoingTransfer -> Color(0xFF3B82F6)
                category != null -> Color(category.colorHex)
                else -> ExpenseRed
              }

              Box(
                modifier = Modifier
                  .size(44.dp)
                  .clip(CircleShape)
                  .background(badgeBg),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = if (isTransfer) Icons.Default.SyncAlt else CategoryIconHelper.getIcon(category?.iconName ?: "payments"),
                  contentDescription = null,
                  tint = badgeTint,
                  modifier = Modifier.size(22.dp)
                )
              }

              Spacer(modifier = Modifier.width(12.dp))

              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = tx.title,
                  fontWeight = FontWeight.Bold,
                  fontSize = 15.sp,
                  maxLines = 1
                )
                val subtitle = when {
                  isIncomingTransfer -> "Transfer from ${otherAccount?.name ?: "Account"}"
                  isOutgoingTransfer -> "Transfer to ${otherAccount?.name ?: "Account"}"
                  else -> category?.name ?: "Uncategorized"
                }
                Text(
                  text = subtitle,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                  text = formattedDate,
                  fontSize = 11.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
              }

              Spacer(modifier = Modifier.width(8.dp))

              // Amount & Delete button
              Column(horizontalAlignment = Alignment.End) {
                val isPositive = isIncome || isIncomingTransfer
                val sign = if (isPositive) "+" else "-"
                val amountColor = if (isPositive) IncomeGreen else ExpenseRed
                val formattedAmt = String.format(Locale.getDefault(), "%,.2f", tx.amount)

                Text(
                  text = "$sign$currencySymbol$formattedAmt",
                  fontWeight = FontWeight.Black,
                  fontSize = 16.sp,
                  color = amountColor
                )

                IconButton(
                  onClick = { transactionToDelete = tx },
                  modifier = Modifier
                    .size(28.dp)
                    .testTag("delete_account_tx_${tx.id}")
                ) {
                  Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(16.dp)
                  )
                }
              }
            }
          }
        }
      }
    }

    // Delete confirmation dialog
    transactionToDelete?.let { tx ->
      AlertDialog(
        onDismissRequest = { transactionToDelete = null },
        title = { Text("Delete Transaction", fontWeight = FontWeight.Bold) },
        text = { Text("Are you sure you want to delete \"${tx.title}\"? The account balance will be restored accordingly.") },
        confirmButton = {
          Button(
            onClick = {
              onDeleteTransaction(tx)
              transactionToDelete = null
            },
            colors = ButtonDefaults.buttonColors(containerColor = ExpenseRed),
            shape = RoundedCornerShape(10.dp)
          ) {
            Text("Delete")
          }
        },
        dismissButton = {
          OutlinedButton(
            onClick = { transactionToDelete = null },
            shape = RoundedCornerShape(10.dp)
          ) {
            Text("Cancel")
          }
        }
      )
    }
  }
}
