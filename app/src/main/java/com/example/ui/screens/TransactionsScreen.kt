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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import com.example.data.model.CategoryEntity
import com.example.data.model.TransactionEntity
import com.example.ui.components.CategoryIconHelper
import com.example.ui.components.TransactionDetailDialog
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.TransferBlue

@Composable
fun TransactionsScreen(
  transactions: List<TransactionEntity>,
  accounts: List<AccountEntity>,
  categories: List<CategoryEntity>,
  filterType: String,
  onFilterChange: (String) -> Unit,
  onAddTransactionClick: () -> Unit,
  onEditTransaction: (TransactionEntity) -> Unit,
  onDeleteTransaction: (TransactionEntity) -> Unit,
  onOpenExportCsv: () -> Unit = {}
) {
  var selectedTransactionForDetail by remember { mutableStateOf<TransactionEntity?>(null) }

  // Financial summary calculations
  val totalNetWorth = accounts.sumOf { it.balance }
  val totalExpense = transactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }
  val totalIncome = transactions.filter { it.type == "INCOME" }.sumOf { it.amount }
  val netSavings = totalIncome - totalExpense

  Scaffold(
    floatingActionButton = {
      FloatingActionButton(
        onClick = onAddTransactionClick,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier.testTag("fab_add_transaction")
      ) {
        Icon(Icons.Default.Add, contentDescription = "Add Transaction")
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
      // 1. Overview Financial Summary Card
      item {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .testTag("net_worth_overview_card"),
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
          ),
          elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
          Column(modifier = Modifier.padding(20.dp)) {
            Text(
              text = "Total Balance",
              fontSize = 13.sp,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = CategoryIconHelper.formatCurrency(totalNetWorth),
              fontSize = 30.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Income and Expense Row
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              // Income
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(IncomeGreen.copy(alpha = 0.2f)),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    Icons.Default.ArrowDownward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = IncomeGreen
                  )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                  Text("Income", fontSize = 11.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                  Text(
                    CategoryIconHelper.formatCurrency(totalIncome),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = IncomeGreen
                  )
                }
              }

              // Expense
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(ExpenseRed.copy(alpha = 0.2f)),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    Icons.Default.ArrowUpward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = ExpenseRed
                  )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                  Text("Expense", fontSize = 11.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                  Text(
                    CategoryIconHelper.formatCurrency(totalExpense),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = ExpenseRed
                  )
                }
              }
            }
          }
        }
      }

      // 2. Filter Chips & Export Row
      item {
        val filterOptions = listOf(
          "ALL" to "All",
          "EXPENSE" to "Expenses",
          "INCOME" to "Income",
          "TRANSFER" to "Transfers"
        )
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            modifier = Modifier
              .weight(1f)
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            filterOptions.forEach { (typeKey, label) ->
              val isSelected = filterType == typeKey
              FilterChip(
                selected = isSelected,
                onClick = { onFilterChange(typeKey) },
                label = { Text(label, fontSize = 13.sp) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primary,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.testTag("filter_chip_$typeKey")
              )
            }
          }

          Spacer(modifier = Modifier.width(8.dp))

          OutlinedButton(
            onClick = onOpenExportCsv,
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            modifier = Modifier.testTag("btn_export_csv_transactions")
          ) {
            Icon(
              imageVector = Icons.Default.TableChart,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
              tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              "CSV",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary
            )
          }
        }
        Spacer(modifier = Modifier.height(8.dp))
      }

      // 3. Transactions List grouped by date
      if (transactions.isEmpty()) {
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
                  Icons.Default.ReceiptLong,
                  contentDescription = null,
                  modifier = Modifier.size(32.dp),
                  tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
              Spacer(modifier = Modifier.height(16.dp))
              Text(
                text = "No transactions found",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "Tap the + button to log your first transaction",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
      } else {
        val grouped = transactions.groupBy { CategoryIconHelper.formatDateGroup(it.timestamp) }

        grouped.forEach { (dateHeader, txList) ->
          item {
            Text(
              text = dateHeader,
              fontWeight = FontWeight.Bold,
              fontSize = 14.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
          }

          items(txList, key = { it.id }) { tx ->
            val category = categories.find { it.id == tx.categoryId }
            val account = accounts.find { it.id == tx.accountId }
            val toAccount = accounts.find { it.id == tx.toAccountId }

            TransactionRowItem(
              transaction = tx,
              category = category,
              account = account,
              toAccount = toAccount,
              onClick = { selectedTransactionForDetail = tx }
            )
          }
        }
      }
    }

    // Transaction Details Dialog
    selectedTransactionForDetail?.let { tx ->
      val category = categories.find { it.id == tx.categoryId }
      val account = accounts.find { it.id == tx.accountId }
      val toAccount = accounts.find { it.id == tx.toAccountId }

      TransactionDetailDialog(
        transaction = tx,
        category = category,
        account = account,
        toAccount = toAccount,
        onDismiss = { selectedTransactionForDetail = null },
        onEdit = {
          selectedTransactionForDetail = null
          onEditTransaction(tx)
        },
        onDelete = {
          onDeleteTransaction(tx)
          selectedTransactionForDetail = null
        }
      )
    }
  }
}

@Composable
fun TransactionRowItem(
  transaction: TransactionEntity,
  category: CategoryEntity?,
  account: AccountEntity?,
  toAccount: AccountEntity?,
  onClick: () -> Unit
) {
  val isExpense = transaction.type == "EXPENSE"
  val isIncome = transaction.type == "INCOME"
  val isTransfer = transaction.type == "TRANSFER"

  val amountColor = when {
    isExpense -> ExpenseRed
    isIncome -> IncomeGreen
    else -> TransferBlue
  }

  val sign = when {
    isExpense -> "-"
    isIncome -> "+"
    else -> ""
  }

  val icon = when {
    isTransfer -> Icons.Default.ArrowForward
    category != null -> CategoryIconHelper.getIconForName(category.iconName)
    else -> Icons.Default.ReceiptLong
  }

  val badgeColor = when {
    isTransfer -> TransferBlue
    category != null -> Color(category.colorHex)
    else -> MaterialTheme.colorScheme.primary
  }

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 4.dp)
      .clickable(onClick = onClick)
      .testTag("tx_item_${transaction.id}"),
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      // Category Icon
      Box(
        modifier = Modifier
          .size(44.dp)
          .clip(CircleShape)
          .background(badgeColor.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = badgeColor,
          modifier = Modifier.size(22.dp)
        )
      }

      Spacer(modifier = Modifier.width(14.dp))

      // Title & Account Details
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = transaction.title,
          fontWeight = FontWeight.SemiBold,
          fontSize = 15.sp,
          color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(2.dp))
        val subtext = if (isTransfer && account != null && toAccount != null) {
          "${account.name} → ${toAccount.name}"
        } else {
          val catName = category?.name ?: if (isTransfer) "Transfer" else "General"
          val accName = account?.name ?: "Wallet"
          "$catName • $accName"
        }
        Text(
          text = subtext,
          fontSize = 12.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }

      // Formatted Amount
      Text(
        text = "$sign${CategoryIconHelper.formatCurrency(transaction.amount)}",
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        color = amountColor
      )
    }
  }
}
