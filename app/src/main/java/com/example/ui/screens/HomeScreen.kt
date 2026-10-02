package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.DashboardCustomize
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AccountEntity
import com.example.data.model.BudgetEntity
import com.example.data.model.CategoryEntity
import com.example.data.model.TransactionEntity
import com.example.ui.components.CategoryIconHelper
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.IncomeGreen
import com.example.ui.viewmodel.HomeScreenConfig
import java.util.Locale

@Composable
fun HomeScreen(
  accounts: List<AccountEntity>,
  categories: List<CategoryEntity>,
  transactions: List<TransactionEntity>,
  budgets: List<BudgetEntity>,
  currencySymbol: String,
  config: HomeScreenConfig = HomeScreenConfig(),
  onAddTransactionClick: () -> Unit,
  onAddAccountClick: () -> Unit,
  onAccountClick: (AccountEntity) -> Unit = {},
  onCustomizeClick: () -> Unit = {},
  onNavigateToTransactions: () -> Unit,
  onNavigateToBudgets: () -> Unit,
  onNavigateToSummary: () -> Unit
) {
  val totalNetWorth = accounts.sumOf { it.balance }
  val totalTransactionsCount = transactions.size

  val totalIncome = transactions.filter { it.type.equals("INCOME", ignoreCase = true) }.sumOf { it.amount }
  val totalExpense = transactions.filter { it.type.equals("EXPENSE", ignoreCase = true) }.sumOf { it.amount }

  Box(modifier = Modifier.fillMaxSize()) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(bottom = 88.dp)
    ) {
      Spacer(modifier = Modifier.height(12.dp))

      // 1. Net Worth Card
      if (config.showNetWorth) {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable { onNavigateToSummary() }
            .testTag("net_worth_card"),
          shape = RoundedCornerShape(24.dp),
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
          )
        ) {
          Column(modifier = Modifier.padding(20.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "Net Worth",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )

              Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
              ) {
                Text(
                  text = "All Time",
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary
                )
              }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Big balance formatted
            val sign = if (totalNetWorth < 0) "-" else if (totalNetWorth > 0) "+" else ""
            val absValue = kotlin.math.abs(totalNetWorth)
            val formattedAmount = String.format(Locale.getDefault(), "%,.0f", absValue)

            Text(
              text = "$sign$currencySymbol$formattedAmount",
              style = MaterialTheme.typography.headlineLarge,
              fontWeight = FontWeight.Black,
              color = if (totalNetWorth < 0) ExpenseRed else if (totalNetWorth > 0) IncomeGreen else MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
              ) {
                Text(
                  text = "$totalTransactionsCount transactions",
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }

              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                  text = "Summary & Analytics",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                  fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(12.dp)
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))
      }

      // 2. Income & Expense Quick Stats Banner
      if (config.showIncomeExpenseStats) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          // Income card
          Surface(
            modifier = Modifier
              .weight(1f)
              .testTag("home_income_stat_card"),
            shape = RoundedCornerShape(16.dp),
            color = IncomeGreen.copy(alpha = 0.12f)
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(36.dp)
                  .clip(CircleShape)
                  .background(IncomeGreen.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.ArrowDownward,
                  contentDescription = null,
                  tint = IncomeGreen,
                  modifier = Modifier.size(18.dp)
                )
              }
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                  text = "Total Income",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Medium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                  text = "+$currencySymbol${String.format(Locale.getDefault(), "%,.0f", totalIncome)}",
                  fontSize = 14.sp,
                  fontWeight = FontWeight.Bold,
                  color = IncomeGreen
                )
              }
            }
          }

          // Expense card
          Surface(
            modifier = Modifier
              .weight(1f)
              .testTag("home_expense_stat_card"),
            shape = RoundedCornerShape(16.dp),
            color = ExpenseRed.copy(alpha = 0.12f)
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(36.dp)
                  .clip(CircleShape)
                  .background(ExpenseRed.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.ArrowUpward,
                  contentDescription = null,
                  tint = ExpenseRed,
                  modifier = Modifier.size(18.dp)
                )
              }
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text(
                  text = "Total Expense",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Medium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                  text = "-$currencySymbol${String.format(Locale.getDefault(), "%,.0f", totalExpense)}",
                  fontSize = 14.sp,
                  fontWeight = FontWeight.Bold,
                  color = ExpenseRed
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))
      }

      // 3. Accounts Section
      if (config.showAccounts) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Accounts & Wallets",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
          )
          Text(
            text = "${accounts.size} total • Tap to view",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Horizontal list of Account Cards (Clicking opens account transaction details!)
        LazyRow(
          contentPadding = PaddingValues(horizontal = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          items(accounts, key = { it.id }) { account ->
            val txCount = transactions.count { it.accountId == account.id || it.toAccountId == account.id }
            val accSign = if (account.balance < 0) "-" else if (account.balance > 0) "+" else ""
            val accAbs = kotlin.math.abs(account.balance)
            val accFormatted = String.format(Locale.getDefault(), "%,.0f", accAbs)

            Card(
              modifier = Modifier
                .width(160.dp)
                .height(110.dp)
                .clickable { onAccountClick(account) }
                .testTag("home_account_card_${account.id}"),
              shape = RoundedCornerShape(18.dp),
              colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
              )
            ) {
              Column(
                modifier = Modifier
                  .fillMaxSize()
                  .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = account.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                  )
                  Box(
                    modifier = Modifier
                      .size(10.dp)
                      .clip(CircleShape)
                      .background(Color(account.colorHex))
                  )
                }

                Column {
                  Text(
                    text = "$accSign$currencySymbol$accFormatted",
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp,
                    color = if (account.balance < 0) ExpenseRed else if (account.balance > 0) IncomeGreen else MaterialTheme.colorScheme.onSurface
                  )
                  Text(
                    text = "$txCount transactions ›",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                  )
                }
              }
            }
          }

          // Add Account Button card
          item {
            OutlinedCard(
              onClick = onAddAccountClick,
              modifier = Modifier
                .width(130.dp)
                .height(110.dp),
              shape = RoundedCornerShape(18.dp)
            ) {
              Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
              ) {
                Icon(
                  imageVector = Icons.Default.Add,
                  contentDescription = "Add Account",
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "Add Account",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.primary
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(20.dp))
      }

      // 4. Spending Area Curve Chart (Can be hidden / removed as requested by user!)
      if (config.showSpendingGraph) {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("home_spending_graph_card"),
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
          )
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column {
                Text(
                  text = "Net Balance Trend",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold
                )
                Text(
                  text = "Outgoing: $currencySymbol${String.format(Locale.getDefault(), "%,.0f", totalExpense)} • Incoming: $currencySymbol${String.format(Locale.getDefault(), "%,.0f", totalIncome)}",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }

              Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
              ) {
                Text(
                  text = "Live Curve",
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary
                )
              }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Area Line Chart Canvas
            val primaryColor = if (totalNetWorth >= 0) MaterialTheme.colorScheme.primary else ExpenseRed
            val sortedTx = remember(transactions) { transactions.sortedBy { it.timestamp } }

            if (sortedTx.isEmpty()) {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(120.dp),
                contentAlignment = Alignment.Center
              ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                  val h = size.height
                  val w = size.width
                  drawLine(
                    color = primaryColor.copy(alpha = 0.25f),
                    start = Offset(0f, h / 2),
                    end = Offset(w, h / 2),
                    strokeWidth = 2f
                  )
                }
                Text(
                  text = "Add transactions to see your real-time balance trend",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            } else {
              Canvas(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(130.dp)
              ) {
                val w = size.width
                val h = size.height

                // Calculate real cumulative running balances
                val balancePoints = mutableListOf<Double>()
                val initialNet = totalNetWorth - sortedTx.sumOf { tx: TransactionEntity ->
                  when (tx.type) {
                    "INCOME" -> tx.amount
                    "EXPENSE" -> -tx.amount
                    else -> 0.0
                  }
                }

                var currentRunning = initialNet
                balancePoints.add(currentRunning)
                sortedTx.forEach { tx ->
                  when (tx.type) {
                    "INCOME" -> currentRunning += tx.amount
                    "EXPENSE" -> currentRunning -= tx.amount
                  }
                  balancePoints.add(currentRunning)
                }

                val minVal = balancePoints.minOrNull() ?: 0.0
                val maxVal = balancePoints.maxOrNull() ?: 0.0
                val range = if (maxVal == minVal) {
                  if (maxVal == 0.0) 100.0 else kotlin.math.abs(maxVal) * 0.25
                } else {
                  maxVal - minVal
                }

                val topPadding = h * 0.12f
                val bottomPadding = h * 0.88f
                val usableH = bottomPadding - topPadding

                val points = mutableListOf<Offset>()
                val stepX = if (balancePoints.size > 1) w / (balancePoints.size - 1) else w

                for (i in balancePoints.indices) {
                  val x = i * stepX
                  val normalizedY = ((balancePoints[i] - minVal) / range).toFloat().coerceIn(0f, 1f)
                  val y = bottomPadding - (normalizedY * usableH)
                  points.add(Offset(x, y))
                }

                // Build smooth bezier curve
                val path = Path().apply {
                  if (points.isNotEmpty()) {
                    moveTo(points.first().x, points.first().y)
                    for (i in 1 until points.size) {
                      val prev = points[i - 1]
                      val curr = points[i]
                      val cx = (prev.x + curr.x) / 2
                      cubicTo(cx, prev.y, cx, curr.y, curr.x, curr.y)
                    }
                  }
                }

                val fillPath = Path().apply {
                  addPath(path)
                  lineTo(w, h)
                  lineTo(0f, h)
                  close()
                }

                // Draw gradient under curve
                drawPath(
                  path = fillPath,
                  brush = Brush.verticalGradient(
                    colors = listOf(primaryColor.copy(alpha = 0.28f), primaryColor.copy(alpha = 0.02f), Color.Transparent),
                    startY = 0f,
                    endY = h
                  )
                )

                // Draw curve stroke
                drawPath(
                  path = path,
                  color = primaryColor,
                  style = Stroke(width = 4f, cap = StrokeCap.Round)
                )

                // Draw indicator point at latest value
                points.lastOrNull()?.let { lastPoint ->
                  drawCircle(
                    color = primaryColor.copy(alpha = 0.3f),
                    radius = 9f,
                    center = lastPoint
                  )
                  drawCircle(
                    color = primaryColor,
                    radius = 5f,
                    center = lastPoint
                  )
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(20.dp))
      }

      // 5. Budgets Overview Widget (if enabled and budgets exist)
      if (config.showBudgets && budgets.isNotEmpty()) {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable { onNavigateToBudgets() }
            .testTag("home_budgets_widget"),
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
          )
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "Budget Overview",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
              )
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                  text = "View Budgets",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                  fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(12.dp)
                )
              }
            }

            Spacer(modifier = Modifier.height(10.dp))

            budgets.take(2).forEach { budget ->
              val spent = transactions
                .filter { it.type.equals("EXPENSE", ignoreCase = true) && (budget.categoryId == null || it.categoryId == budget.categoryId) }
                .sumOf { it.amount }
              val progress = if (budget.limitAmount > 0) (spent / budget.limitAmount).toFloat().coerceIn(0f, 1f) else 0f
              val isOver = spent > budget.limitAmount

              Column(modifier = Modifier.padding(vertical = 4.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Text(
                    text = budget.name,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                  )
                  Text(
                    text = "$currencySymbol${String.format(Locale.getDefault(), "%,.0f", spent)} / $currencySymbol${String.format(Locale.getDefault(), "%,.0f", budget.limitAmount)}",
                    fontSize = 12.sp,
                    color = if (isOver) ExpenseRed else MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                  progress = { progress },
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                  color = if (isOver) ExpenseRed else MaterialTheme.colorScheme.primary,
                  trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(20.dp))
      }

      // 6. Recent Transactions Activity
      if (config.showRecentActivity) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Recent Activity",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
          )
          TextButton(
            onClick = onNavigateToTransactions,
            modifier = Modifier.testTag("home_see_all_transactions_button")
          ) {
            Text("See all (${transactions.size})")
          }
        }

        if (transactions.isEmpty()) {
          Card(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
              containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
            )
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Text(
                text = "No transactions yet",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyLarge
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "Tap the + button below to log your first expense or income.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        } else {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp)
          ) {
            transactions.take(5).forEach { tx ->
              val isIncome = tx.type.equals("INCOME", ignoreCase = true)
              val isTransfer = tx.type.equals("TRANSFER", ignoreCase = true)
              val category = categories.find { it.id == tx.categoryId }
              val account = accounts.find { it.id == tx.accountId }

              Surface(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(vertical = 4.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Box(
                    modifier = Modifier
                      .size(42.dp)
                      .clip(CircleShape)
                      .background(
                        if (category != null) Color(category.colorHex).copy(alpha = 0.2f)
                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                      ),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(
                      imageVector = CategoryIconHelper.getIcon(category?.iconName ?: "payments"),
                      contentDescription = null,
                      tint = if (category != null) Color(category.colorHex) else MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(22.dp)
                    )
                  }

                  Spacer(modifier = Modifier.width(12.dp))

                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = tx.title,
                      fontWeight = FontWeight.Bold,
                      fontSize = 15.sp
                    )
                    Text(
                      text = "${account?.name ?: "Wallet"} • ${if (isIncome) "Income" else if (isTransfer) "Transfer" else "Expense"}",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                  }

                  val signTx = if (isIncome) "+" else if (isTransfer) "" else "-"
                  val txFormatted = String.format(Locale.getDefault(), "%,.0f", tx.amount)

                  Text(
                    text = "$signTx$currencySymbol$txFormatted",
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    color = if (isIncome) IncomeGreen else if (isTransfer) Color(0xFF3B82F6) else ExpenseRed
                  )
                }
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))
      }

      // Bottom quick shortcut to customize home screen layout
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
      ) {
        OutlinedButton(
          onClick = onCustomizeClick,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.testTag("home_bottom_customize_button")
        ) {
          Icon(
            imageVector = Icons.Default.DashboardCustomize,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.primary
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Customize Home Layout",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
          )
        }
      }
    }

    // FAB for adding transaction
    FloatingActionButton(
      onClick = onAddTransactionClick,
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(16.dp)
        .testTag("home_add_tx_fab"),
      containerColor = MaterialTheme.colorScheme.primary,
      contentColor = Color.White
    ) {
      Icon(imageVector = Icons.Default.Add, contentDescription = "Add Transaction")
    }
  }
}
