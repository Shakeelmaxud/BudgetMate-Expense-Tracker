package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CategoryEntity
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.IncomeGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageCategoriesSheet(
  sheetState: SheetState,
  categories: List<CategoryEntity>,
  onDismiss: () -> Unit,
  onAddCategory: (name: String, isIncome: Boolean, colorHex: Long, iconName: String) -> Unit,
  onDeleteCategory: (CategoryEntity) -> Unit
) {
  var selectedTab by remember { mutableIntStateOf(0) } // 0 = Expense Types, 1 = Income Types
  var showAddDialog by remember { mutableStateOf(false) }
  var categoryToDelete by remember { mutableStateOf<CategoryEntity?>(null) }

  val expenseCategories = categories.filter { !it.isIncome }
  val incomeCategories = categories.filter { it.isIncome }
  val currentList = if (selectedTab == 0) expenseCategories else incomeCategories

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    modifier = Modifier.testTag("manage_categories_sheet")
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .fillMaxHeight(0.85f)
        .padding(horizontal = 20.dp, vertical = 8.dp)
        .padding(bottom = 24.dp)
    ) {
      // Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "Expense & Income Types",
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "Manage categories for your transactions",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }

        IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_manage_sheet")) {
          Icon(Icons.Default.Close, contentDescription = "Close")
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Tab selector: Expense Types vs Income Types
      TabRow(
        selectedTabIndex = selectedTab,
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        contentColor = MaterialTheme.colorScheme.primary,
        modifier = Modifier.clip(RoundedCornerShape(12.dp))
      ) {
        Tab(
          selected = selectedTab == 0,
          onClick = { selectedTab = 0 },
          text = {
            Text(
              text = "Expense (${expenseCategories.size})",
              fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal,
              fontSize = 13.sp
            )
          },
          modifier = Modifier.testTag("tab_expense_categories")
        )
        Tab(
          selected = selectedTab == 1,
          onClick = { selectedTab = 1 },
          text = {
            Text(
              text = "Income (${incomeCategories.size})",
              fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal,
              fontSize = 13.sp
            )
          },
          modifier = Modifier.testTag("tab_income_categories")
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Add Type Button
      Button(
        onClick = { showAddDialog = true },
        modifier = Modifier
          .fillMaxWidth()
          .height(46.dp)
          .testTag("add_type_button"),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = if (selectedTab == 0) ExpenseRed else IncomeGreen
        )
      ) {
        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = if (selectedTab == 0) "Add Expense Type" else "Add Income Type",
          fontWeight = FontWeight.SemiBold,
          fontSize = 14.sp
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      // List of Types
      if (currentList.isEmpty()) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = if (selectedTab == 0) "No expense types added" else "No income types added",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 14.sp
          )
        }
      } else {
        LazyColumn(
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          items(currentList, key = { it.id }) { category ->
            val icon = CategoryIconHelper.getIconForName(category.iconName)
            val catColor = Color(category.colorHex)

            Card(
              modifier = Modifier
                .fillMaxWidth()
                .testTag("category_card_${category.id}"),
              shape = RoundedCornerShape(12.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
              elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Box(
                  modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(catColor.copy(alpha = 0.15f)),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = catColor,
                    modifier = Modifier.size(20.dp)
                  )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = category.name,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                  Text(
                    text = if (category.isIncome) "Income" else "Expense",
                    fontSize = 11.sp,
                    color = if (category.isIncome) IncomeGreen else ExpenseRed
                  )
                }

                IconButton(
                  onClick = { categoryToDelete = category },
                  modifier = Modifier.testTag("delete_category_${category.id}")
                ) {
                  Icon(
                    Icons.Default.DeleteOutline,
                    contentDescription = "Delete ${category.name}",
                    tint = ExpenseRed
                  )
                }
              }
            }
          }
        }
      }
    }

    // Add Category Dialog
    if (showAddDialog) {
      AddCategoryDialog(
        initialIsIncome = selectedTab == 1,
        onDismiss = { showAddDialog = false },
        onSave = { name, isIncome, colorHex, iconName ->
          onAddCategory(name, isIncome, colorHex, iconName)
          showAddDialog = false
        }
      )
    }

    // Delete Confirmation Dialog
    categoryToDelete?.let { category ->
      AlertDialog(
        onDismissRequest = { categoryToDelete = null },
        title = { Text("Delete Type", fontWeight = FontWeight.Bold) },
        text = {
          Text("Are you sure you want to delete \"${category.name}\"? Transactions using this category will remain, but the category will be removed from future selection.")
        },
        confirmButton = {
          Button(
            onClick = {
              onDeleteCategory(category)
              categoryToDelete = null
            },
            colors = ButtonDefaults.buttonColors(containerColor = ExpenseRed),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.testTag("confirm_delete_category_button")
          ) {
            Text("Delete")
          }
        },
        dismissButton = {
          TextButton(onClick = { categoryToDelete = null }) {
            Text("Cancel")
          }
        }
      )
    }
  }
}
