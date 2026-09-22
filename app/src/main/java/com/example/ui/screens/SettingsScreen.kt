package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AppThemePalette
import com.example.ui.viewmodel.ThemeMode
import com.example.ui.viewmodel.WeekStartDay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
  currentThemeMode: ThemeMode,
  currentPalette: AppThemePalette = AppThemePalette.EMERALD,
  currencySymbol: String,
  firstDayOfWeek: WeekStartDay = WeekStartDay.MONDAY,
  reminderEnabled: Boolean = true,
  reminderHour: Int = 20,
  reminderMinute: Int = 0,
  onBack: () -> Unit,
  onThemeChange: (ThemeMode) -> Unit,
  onPaletteChange: (AppThemePalette) -> Unit = {},
  onCurrencyChange: (String) -> Unit,
  onFirstDayOfWeekChange: (WeekStartDay) -> Unit = {},
  onSetReminderTime: (Int, Int) -> Unit = { _, _ -> },
  onSetReminderEnabled: (Boolean) -> Unit = {},
  onOpenAbout: () -> Unit,
  onResetAllData: () -> Unit,
  onOpenExportCsv: () -> Unit = {}
) {
  val context = LocalContext.current
  var showResetConfirmDialog by remember { mutableStateOf(false) }
  var showCurrencyDialog by remember { mutableStateOf(false) }
  var showPaletteDialog by remember { mutableStateOf(false) }
  var showFirstDayDialog by remember { mutableStateOf(false) }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Settings", fontWeight = FontWeight.Bold) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
        .padding(horizontal = 16.dp, vertical = 8.dp)
        .padding(bottom = 40.dp)
    ) {
      // 1. Theme & Appearance
      SettingsSectionHeader(title = "Appearance & Theme")

      SettingsTile(
        title = "Dark Mode",
        subtitle = when (currentThemeMode) {
          ThemeMode.SYSTEM -> "Follow system default"
          ThemeMode.LIGHT -> "Light theme"
          ThemeMode.DARK -> "Dark theme"
        },
        icon = Icons.Default.DarkMode,
        onClick = {
          val next = when (currentThemeMode) {
            ThemeMode.SYSTEM -> ThemeMode.DARK
            ThemeMode.DARK -> ThemeMode.LIGHT
            ThemeMode.LIGHT -> ThemeMode.SYSTEM
          }
          onThemeChange(next)
        }
      )

      SettingsTile(
        title = "Theme Palette",
        subtitle = "${currentPalette.displayName} (Tap to change)",
        icon = Icons.Default.Palette,
        onClick = { showPaletteDialog = true }
      )

      Spacer(modifier = Modifier.height(16.dp))

      // 2. Localization & Currency
      SettingsSectionHeader(title = "Localization")

      SettingsTile(
        title = "Currency Symbol",
        subtitle = "Current: $currencySymbol (Tap to change)",
        icon = Icons.Default.AttachMoney,
        onClick = { showCurrencyDialog = true }
      )

      SettingsTile(
        title = "First Day of Week",
        subtitle = "Starts on ${firstDayOfWeek.displayName} (Tap to change)",
        icon = Icons.Default.Language,
        onClick = { showFirstDayDialog = true }
      )

      Spacer(modifier = Modifier.height(16.dp))

      // 3. Notifications & Reminders
      SettingsSectionHeader(title = "Reminders & Alerts")

      val amPm = if (reminderHour >= 12) "PM" else "AM"
      val displayHour = when {
        reminderHour == 0 -> 12
        reminderHour > 12 -> reminderHour - 12
        else -> reminderHour
      }
      val formattedTime = String.format("%d:%02d %s", displayHour, reminderMinute, amPm)

      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 4.dp)
          .clickable {
            TimePickerDialog(
              context,
              { _, selectedHour, selectedMinute ->
                onSetReminderTime(selectedHour, selectedMinute)
                val newAmPm = if (selectedHour >= 12) "PM" else "AM"
                val newDisplayHour = when {
                  selectedHour == 0 -> 12
                  selectedHour > 12 -> selectedHour - 12
                  else -> selectedHour
                }
                val formatted = String.format("%d:%02d %s", newDisplayHour, selectedMinute, newAmPm)
                Toast.makeText(context, "Daily reminder set for $formatted", Toast.LENGTH_SHORT).show()
              },
              reminderHour,
              reminderMinute,
              false
            ).show()
          }
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Default.Notifications,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
              Text("Daily Transaction Reminder", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
              Text(
                if (reminderEnabled) "Remind daily at $formattedTime (Tap to change time)"
                else "Reminder turned off (Toggle switch to enable)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
          Switch(
            checked = reminderEnabled,
            onCheckedChange = { onSetReminderEnabled(it) }
          )
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // 4. Data & Backups
      SettingsSectionHeader(title = "Data Management")

      SettingsTile(
        title = "Export to CSV Spreadsheet",
        subtitle = "Save or share full transaction history as a .csv file",
        icon = Icons.Default.TableChart,
        onClick = onOpenExportCsv
      )

      SettingsTile(
        title = "Reset All Data to Zero",
        subtitle = "Wipes balance and resets records (Starts clean with zero)",
        icon = Icons.Default.DeleteForever,
        isDestructive = true,
        onClick = { showResetConfirmDialog = true }
      )

      Spacer(modifier = Modifier.height(16.dp))

      // 5. About & Developer
      SettingsSectionHeader(title = "About")

      SettingsTile(
        title = "Developer & App Info",
        subtitle = "Shakeel Ahmad • Pakistan • Free Forever",
        icon = Icons.Default.Info,
        onClick = onOpenAbout
      )
    }
  }

  // Currency Dialog
  if (showCurrencyDialog) {
    var symbolInput by remember { mutableStateOf(currencySymbol) }
    val presetSymbols = listOf("Rs", "PKR", "$", "€", "£", "₹", "¥", "AED", "SAR")

    AlertDialog(
      onDismissRequest = { showCurrencyDialog = false },
      title = { Text("Select Currency Symbol", fontWeight = FontWeight.Bold) },
      text = {
        Column(modifier = Modifier.fillMaxWidth()) {
          Text("Select common currency or enter custom symbol:", style = MaterialTheme.typography.bodySmall)
          Spacer(modifier = Modifier.height(12.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            presetSymbols.take(5).forEach { sym ->
              FilterChip(
                selected = symbolInput == sym,
                onClick = { symbolInput = sym },
                label = { Text(sym, fontWeight = FontWeight.Bold) }
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            presetSymbols.drop(5).forEach { sym ->
              FilterChip(
                selected = symbolInput == sym,
                onClick = { symbolInput = sym },
                label = { Text(sym, fontWeight = FontWeight.Bold) }
              )
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          OutlinedTextField(
            value = symbolInput,
            onValueChange = { symbolInput = it },
            label = { Text("Custom Currency (e.g. Rs, PKR)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (symbolInput.isNotBlank()) {
              onCurrencyChange(symbolInput.trim())
            }
            showCurrencyDialog = false
          }
        ) {
          Text("Set Currency")
        }
      },
      dismissButton = {
        TextButton(onClick = { showCurrencyDialog = false }) {
          Text("Cancel")
        }
      }
    )
  }

  // Theme Palette Selection Dialog
  if (showPaletteDialog) {
    AlertDialog(
      onDismissRequest = { showPaletteDialog = false },
      title = { Text("Choose Theme Palette", fontWeight = FontWeight.Bold) },
      text = {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          AppThemePalette.values().forEach { palette ->
            val isSelected = palette == currentPalette
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
              else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  onPaletteChange(palette)
                  showPaletteDialog = false
                }
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Box(
                    modifier = Modifier
                      .size(24.dp)
                      .clip(CircleShape)
                      .background(palette.primaryColor)
                  )
                  Spacer(modifier = Modifier.width(12.dp))
                  Text(
                    text = palette.displayName,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 15.sp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                  )
                }

                Icon(
                  imageVector = if (isSelected) Icons.Default.RadioButtonChecked else Icons.Default.RadioButtonUnchecked,
                  contentDescription = null,
                  tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                  modifier = Modifier.size(20.dp)
                )
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showPaletteDialog = false }) {
          Text("Done")
        }
      }
    )
  }

  // First Day of Week Selection Dialog
  if (showFirstDayDialog) {
    AlertDialog(
      onDismissRequest = { showFirstDayDialog = false },
      title = { Text("First Day of Week", fontWeight = FontWeight.Bold) },
      text = {
        Column(modifier = Modifier.fillMaxWidth()) {
          Text(
            text = "Select which day starts the week for calendars and weekly budgeting:",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Spacer(modifier = Modifier.height(12.dp))

          WeekStartDay.values().forEach { day ->
            val isSelected = (day == firstDayOfWeek)
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                      else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .clickable {
                  onFirstDayOfWeekChange(day)
                  Toast.makeText(context, "First day of week set to ${day.displayName}", Toast.LENGTH_SHORT).show()
                  showFirstDayDialog = false
                }
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Text(
                  text = day.displayName,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                  fontSize = 15.sp,
                  color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
                Icon(
                  imageVector = if (isSelected) Icons.Default.RadioButtonChecked else Icons.Default.RadioButtonUnchecked,
                  contentDescription = null,
                  tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                  modifier = Modifier.size(20.dp)
                )
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showFirstDayDialog = false }) {
          Text("Close")
        }
      }
    )
  }
}

@Composable
fun SettingsSectionHeader(title: String) {
  Text(
    text = title,
    style = MaterialTheme.typography.labelLarge,
    color = MaterialTheme.colorScheme.primary,
    fontWeight = FontWeight.Bold,
    modifier = Modifier.padding(vertical = 6.dp)
  )
}

@Composable
fun SettingsTile(
  title: String,
  subtitle: String,
  icon: ImageVector,
  isDestructive: Boolean = false,
  onClick: () -> Unit
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 4.dp)
      .clickable { onClick() }
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(24.dp)
      )
      Spacer(modifier = Modifier.width(16.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          fontWeight = FontWeight.SemiBold,
          fontSize = 15.sp,
          color = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
      Icon(
        imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.outline,
        modifier = Modifier.size(14.dp)
      )
    }
  }
}
