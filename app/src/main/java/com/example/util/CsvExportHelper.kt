package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.data.model.AccountEntity
import com.example.data.model.CategoryEntity
import com.example.data.model.TransactionEntity
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CsvExportHelper {

  /**
   * Generates a standard RFC 4180 compliant CSV string representing transaction records.
   */
  fun generateCsv(
    transactions: List<TransactionEntity>,
    categories: List<CategoryEntity>,
    accounts: List<AccountEntity>,
    currencySymbol: String
  ): String {
    val categoryMap = categories.associateBy { it.id }
    val accountMap = accounts.associateBy { it.id }

    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.US)

    val sb = StringBuilder()

    // CSV Header row
    sb.append("ID,Date,Time,Title,Type,Category,Amount,Currency,Account,To Account,Note\n")

    val sortedList = transactions.sortedByDescending { it.timestamp }

    for (t in sortedList) {
      val dateStr = dateFormat.format(Date(t.timestamp))
      val timeStr = timeFormat.format(Date(t.timestamp))
      val categoryName = categoryMap[t.categoryId]?.name ?: "Uncategorized"
      val accountName = accountMap[t.accountId]?.name ?: "Default Account"
      val toAccountName = if (t.toAccountId != null) accountMap[t.toAccountId]?.name ?: "" else ""
      val amountStr = String.format(Locale.US, "%.2f", t.amount)

      sb.append(t.id).append(",")
      sb.append(dateStr).append(",")
      sb.append(timeStr).append(",")
      sb.append(escapeCsvField(t.title)).append(",")
      sb.append(escapeCsvField(t.type)).append(",")
      sb.append(escapeCsvField(categoryName)).append(",")
      sb.append(amountStr).append(",")
      sb.append(escapeCsvField(currencySymbol)).append(",")
      sb.append(escapeCsvField(accountName)).append(",")
      sb.append(escapeCsvField(toAccountName)).append(",")
      sb.append(escapeCsvField(t.note))
      sb.append("\n")
    }

    return sb.toString()
  }

  /**
   * Properly escapes CSV fields according to RFC 4180 rules.
   * If the field contains a comma, quote, or newline, it is wrapped in quotes,
   * and internal quotes are doubled.
   */
  fun escapeCsvField(value: String): String {
    if (value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')) {
      return "\"${value.replace("\"", "\"\"")}\""
    }
    return value
  }

  /**
   * Generates a readable default file name with the current date.
   */
  fun getDefaultFileName(): String {
    val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    return "budgetmate_transactions_$dateStr.csv"
  }

  /**
   * Directly saves the CSV file to the public Downloads folder without needing dangerous permissions.
   * Works on Android 10+ (Q+) via MediaStore.Downloads and on older devices via Environment.
   * Returns a Pair of success boolean and user-readable file location.
   */
  fun saveCsvToDownloads(context: Context, csvContent: String, fileName: String = getDefaultFileName()): Pair<Boolean, String> {
    return try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val contentValues = ContentValues().apply {
          put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
          put(MediaStore.MediaColumns.MIME_TYPE, "text/csv")
          put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
        if (uri != null) {
          resolver.openOutputStream(uri)?.use { stream ->
            stream.write(csvContent.toByteArray(Charsets.UTF_8))
            stream.flush()
          }
          Pair(true, "Downloads/$fileName")
        } else {
          saveToAppExternalFiles(context, csvContent, fileName)
        }
      } else {
        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        if (!downloadsDir.exists()) downloadsDir.mkdirs()
        val file = File(downloadsDir, fileName)
        file.writeText(csvContent, Charsets.UTF_8)
        Pair(true, "Downloads/$fileName")
      }
    } catch (e: Exception) {
      e.printStackTrace()
      saveToAppExternalFiles(context, csvContent, fileName)
    }
  }

  private fun saveToAppExternalFiles(context: Context, csvContent: String, fileName: String): Pair<Boolean, String> {
    return try {
      val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
        ?: context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
        ?: context.filesDir
      val file = File(dir, fileName)
      file.writeText(csvContent, Charsets.UTF_8)
      Pair(true, "Documents/$fileName")
    } catch (e: Exception) {
      e.printStackTrace()
      Pair(false, e.localizedMessage ?: "Failed to save file")
    }
  }

  /**
   * Writes the CSV content to a user-chosen Document Uri (from ActivityResultContracts.CreateDocument).
   */
  fun writeCsvToUri(context: Context, uri: Uri, csvContent: String): Boolean {
    return try {
      context.contentResolver.openOutputStream(uri)?.use { outputStream ->
        outputStream.write(csvContent.toByteArray(Charsets.UTF_8))
        outputStream.flush()
      }
      true
    } catch (e: Exception) {
      e.printStackTrace()
      false
    }
  }

  /**
   * Writes the CSV to app cache and launches an ACTION_SEND Intent with FileProvider
   * so users can send or open it in Google Drive, Sheets, Excel, Gmail, etc.
   */
  fun shareCsv(context: Context, csvContent: String, fileName: String = getDefaultFileName()): Boolean {
    return try {
      val exportFile = File(context.cacheDir, fileName)
      exportFile.writeText(csvContent, Charsets.UTF_8)

      val contentUri: Uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        exportFile
      )

      val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/csv"
        putExtra(Intent.EXTRA_STREAM, contentUri)
        putExtra(Intent.EXTRA_SUBJECT, "BudgetMate Transaction Export")
        putExtra(Intent.EXTRA_TEXT, "Here is the transaction history export from BudgetMate ($fileName).")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }

      val chooser = Intent.createChooser(intent, "Export Transactions CSV").apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
      context.startActivity(chooser)
      true
    } catch (e: Exception) {
      e.printStackTrace()
      false
    }
  }

  /**
   * Copies the CSV content directly to the device clipboard.
   */
  fun copyToClipboard(context: Context, csvContent: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clip = ClipData.newPlainText("BudgetMate CSV Export", csvContent)
    clipboard.setPrimaryClip(clip)
  }
}
