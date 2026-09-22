package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import com.example.data.model.BudgetEntity
import com.example.data.model.CategoryEntity
import com.example.data.model.TransactionEntity
import com.example.ui.components.AddBudgetDialog
import com.example.ui.components.CategoryIconHelper
import com.example.ui.theme.CashewGold
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.IncomeGreen

@Composable
fun BudgetsScreen(
  budgets: List<BudgetEntity>,
  categories: List<CategoryEntity>,
  transactions: List<TransactionEntity>,
  onAddBudget: (name: String, limit: Double, categoryId: Long?, period: String) -> Unit,
  onDeleteBudget: (BudgetEntity) -> Unit
) {
  var showAddDialog by remember { mutableStateOf(false) }

  // Calculate total budget and spent amounts
  val totalBudgetLimit = budgets.sumOf { it.limitAmount }
  val totalExpenses = transactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }
  val overallProgress = if (totalBudgetLimit > 0) (totalExpenses / totalBudgetLimit).toFloat() else 0f

  Scaffold(
    floatingActionButton = {
      FloatingActionButton(
        onClick = { showAddDialog = true },
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier.testTag("fab_add_budget")
      ) {
        Icon(Icons.Default.Add, contentDescription = "Add Budget")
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
      // 1. Overall Budget Summary
      item {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .testTag("overall_budget_card"),
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
          ),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
          Column(modifier = Modifier.padding(20.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "Total Monthly Budget",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = "${(overallProgress * 100).toInt()}%",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = if (overallProgress > 1f) ExpenseRed else MaterialTheme.colorScheme.primary
              )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Progress Bar
            LinearProgressIndicator(
              progress = { overallProgress.coerceIn(0f, 1f) },
              modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp)),
              color = when {
                overallProgress > 1f -> ExpenseRed
                overallProgress > 0.8f -> CashewGold
                else -> IncomeGreen
              },
              trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Column {
                Text("Spent", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                  CategoryIconHelper.formatCurrency(totalExpenses),
                  fontWeight = FontWeight.Bold,
                  fontSize = 15.sp,
                  color = MaterialTheme.colorScheme.onSurface
                )
              }
              Column(horizontalAlignment = Alignment.End) {
                Text("Budget Cap", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                  CategoryIconHelper.formatCurrency(totalBudgetLimit),
                  fontWeight = FontWeight.Bold,
                  fontSize = 15.sp,
                  color = MaterialTheme.colorScheme.onSurface
                )
              }
            }
          }
        }
      }

      // 2. Budgets List Header
      item {
        Text(
          text = "Category Budgets",
          fontWeight = FontWeight.Bold,
          fontSize = 16.sp,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
      }

      if (budgets.isEmpty()) {
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(40.dp),
            contentAlignment = Alignment.Center
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Icon(
                Icons.Default.PieChart,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
              )
              Spacer(modifier = Modifier.height(12.dp))
              Text("No budgets set up yet", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
              Text("Create a budget to stay on top of your spending", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
          }
        }
      } else {
        items(budgets, key = { it.id }) { budget ->
          val category = categories.find { it.id == budget.categoryId }

          // Calculate spent amount for this specific budget
          val spent = if (budget.categoryId == null) {
            totalExpenses
          } else {
            transactions.filter { it.categoryId == budget.categoryId && it.type == "EXPENSE" }
              .sumOf { it.amount }
          }

          val progress = if (budget.limitAmount > 0) (spent / budget.limitAmount).toFloat() else 0f
          val remaining = budget.limitAmount - spent
          val isOverBudget = spent > budget.limitAmount

          Card(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 6.dp)
              .testTag("budget_item_${budget.id}"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  val catColor = category?.let { Color(it.colorHex) } ?: MaterialTheme.colorScheme.primary
                  val icon = category?.let { CategoryIconHelper.getIconForName(it.iconName) } ?: Icons.Default.PieChart

                  Box(
                    modifier = Modifier
                      .size(36.dp)
                      .clip(CircleShape)
                      .background(catColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(icon, contentDescription = null, tint = catColor, modifier = Modifier.size(18.dp))
                  }

                  Spacer(modifier = Modifier.width(10.dp))

                  Column {
                    Text(
                      text = budget.name,
                      fontWeight = FontWeight.SemiBold,
                      fontSize = 15.sp,
                      color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                      text = "${category?.name ?: "All Spending"} • ${budget.period.lowercase().replaceFirstChar { it.uppercase() }}",
                      fontSize = 12.sp,
                      color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                  }
                }

                IconButton(
                  onClick = { onDeleteBudget(budget) },
                  modifier = Modifier.testTag("delete_budget_${budget.id}")
                ) {
                  Icon(
                    Icons.Default.DeleteOutline,
                    contentDescription = "Delete Budget",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }

              Spacer(modifier = Modifier.height(12.dp))

              // Linear Progress
              LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                  .fillMaxWidth()
                  .height(8.dp)
                  .clip(RoundedCornerShape(4.dp)),
                color = when {
                  isOverBudget -> ExpenseRed
                  progress > 0.8f -> CashewGold
                  else -> IncomeGreen
                },
                trackColor = MaterialTheme.colorScheme.surfaceVariant
              )

              Spacer(modifier = Modifier.height(8.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Text(
                  text = "${CategoryIconHelper.formatCurrency(spent)} of ${CategoryIconHelper.formatCurrency(budget.limitAmount)}",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Medium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (isOverBudget) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = ExpenseRed, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = "Over by ${CategoryIconHelper.formatCurrency(-remaining)}",
                      fontSize = 12.sp,
                      fontWeight = FontWeight.Bold,
                      color = ExpenseRed
                    )
                  }
                } else {
                  Text(
                    text = "${CategoryIconHelper.formatCurrency(remaining)} left",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = IncomeGreen
                  )
                }
              }
            }
          }
        }
      }
    }

    if (showAddDialog) {
      AddBudgetDialog(
        categories = categories,
        onDismiss = { showAddDialog = false },
        onSave = { name, limit, catId, period ->
          onAddBudget(name, limit, catId, period)
          showAddDialog = false
        }
      )
    }
  }
}
