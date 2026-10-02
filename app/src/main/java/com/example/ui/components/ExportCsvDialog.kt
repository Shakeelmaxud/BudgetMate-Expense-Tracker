package com.example.ui.components

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Preview
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AccountEntity
import com.example.data.model.CategoryEntity
import com.example.data.model.TransactionEntity
import com.example.util.CsvExportHelper
import java.util.Calendar

enum class ExportDateRange(val label: String) {
  ALL_TIME("All Time"),
  THIS_MONTH("This Month"),
  LAST_30_DAYS("Last 30 Days"),
  THIS_YEAR("This Year")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExportCsvDialog(
  transactions: List<TransactionEntity>,
  categories: List<CategoryEntity>,
  accounts: List<AccountEntity>,
  currencySymbol: String,
  onDismiss: () -> Unit
) {
  val context = LocalContext.current

  var selectedDateRange by remember { mutableStateOf(ExportDateRange.ALL_TIME) }
  var selectedType by remember { mutableStateOf("ALL") }
  var selectedAccountId by remember { mutableStateOf<Long?>(null) }
  var showPreview by remember { mutableStateOf(false) }
  var savedLocation by remember { mutableStateOf<String?>(null) }

  // Filter transactions based on selected criteria
  val filteredTransactions by remember(transactions, selectedDateRange, selectedType, selectedAccountId) {
    derivedStateOf {
      val now = System.currentTimeMillis()
      val cal = Calendar.getInstance()

      val startOfThisMonth = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }.timeInMillis

      val startOfThisYear = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_YEAR, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }.timeInMillis

      val thirtyDaysAgo = now - (30L * 24 * 60 * 60 * 1000)

      transactions.filter { tx ->
        // Date filter
        val matchesDate = when (selectedDateRange) {
          ExportDateRange.ALL_TIME -> true
          ExportDateRange.THIS_MONTH -> tx.timestamp >= startOfThisMonth
          ExportDateRange.LAST_30_DAYS -> tx.timestamp >= thirtyDaysAgo
          ExportDateRange.THIS_YEAR -> tx.timestamp >= startOfThisYear
        }

        // Type filter
        val matchesType = when (selectedType) {
          "ALL" -> true
          else -> tx.type == selectedType
        }

        // Account filter
        val matchesAccount = selectedAccountId == null || tx.accountId == selectedAccountId || tx.toAccountId == selectedAccountId

        matchesDate && matchesType && matchesAccount
      }
    }
  }

  // Precomputed CSV Content
  val csvContent by remember(filteredTransactions, categories, accounts, currencySymbol) {
    derivedStateOf {
      CsvExportHelper.generateCsv(
        transactions = filteredTransactions,
        categories = categories,
        accounts = accounts,
        currencySymbol = currencySymbol
      )
    }
  }

  // System document creation launcher (SAF)
  val createDocumentLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("text/csv")
  ) { uri ->
    if (uri != null) {
      val success = CsvExportHelper.writeCsvToUri(context, uri, csvContent)
      if (success) {
        Toast.makeText(
          context,
          "Saved ${filteredTransactions.size} transactions to CSV file!",
          Toast.LENGTH_LONG
        ).show()
        onDismiss()
      } else {
        Toast.makeText(context, "Failed to write CSV file", Toast.LENGTH_SHORT).show()
      }
    }
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 6.dp,
      modifier = Modifier
        .fillMaxWidth(0.94f)
        .testTag("export_csv_dialog")
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp)
          .verticalScroll(rememberScrollState())
      ) {
        // Dialog Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.TableChart,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = "Export to CSV",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
              )
              Text(
                text = "Spreadsheet-ready financial history",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }

          IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("btn_close_export_dialog")
          ) {
            Icon(Icons.Default.Close, contentDescription = "Close")
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Selected Status Card
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
          ),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Column {
              Text(
                text = "Records to Export",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              Text(
                text = "${filteredTransactions.size} transactions",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
              )
            }

            val totalVolume = filteredTransactions.sumOf { it.amount }
            Column(horizontalAlignment = Alignment.End) {
              Text(
                text = "Total Volume",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              Text(
                text = "$currencySymbol${String.format(java.util.Locale.US, "%,.2f", totalVolume)}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 1. Date Range Section
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            Icons.Default.DateRange,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Time Period",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
          )
        }
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          ExportDateRange.values().forEach { range ->
            val isSelected = selectedDateRange == range
            FilterChip(
              selected = isSelected,
              onClick = { selectedDateRange = range },
              label = { Text(range.label, fontSize = 12.sp) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
              ),
              modifier = Modifier.testTag("export_range_${range.name}")
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 2. Transaction Type Section
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            Icons.Default.FilterList,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Transaction Type",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
          )
        }
        Spacer(modifier = Modifier.height(6.dp))
        val typeOptions = listOf(
          "ALL" to "All Types",
          "EXPENSE" to "Expenses",
          "INCOME" to "Income",
          "TRANSFER" to "Transfers"
        )
        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          typeOptions.forEach { (typeKey, label) ->
            val isSelected = selectedType == typeKey
            FilterChip(
              selected = isSelected,
              onClick = { selectedType = typeKey },
              label = { Text(label, fontSize = 12.sp) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
              ),
              modifier = Modifier.testTag("export_type_$typeKey")
            )
          }
        }

        // 3. Optional Account Filter (if accounts exist)
        if (accounts.isNotEmpty()) {
          Spacer(modifier = Modifier.height(14.dp))
          Text(
            text = "Filter by Account",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
          )
          Spacer(modifier = Modifier.height(6.dp))
          FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            val isAllSelected = selectedAccountId == null
            FilterChip(
              selected = isAllSelected,
              onClick = { selectedAccountId = null },
              label = { Text("All Accounts", fontSize = 12.sp) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
              )
            )

            accounts.forEach { acc ->
              val isSelected = selectedAccountId == acc.id
              FilterChip(
                selected = isSelected,
                onClick = { selectedAccountId = acc.id },
                label = { Text(acc.name, fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primary,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                )
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(12.dp))

        // Preview Toggle
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clickable { showPreview = !showPreview }
            .padding(vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              Icons.Default.Preview,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.secondary,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = if (showPreview) "Hide CSV Preview" else "View CSV Preview",
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.secondary
            )
          }
          Text(
            text = if (showPreview) "▲" else "▼",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.secondary
          )
        }

        AnimatedVisibility(visible = showPreview) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 8.dp)
          ) {
            val previewLines = csvContent.lines().take(6).joinToString("\n")
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
              modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                .padding(8.dp)
            ) {
              Box(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                Text(
                  text = previewLines + if (csvContent.lines().size > 6) "\n... (+ ${csvContent.lines().size - 6} more rows)" else "",
                  fontFamily = FontFamily.Monospace,
                  fontSize = 11.sp,
                  lineHeight = 16.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Success state banner if already saved
        if (savedLocation != null) {
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
              containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
            ),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Text(
                text = "✓ CSV Exported Successfully!",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.primary
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "$savedLocation",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              Spacer(modifier = Modifier.height(14.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
              ) {
                Button(
                  onClick = { CsvExportHelper.shareCsv(context, csvContent) },
                  modifier = Modifier.weight(1f),
                  shape = RoundedCornerShape(12.dp)
                ) {
                  Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Share / Open", fontSize = 13.sp)
                }
                OutlinedButton(
                  onClick = onDismiss,
                  modifier = Modifier.weight(1f),
                  shape = RoundedCornerShape(12.dp)
                ) {
                  Text("Done", fontSize = 13.sp)
                }
              }
            }
          }
        } else {
          // Action Buttons: Save to File & Share CSV
          Button(
            onClick = {
              if (filteredTransactions.isEmpty()) {
                Toast.makeText(context, "No transactions match your export filter.", Toast.LENGTH_SHORT).show()
                return@Button
              }
              val (ok, location) = CsvExportHelper.saveCsvToDownloads(context, csvContent)
              if (ok) {
                savedLocation = location
                Toast.makeText(context, "Saved to $location", Toast.LENGTH_LONG).show()
              } else {
                val shared = CsvExportHelper.shareCsv(context, csvContent)
                if (!shared) {
                  CsvExportHelper.copyToClipboard(context, csvContent)
                  Toast.makeText(context, "CSV copied to clipboard!", Toast.LENGTH_SHORT).show()
                }
              }
            },
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .testTag("btn_save_csv_file"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
          ) {
            Icon(Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Save CSV to Downloads",
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            // Share Button
            OutlinedButton(
              onClick = {
                if (filteredTransactions.isEmpty()) {
                  Toast.makeText(context, "No transactions to share.", Toast.LENGTH_SHORT).show()
                  return@OutlinedButton
                }
                CsvExportHelper.shareCsv(context, csvContent)
              },
              modifier = Modifier
                .weight(1f)
                .height(46.dp)
                .testTag("btn_share_csv"),
              shape = RoundedCornerShape(12.dp)
            ) {
              Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Share CSV", fontSize = 13.sp)
            }

            // Copy Button
            OutlinedButton(
              onClick = {
                if (filteredTransactions.isEmpty()) {
                  Toast.makeText(context, "No transactions to copy.", Toast.LENGTH_SHORT).show()
                  return@OutlinedButton
                }
                CsvExportHelper.copyToClipboard(context, csvContent)
                Toast.makeText(context, "CSV copied to clipboard!", Toast.LENGTH_SHORT).show()
              },
              modifier = Modifier
                .weight(1f)
                .height(46.dp)
                .testTag("btn_copy_csv"),
              shape = RoundedCornerShape(12.dp)
            ) {
              Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Copy", fontSize = 13.sp)
            }
          }

          Spacer(modifier = Modifier.height(6.dp))

          // Optional custom folder picker (SAF)
          TextButton(
            onClick = {
              if (filteredTransactions.isEmpty()) {
                Toast.makeText(context, "No transactions match your export filter.", Toast.LENGTH_SHORT).show()
                return@TextButton
              }
              try {
                createDocumentLauncher.launch(CsvExportHelper.getDefaultFileName())
              } catch (e: Exception) {
                val (ok, location) = CsvExportHelper.saveCsvToDownloads(context, csvContent)
                if (ok) {
                  savedLocation = location
                  Toast.makeText(context, "Saved to $location", Toast.LENGTH_LONG).show()
                }
              }
            },
            modifier = Modifier.fillMaxWidth()
          ) {
            Text(
              text = "Choose custom folder with file picker...",
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }
    }
  }
}
