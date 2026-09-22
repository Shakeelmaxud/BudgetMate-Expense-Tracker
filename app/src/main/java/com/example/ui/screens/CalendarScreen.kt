package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBackIosNew
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AccountEntity
import com.example.data.model.CategoryEntity
import com.example.data.model.TransactionEntity
import com.example.ui.components.CategoryIconHelper
import com.example.ui.viewmodel.WeekStartDay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
  transactions: List<TransactionEntity>,
  categories: List<CategoryEntity>,
  accounts: List<AccountEntity>,
  currencySymbol: String,
  firstDayOfWeek: WeekStartDay = WeekStartDay.MONDAY,
  onBack: () -> Unit,
  onAddTransactionForDate: (Long) -> Unit
) {
  val calendar = remember { Calendar.getInstance() }
  var currentMonthOffset by remember { mutableIntStateOf(0) }
  var selectedDayNumber by remember { mutableIntStateOf(calendar.get(Calendar.DAY_OF_MONTH)) }

  val displayCalendar = remember(currentMonthOffset) {
    Calendar.getInstance().apply {
      add(Calendar.MONTH, currentMonthOffset)
    }
  }

  val monthYearFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
  val currentMonthTitle = monthYearFormat.format(displayCalendar.time)

  // Calculate days in month & starting day of week
  displayCalendar.set(Calendar.DAY_OF_MONTH, 1)
  val daysInMonth = displayCalendar.getActualMaximum(Calendar.DAY_OF_MONTH)
  // Calendar.DAY_OF_WEEK: Sunday=1, Monday=2, Tuesday=3, ... Saturday=7
  val calDayOfWeek = displayCalendar.get(Calendar.DAY_OF_WEEK)
  // Convert so selected firstDayOfWeek is at index 0
  val leadingEmptyDays = (calDayOfWeek - firstDayOfWeek.calendarDay + 7) % 7

  // Transactions in this month
  val startOfMonth = displayCalendar.apply { set(Calendar.DAY_OF_MONTH, 1); set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0) }.timeInMillis
  val endOfMonth = displayCalendar.apply { set(Calendar.DAY_OF_MONTH, daysInMonth); set(Calendar.HOUR_OF_DAY, 23); set(Calendar.MINUTE, 59) }.timeInMillis

  val monthTransactions = transactions.filter { it.timestamp in startOfMonth..endOfMonth }
  val monthExpense = monthTransactions.filter { it.type.equals("EXPENSE", ignoreCase = true) }.sumOf { it.amount }
  val monthIncome = monthTransactions.filter { it.type.equals("INCOME", ignoreCase = true) }.sumOf { it.amount }
  val monthNet = monthIncome - monthExpense

  // Transactions on selected day
  val selectedDayStart = remember(selectedDayNumber, currentMonthOffset) {
    Calendar.getInstance().apply {
      add(Calendar.MONTH, currentMonthOffset)
      set(Calendar.DAY_OF_MONTH, selectedDayNumber.coerceIn(1, daysInMonth))
      set(Calendar.HOUR_OF_DAY, 0)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
    }.timeInMillis
  }

  val selectedDayEnd = selectedDayStart + 86400000L
  val selectedDayTransactions = transactions.filter { it.timestamp in selectedDayStart until selectedDayEnd }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text("Calendar", fontWeight = FontWeight.Bold)
        },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        }
      )
    },
    floatingActionButton = {
      FloatingActionButton(
        onClick = { onAddTransactionForDate(selectedDayStart) },
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = Color.White
      ) {
        Icon(imageVector = Icons.Default.Add, contentDescription = "Add for date")
      }
    }
  ) { padding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
        .verticalScroll(rememberScrollState())
        .padding(bottom = 80.dp)
    ) {
      // Month navigation header
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(onClick = { currentMonthOffset-- }) {
          Icon(imageVector = Icons.Default.ArrowBackIosNew, contentDescription = "Previous Month", modifier = Modifier.size(18.dp))
        }

        Text(
          text = currentMonthTitle,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold
        )

        IconButton(onClick = { currentMonthOffset++ }) {
          Icon(imageVector = Icons.Default.ArrowForwardIos, contentDescription = "Next Month", modifier = Modifier.size(18.dp))
        }
      }

      // Summary pills row (Outgoing, Incoming, Net)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        // Outgoing
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = Color(0xFFEF4444).copy(alpha = 0.12f),
          modifier = Modifier.weight(1f)
        ) {
          Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Outgoing", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
              text = "-$currencySymbol${String.format(Locale.getDefault(), "%,.0f", monthExpense)}",
              fontWeight = FontWeight.Bold,
              fontSize = 13.sp,
              color = Color(0xFFEF4444)
            )
          }
        }

        // Incoming
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = Color(0xFF10B981).copy(alpha = 0.12f),
          modifier = Modifier.weight(1f)
        ) {
          Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Incoming", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
              text = "+$currencySymbol${String.format(Locale.getDefault(), "%,.0f", monthIncome)}",
              fontWeight = FontWeight.Bold,
              fontSize = 13.sp,
              color = Color(0xFF10B981)
            )
          }
        }

        // Net
        val netSign = if (monthNet < 0) "-" else if (monthNet > 0) "+" else ""
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
          modifier = Modifier.weight(1f)
        ) {
          Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Net Total", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
              text = "$netSign$currencySymbol${String.format(Locale.getDefault(), "%,.0f", kotlin.math.abs(monthNet))}",
              fontWeight = FontWeight.Bold,
              fontSize = 13.sp,
              color = if (monthNet < 0) Color(0xFFEF4444) else MaterialTheme.colorScheme.primary
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Days of week header
      val dayNames = when (firstDayOfWeek) {
        WeekStartDay.SUNDAY -> listOf("S", "M", "T", "W", "T", "F", "S")
        WeekStartDay.SATURDAY -> listOf("S", "S", "M", "T", "W", "T", "F")
        WeekStartDay.MONDAY -> listOf("M", "T", "W", "T", "F", "S", "S")
      }
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceAround
      ) {
        dayNames.forEach { dayName ->
          Text(
            text = dayName,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(36.dp),
            textAlign = TextAlign.Center
          )
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Calendar Grid (7 columns)
      val totalSlots = leadingEmptyDays + daysInMonth
      val gridRows = (totalSlots + 6) / 7

      Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        for (row in 0 until gridRows) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
          ) {
            for (col in 0 until 7) {
              val slotIndex = row * 7 + col
              val dayNum = slotIndex - leadingEmptyDays + 1

              if (dayNum in 1..daysInMonth) {
                val isSelected = dayNum == selectedDayNumber

                // Check if this day has transactions
                val dayCal = Calendar.getInstance().apply {
                  add(Calendar.MONTH, currentMonthOffset)
                  set(Calendar.DAY_OF_MONTH, dayNum)
                  set(Calendar.HOUR_OF_DAY, 0)
                  set(Calendar.MINUTE, 0)
                }
                val start = dayCal.timeInMillis
                val end = start + 86400000L
                val dayTxs = transactions.filter { it.timestamp in start until end }
                val hasExpense = dayTxs.any { it.type.equals("EXPENSE", ignoreCase = true) }
                val hasIncome = dayTxs.any { it.type.equals("INCOME", ignoreCase = true) }

                Box(
                  modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                      if (isSelected) MaterialTheme.colorScheme.primary
                      else Color.Transparent
                    )
                    .clickable { selectedDayNumber = dayNum },
                  contentAlignment = Alignment.Center
                ) {
                  Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                      text = "$dayNum",
                      fontSize = 14.sp,
                      fontWeight = if (isSelected) FontWeight.Black else FontWeight.Normal,
                      color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                    )

                    // Dots row
                    Row(
                      horizontalArrangement = Arrangement.Center,
                      modifier = Modifier.height(4.dp)
                    ) {
                      if (hasExpense) {
                        Box(
                          modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) Color.White else Color(0xFFEF4444))
                        )
                      }
                      if (hasIncome) {
                        Spacer(modifier = Modifier.width(2.dp))
                        Box(
                          modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) Color.White else Color(0xFF10B981))
                        )
                      }
                    }
                  }
                }
              } else {
                Spacer(modifier = Modifier.size(42.dp))
              }
            }
          }
          Spacer(modifier = Modifier.height(4.dp))
        }
      }

      Spacer(modifier = Modifier.height(20.dp))

      // Selected Day Details Header
      val selectedDayCal = Calendar.getInstance().apply {
        add(Calendar.MONTH, currentMonthOffset)
        set(Calendar.DAY_OF_MONTH, selectedDayNumber.coerceIn(1, daysInMonth))
      }
      val selectedDateText = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(selectedDayCal.time)

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = selectedDateText,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold
        )
        Text(
          text = "${selectedDayTransactions.size} transactions",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      if (selectedDayTransactions.isEmpty()) {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
          )
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            Text(
              text = "No transactions on this day",
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Tap the + button to record an entry for $selectedDateText",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      } else {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          selectedDayTransactions.forEach { tx ->
            val isIncome = tx.type.equals("INCOME", ignoreCase = true)
            val category = categories.find { it.id == tx.categoryId }
            val account = accounts.find { it.id == tx.accountId }

            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
              modifier = Modifier.fillMaxWidth()
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Box(
                  modifier = Modifier
                    .size(40.dp)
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
                    modifier = Modifier.size(20.dp)
                  )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = tx.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                  )
                  Text(
                    text = "${account?.name ?: "Wallet"} • ${tx.note.ifBlank { tx.type }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }

                val sign = if (isIncome) "+" else "-"
                Text(
                  text = "$sign$currencySymbol${String.format(Locale.getDefault(), "%,.0f", tx.amount)}",
                  fontWeight = FontWeight.Black,
                  fontSize = 14.sp,
                  color = if (isIncome) Color(0xFF10B981) else Color(0xFFEF4444)
                )
              }
            }
          }
        }
      }
    }
  }
}
