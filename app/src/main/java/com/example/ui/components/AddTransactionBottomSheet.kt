package com.example.ui.components

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Event
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AccountEntity
import com.example.data.model.CategoryEntity
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.IncomeGreen
import com.example.ui.theme.TransferBlue
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddTransactionBottomSheet(
  sheetState: SheetState,
  accounts: List<AccountEntity>,
  categories: List<CategoryEntity>,
  frequentTitles: List<String> = emptyList(),
  onDismiss: () -> Unit,
  onAddCategory: ((name: String, isIncome: Boolean, colorHex: Long, iconName: String) -> Unit)? = null,
  onSave: (
    title: String,
    amount: Double,
    type: String,
    categoryId: Long,
    accountId: Long,
    toAccountId: Long?,
    note: String,
    timestamp: Long
  ) -> Unit
) {
  val context = LocalContext.current
  var selectedType by remember { mutableStateOf("EXPENSE") } // EXPENSE, INCOME, TRANSFER
  var title by remember { mutableStateOf("") }
  var amountText by remember { mutableStateOf("") }
  var note by remember { mutableStateOf("") }
  var selectedCategoryId by remember(categories) {
    mutableLongStateOf(categories.firstOrNull { !it.isIncome }?.id ?: 0L)
  }
  var selectedAccountId by remember(accounts) {
    mutableLongStateOf(accounts.firstOrNull()?.id ?: 1L)
  }
  var selectedToAccountId by remember(accounts) {
    mutableLongStateOf(accounts.getOrNull(1)?.id ?: accounts.firstOrNull()?.id ?: 1L)
  }
  var selectedTimestamp by remember { mutableLongStateOf(System.currentTimeMillis()) }
  var amountError by remember { mutableStateOf(false) }
  var titleError by remember { mutableStateOf(false) }
  var showAddCategoryDialog by remember { mutableStateOf(false) }

  val calendar = remember { Calendar.getInstance() }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    modifier = Modifier.testTag("add_transaction_bottom_sheet")
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 8.dp)
        .padding(bottom = 32.dp)
    ) {
      // Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "New Transaction",
          fontWeight = FontWeight.Bold,
          fontSize = 20.sp,
          color = MaterialTheme.colorScheme.onSurface
        )
        IconButton(
          onClick = onDismiss,
          modifier = Modifier.testTag("close_add_transaction_button")
        ) {
          Icon(Icons.Default.Close, contentDescription = "Close")
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Type Selector Tabs (Expense, Income, Transfer)
      val types = listOf("EXPENSE" to "Expense", "INCOME" to "Income", "TRANSFER" to "Transfer")
      TabRow(
        selectedTabIndex = types.indexOfFirst { it.first == selectedType },
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        contentColor = MaterialTheme.colorScheme.primary,
        modifier = Modifier
          .clip(RoundedCornerShape(12.dp))
          .testTag("tx_type_tabs")
      ) {
        types.forEach { (typeKey, label) ->
          val isSelected = selectedType == typeKey
          val activeColor = when (typeKey) {
            "EXPENSE" -> ExpenseRed
            "INCOME" -> IncomeGreen
            else -> TransferBlue
          }
          Tab(
            selected = isSelected,
            onClick = {
              selectedType = typeKey
              if (typeKey == "INCOME") {
                selectedCategoryId = categories.firstOrNull { it.isIncome }?.id ?: 0L
              } else if (typeKey == "EXPENSE") {
                selectedCategoryId = categories.firstOrNull { !it.isIncome }?.id ?: 0L
              }
            },
            text = {
              Row(verticalAlignment = Alignment.CenterVertically) {
                val icon = when (typeKey) {
                  "EXPENSE" -> Icons.Default.ArrowUpward
                  "INCOME" -> Icons.Default.ArrowDownward
                  else -> Icons.Default.ArrowForward
                }
                Icon(
                  imageVector = icon,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                  tint = if (isSelected) activeColor else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = label,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                  color = if (isSelected) activeColor else MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Amount Input Field
      OutlinedTextField(
        value = amountText,
        onValueChange = {
          amountText = it
          amountError = false
        },
        label = { Text("Amount") },
        prefix = {
          Text(
            text = "$",
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = MaterialTheme.colorScheme.primary
          )
        },
        placeholder = { Text("0.00") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        isError = amountError,
        supportingText = if (amountError) {
          { Text("Please enter a valid amount") }
        } else null,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("tx_amount_input"),
        shape = RoundedCornerShape(12.dp)
      )

      Spacer(modifier = Modifier.height(12.dp))

      // Title / Payee Input
      OutlinedTextField(
        value = title,
        onValueChange = {
          title = it
          titleError = false
        },
        label = { Text(if (selectedType == "TRANSFER") "Transfer Description" else "Title / Payee") },
        placeholder = { Text(if (selectedType == "EXPENSE") "e.g. Grocery Store" else if (selectedType == "INCOME") "e.g. Paycheck" else "e.g. Move to savings") },
        singleLine = true,
        isError = titleError,
        supportingText = if (titleError) {
          { Text("Title cannot be empty") }
        } else null,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("tx_title_input"),
        shape = RoundedCornerShape(12.dp)
      )

      // Frequent title suggestions
      if (frequentTitles.isNotEmpty()) {
        Spacer(modifier = Modifier.height(6.dp))
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          frequentTitles.take(8).forEach { suggestion ->
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = if (title == suggestion) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
              else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
              modifier = Modifier.clickable {
                title = suggestion
                titleError = false
              }
            ) {
              Text(
                text = suggestion,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = if (title == suggestion) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Optional Date & Time Picker
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(12.dp))
          .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
          .clickable {
            calendar.timeInMillis = selectedTimestamp
            DatePickerDialog(
              context,
              { _, year, month, dayOfMonth ->
                calendar.set(Calendar.YEAR, year)
                calendar.set(Calendar.MONTH, month)
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)

                TimePickerDialog(
                  context,
                  { _, hourOfDay, minute ->
                    calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                    calendar.set(Calendar.MINUTE, minute)
                    selectedTimestamp = calendar.timeInMillis
                  },
                  calendar.get(Calendar.HOUR_OF_DAY),
                  calendar.get(Calendar.MINUTE),
                  false
                ).show()
              },
              calendar.get(Calendar.YEAR),
              calendar.get(Calendar.MONTH),
              calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
          }
          .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "Date & Time (Optional)",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = "${CategoryIconHelper.formatDateGroup(selectedTimestamp)} at ${CategoryIconHelper.formatTime(selectedTimestamp)}",
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface
          )
        }

        Surface(
          shape = RoundedCornerShape(8.dp),
          color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Default.Event,
              contentDescription = "Pick Date/Time",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "Change",
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.primary
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Category Selection (only for Expense and Income)
      if (selectedType != "TRANSFER") {
        val availableCategories = categories.filter {
          if (selectedType == "INCOME") it.isIncome else !it.isIncome
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = if (selectedType == "INCOME") "Income Type" else "Expense Type",
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface
          )

          TextButton(
            onClick = { showAddCategoryDialog = true },
            modifier = Modifier.testTag("add_type_shortcut_button")
          ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Add Type", fontSize = 12.sp)
          }
        }

        Spacer(modifier = Modifier.height(4.dp))

        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          availableCategories.forEach { category ->
            val isSelected = category.id == selectedCategoryId
            val categoryColor = Color(category.colorHex)

            FilterChip(
              selected = isSelected,
              onClick = { selectedCategoryId = category.id },
              label = { Text(category.name) },
              leadingIcon = {
                Box(
                  modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(categoryColor.copy(alpha = 0.2f)),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = CategoryIconHelper.getIconForName(category.iconName),
                    contentDescription = null,
                    modifier = Modifier.size(12.dp),
                    tint = categoryColor
                  )
                }
              },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = categoryColor.copy(alpha = 0.15f),
                selectedLabelColor = MaterialTheme.colorScheme.onSurface
              ),
              modifier = Modifier.testTag("chip_category_${category.id}")
            )
          }

          // Chip to quickly add a new type
          AssistChip(
            onClick = { showAddCategoryDialog = true },
            label = { Text("+ New Type") },
            leadingIcon = {
              Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
            },
            colors = AssistChipDefaults.assistChipColors(
              containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ),
            modifier = Modifier.testTag("chip_add_type_action")
          )
        }

        Spacer(modifier = Modifier.height(16.dp))
      }

      // Account Selection
      Text(
        text = if (selectedType == "TRANSFER") "From Account" else "Account",
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        color = MaterialTheme.colorScheme.onSurface
      )

      Spacer(modifier = Modifier.height(8.dp))

      if (accounts.isEmpty()) {
        Card(
          modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
          Text(
            text = "No accounts found. Please add an account in the Accounts tab first.",
            modifier = Modifier.padding(14.dp),
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      } else {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          accounts.forEach { account ->
            val isSelected = account.id == selectedAccountId
            val accountColor = Color(account.colorHex)

            Box(
              modifier = Modifier
                .widthIn(min = 110.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                  if (isSelected) accountColor.copy(alpha = 0.15f)
                  else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                )
                .border(
                  width = if (isSelected) 2.dp else 1.dp,
                  color = if (isSelected) accountColor else Color.Transparent,
                  shape = RoundedCornerShape(12.dp)
                )
                .clickable { selectedAccountId = account.id }
                .padding(vertical = 10.dp, horizontal = 12.dp)
                .testTag("select_account_${account.id}"),
              contentAlignment = Alignment.Center
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                  text = account.name,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                  fontSize = 12.sp,
                  color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = CategoryIconHelper.formatCurrency(account.balance),
                  fontSize = 10.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }
        }
      }

      // If Transfer: Destination Account
      if (selectedType == "TRANSFER" && accounts.isNotEmpty()) {
        Spacer(modifier = Modifier.height(16.dp))

        Text(
          text = "To Account",
          fontWeight = FontWeight.SemiBold,
          fontSize = 14.sp,
          color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          accounts.filter { it.id != selectedAccountId }.forEach { account ->
            val isSelected = account.id == selectedToAccountId
            val accountColor = Color(account.colorHex)

            Box(
              modifier = Modifier
                .widthIn(min = 110.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                  if (isSelected) accountColor.copy(alpha = 0.15f)
                  else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                )
                .border(
                  width = if (isSelected) 2.dp else 1.dp,
                  color = if (isSelected) accountColor else Color.Transparent,
                  shape = RoundedCornerShape(12.dp)
                )
                .clickable { selectedToAccountId = account.id }
                .padding(vertical = 10.dp, horizontal = 12.dp)
                .testTag("select_to_account_${account.id}"),
              contentAlignment = Alignment.Center
            ) {
              Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                  text = account.name,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                  fontSize = 12.sp,
                  color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = CategoryIconHelper.formatCurrency(account.balance),
                  fontSize = 10.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Note Field
      OutlinedTextField(
        value = note,
        onValueChange = { note = it },
        label = { Text("Note (optional)") },
        placeholder = { Text("Add transaction details...") },
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("tx_note_input"),
        shape = RoundedCornerShape(12.dp)
      )

      Spacer(modifier = Modifier.height(24.dp))

      // Save Button
      Button(
        onClick = {
          if (accounts.isEmpty()) {
            return@Button
          }
          val parsedAmount = amountText.toDoubleOrNull()
          if (parsedAmount == null || parsedAmount <= 0.0) {
            amountError = true
            return@Button
          }
          if (title.isBlank()) {
            titleError = true
            return@Button
          }

          onSave(
            title.trim(),
            parsedAmount,
            selectedType,
            if (selectedType == "TRANSFER") 0L else selectedCategoryId,
            selectedAccountId,
            if (selectedType == "TRANSFER") selectedToAccountId else null,
            note.trim(),
            selectedTimestamp
          )
        },
        enabled = accounts.isNotEmpty(),
        modifier = Modifier
          .fillMaxWidth()
          .height(52.dp)
          .testTag("save_transaction_button"),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.primary
        )
      ) {
        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Save Transaction",
          fontWeight = FontWeight.Bold,
          fontSize = 16.sp
        )
      }
    }

    if (showAddCategoryDialog) {
      AddCategoryDialog(
        initialIsIncome = selectedType == "INCOME",
        onDismiss = { showAddCategoryDialog = false },
        onSave = { name, isIncome, colorHex, iconName ->
          onAddCategory?.invoke(name, isIncome, colorHex, iconName)
          showAddCategoryDialog = false
        }
      )
    }
  }
}
