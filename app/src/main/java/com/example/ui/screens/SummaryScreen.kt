package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CategoryEntity
import com.example.data.model.TransactionEntity
import com.example.ui.components.CategoryIconHelper
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SummaryScreen(
  transactions: List<TransactionEntity>,
  categories: List<CategoryEntity>,
  currencySymbol: String,
  onBack: () -> Unit,
  onOpenExportCsv: () -> Unit = {}
) {
  var selectedTabIndex by remember { mutableIntStateOf(0) } // 0: Current, 1: History
  var selectedPeriod by remember { mutableStateOf("All Time") }

  val filteredTransactions = when (selectedPeriod) {
    "This Month" -> {
      val now = System.currentTimeMillis()
      transactions.filter { now - it.timestamp <= 30L * 86400000L }
    }
    "This Year" -> {
      val now = System.currentTimeMillis()
      transactions.filter { now - it.timestamp <= 365L * 86400000L }
    }
    else -> transactions
  }

  val expenses = filteredTransactions.filter { it.type.equals("EXPENSE", ignoreCase = true) }
  val incomes = filteredTransactions.filter { it.type.equals("INCOME", ignoreCase = true) }

  val totalExpense = expenses.sumOf { it.amount }
  val totalIncome = incomes.sumOf { it.amount }
  val netTotal = totalIncome - totalExpense

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = "All Spending Summary",
            fontWeight = FontWeight.Bold
          )
        },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        },
        actions = {
          IconButton(onClick = onOpenExportCsv) {
            Icon(
              imageVector = Icons.Default.TableChart,
              contentDescription = "Export to CSV Spreadsheet"
            )
          }
        }
      )
    }
  ) { padding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
        .verticalScroll(rememberScrollState())
    ) {
      // Tab row: Current vs History
      TabRow(
        selectedTabIndex = selectedTabIndex,
        containerColor = MaterialTheme.colorScheme.surface
      ) {
        Tab(
          selected = selectedTabIndex == 0,
          onClick = { selectedTabIndex = 0 },
          text = { Text("Current", fontWeight = FontWeight.Bold) }
        )
        Tab(
          selected = selectedTabIndex == 1,
          onClick = { selectedTabIndex = 1 },
          text = { Text("History", fontWeight = FontWeight.Bold) }
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Period filter chips
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        listOf("All Time", "This Month", "This Year").forEach { period ->
          FilterChip(
            selected = selectedPeriod == period,
            onClick = { selectedPeriod = period },
            label = { Text(period, fontSize = 12.sp) }
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Net Total Card
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
          containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        )
      ) {
        Column(modifier = Modifier.padding(18.dp)) {
          Text(
            text = "Net Total",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          val sign = if (netTotal < 0) "-" else if (netTotal > 0) "+" else ""
          val absNet = kotlin.math.abs(netTotal)
          Text(
            text = "$sign$currencySymbol${String.format(Locale.getDefault(), "%,.0f", absNet)}",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Black,
            color = if (netTotal < 0) Color(0xFFEF4444) else if (netTotal > 0) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurface
          )

          Spacer(modifier = Modifier.height(16.dp))
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          Spacer(modifier = Modifier.height(14.dp))

          // Outgoing row
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(10.dp)
                  .clip(CircleShape)
                  .background(Color(0xFFEF4444))
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text("Expense (${expenses.size})", style = MaterialTheme.typography.bodyMedium)
            }
            Text(
              text = "$currencySymbol${String.format(Locale.getDefault(), "%,.0f", totalExpense)}",
              fontWeight = FontWeight.Bold,
              color = Color(0xFFEF4444)
            )
          }

          Spacer(modifier = Modifier.height(8.dp))

          // Incoming row
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(10.dp)
                  .clip(CircleShape)
                  .background(Color(0xFF10B981))
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text("Income (${incomes.size})", style = MaterialTheme.typography.bodyMedium)
            }
            Text(
              text = "$currencySymbol${String.format(Locale.getDefault(), "%,.0f", totalIncome)}",
              fontWeight = FontWeight.Bold,
              color = Color(0xFF10B981)
            )
          }

          Spacer(modifier = Modifier.height(8.dp))

          // Balance correction row
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(10.dp)
                  .clip(CircleShape)
                  .background(Color(0xFF6B7280))
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text("Balance Correction", style = MaterialTheme.typography.bodyMedium)
            }
            Text(
              text = "${currencySymbol}0",
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(20.dp))

      // Net Curve Chart
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
          containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        )
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Text(
            text = "Net Trajectory Curve",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
          )
          Spacer(modifier = Modifier.height(14.dp))

          val primaryColor = MaterialTheme.colorScheme.primary
          Canvas(
            modifier = Modifier
              .fillMaxWidth()
              .height(120.dp)
          ) {
            val w = size.width
            val h = size.height
            val points = listOf(
              Offset(0f, h * 0.7f),
              Offset(w * 0.2f, h * 0.4f),
              Offset(w * 0.4f, h * 0.6f),
              Offset(w * 0.6f, h * 0.25f),
              Offset(w * 0.8f, h * 0.5f),
              Offset(w, h * 0.35f)
            )

            val path = Path().apply {
              moveTo(points.first().x, points.first().y)
              for (i in 1 until points.size) {
                val prev = points[i - 1]
                val curr = points[i]
                val cx = (prev.x + curr.x) / 2
                cubicTo(cx, prev.y, cx, curr.y, curr.x, curr.y)
              }
            }

            val fillPath = Path().apply {
              addPath(path)
              lineTo(w, h)
              lineTo(0f, h)
              close()
            }

            drawPath(
              path = fillPath,
              brush = Brush.verticalGradient(
                colors = listOf(primaryColor.copy(alpha = 0.35f), Color.Transparent),
                startY = 0f,
                endY = h
              )
            )

            drawPath(
              path = path,
              color = primaryColor,
              style = Stroke(width = 4f, cap = StrokeCap.Round)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(24.dp))

      // Outgoing by Category Breakdown
      Text(
        text = "Outgoing Breakdown",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 16.dp)
      )

      Spacer(modifier = Modifier.height(10.dp))

      val expensesByCategory = expenses.groupBy { it.categoryId }
      if (expensesByCategory.isEmpty()) {
        Text(
          text = "No outgoing transactions for this period.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(horizontal = 16.dp)
        )
      } else {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          expensesByCategory.forEach { (catId, txList) ->
            val category = categories.find { it.id == catId }
            val sum = txList.sumOf { it.amount }
            val fraction = if (totalExpense > 0) (sum / totalExpense).toFloat() else 0f

            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(12.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                      modifier = Modifier
                        .size(32.dp)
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
                        modifier = Modifier.size(18.dp)
                      )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                      text = category?.name ?: "Other",
                      fontWeight = FontWeight.SemiBold,
                      fontSize = 14.sp
                    )
                  }

                  Text(
                    text = "$currencySymbol${String.format(Locale.getDefault(), "%,.0f", sum)} (${(fraction * 100).toInt()}%)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFFEF4444)
                  )
                }

                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                  progress = { fraction },
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                  color = if (category != null) Color(category.colorHex) else MaterialTheme.colorScheme.primary,
                  trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(28.dp))
    }
  }
}
