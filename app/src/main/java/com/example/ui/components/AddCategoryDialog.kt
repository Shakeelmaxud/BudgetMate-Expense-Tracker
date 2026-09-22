package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.IncomeGreen

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddCategoryDialog(
  initialIsIncome: Boolean = false,
  onDismiss: () -> Unit,
  onSave: (name: String, isIncome: Boolean, colorHex: Long, iconName: String) -> Unit
) {
  var name by remember { mutableStateOf("") }
  var isIncome by remember { mutableStateOf(initialIsIncome) }
  var selectedColorHex by remember {
    mutableLongStateOf(if (initialIsIncome) 0xFF059669L else 0xFFEF4444L)
  }
  var selectedIconName by remember {
    mutableStateOf(if (initialIsIncome) "payments" else "shopping_cart")
  }
  var nameError by remember { mutableStateOf(false) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = if (isIncome) "Add Income Type" else "Add Expense Type",
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp
      )
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
      ) {
        // Type Switcher (Expense Type vs Income Type)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          FilterChip(
            selected = !isIncome,
            onClick = {
              isIncome = false
              selectedColorHex = 0xFFEF4444L
              selectedIconName = "shopping_cart"
            },
            label = { Text("Expense Type") },
            leadingIcon = {
              Icon(Icons.Default.ArrowDownward, contentDescription = null, modifier = Modifier.size(16.dp))
            },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = ExpenseRed.copy(alpha = 0.15f),
              selectedLabelColor = ExpenseRed,
              selectedLeadingIconColor = ExpenseRed
            ),
            modifier = Modifier
              .weight(1f)
              .testTag("type_chip_expense")
          )

          FilterChip(
            selected = isIncome,
            onClick = {
              isIncome = true
              selectedColorHex = 0xFF059669L
              selectedIconName = "payments"
            },
            label = { Text("Income Type") },
            leadingIcon = {
              Icon(Icons.Default.ArrowUpward, contentDescription = null, modifier = Modifier.size(16.dp))
            },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = IncomeGreen.copy(alpha = 0.15f),
              selectedLabelColor = IncomeGreen,
              selectedLeadingIconColor = IncomeGreen
            ),
            modifier = Modifier
              .weight(1f)
              .testTag("type_chip_income")
          )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Name Field
        OutlinedTextField(
          value = name,
          onValueChange = {
            name = it
            nameError = false
          },
          label = { Text("Type / Category Name") },
          placeholder = { Text(if (isIncome) "e.g., Freelance, Bonus, Dividends" else "e.g., Subscriptions, Coffee, Gym") },
          isError = nameError,
          supportingText = if (nameError) {
            { Text("Name is required", color = MaterialTheme.colorScheme.error) }
          } else null,
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("category_name_input"),
          shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Icon Picker Header
        Text(
          text = "Select Icon",
          fontWeight = FontWeight.SemiBold,
          fontSize = 13.sp,
          color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          CategoryIconHelper.availableIcons.forEach { (iconKey, iconVector) ->
            val isSelected = iconKey == selectedIconName
            Box(
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(
                  if (isSelected) Color(selectedColorHex).copy(alpha = 0.2f)
                  else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
                .border(
                  width = if (isSelected) 2.dp else 1.dp,
                  color = if (isSelected) Color(selectedColorHex) else Color.Transparent,
                  shape = CircleShape
                )
                .clickable { selectedIconName = iconKey }
                .testTag("select_icon_$iconKey"),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = iconVector,
                contentDescription = iconKey,
                tint = if (isSelected) Color(selectedColorHex) else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Color Picker Header
        Text(
          text = "Select Color",
          fontWeight = FontWeight.SemiBold,
          fontSize = 13.sp,
          color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          CategoryIconHelper.availableColors.forEach { colorValue ->
            val isSelected = colorValue == selectedColorHex
            val col = Color(colorValue)

            Box(
              modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(col)
                .clickable { selectedColorHex = colorValue }
                .testTag("select_color_${java.lang.Long.toHexString(colorValue)}"),
              contentAlignment = Alignment.Center
            ) {
              if (isSelected) {
                Icon(
                  Icons.Default.Check,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(18.dp)
                )
              }
            }
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (name.isBlank()) {
            nameError = true
            return@Button
          }
          onSave(name.trim(), isIncome, selectedColorHex, selectedIconName)
        },
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.testTag("save_category_button")
      ) {
        Text("Save Type")
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        modifier = Modifier.testTag("cancel_category_button")
      ) {
        Text("Cancel")
      }
    }
  )
}
