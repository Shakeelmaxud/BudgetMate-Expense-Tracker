package com.example

import com.example.data.model.AccountEntity
import com.example.data.model.CategoryEntity
import com.example.data.model.TransactionEntity
import com.example.ui.components.CategoryIconHelper
import com.example.util.CsvExportHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CashewLogicTest {
  @Test
  fun testCurrencyFormatting() {
    val formatted = CategoryIconHelper.formatCurrency(1234.56, "$")
    assertEquals("$1,234.56", formatted)
  }

  @Test
  fun testZeroCurrencyFormatting() {
    val formatted = CategoryIconHelper.formatCurrency(0.0, "$")
    assertEquals("$0.00", formatted)
  }

  @Test
  fun testDateGroupFormattingForNow() {
    val now = System.currentTimeMillis()
    val group = CategoryIconHelper.formatDateGroup(now)
    assertEquals("Today", group)
  }

  @Test
  fun testTotalBalanceCalculationWithEmptyAccounts() {
    val accounts = emptyList<AccountEntity>()
    val total = accounts.sumOf { it.balance }
    assertEquals(0.0, total, 0.001)
  }

  @Test
  fun testTotalBalanceCalculationWithZeroBalanceAccount() {
    val accounts = listOf(
      AccountEntity(id = 1, name = "Primary Wallet", balance = 0.0, currency = "$", accountType = "Cash", colorHex = 0xFF00796BL)
    )
    val total = accounts.sumOf { it.balance }
    assertEquals(0.0, total, 0.001)
  }

  @Test
  fun testNetWorthAndTotalsWhenFreshlyInstalled() {
    val accounts = listOf(
      AccountEntity(id = 1, name = "Primary Wallet", balance = 0.0, currency = "$", accountType = "Cash", colorHex = 0xFF00796BL)
    )
    val transactions = emptyList<TransactionEntity>()
    val totalNetWorth = accounts.sumOf { it.balance }
    val totalExpense = transactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }
    val totalIncome = transactions.filter { it.type == "INCOME" }.sumOf { it.amount }

    assertEquals(0.0, totalNetWorth, 0.001)
    assertEquals(0.0, totalExpense, 0.001)
    assertEquals(0.0, totalIncome, 0.001)
  }

  @Test
  fun testCategorySeparationByExpenseAndIncome() {
    val categories = listOf(
      CategoryEntity(id = 1, name = "Groceries", isIncome = false, colorHex = 0xFF10B981L, iconName = "shopping_cart"),
      CategoryEntity(id = 2, name = "Dining", isIncome = false, colorHex = 0xFFF97316L, iconName = "restaurant"),
      CategoryEntity(id = 3, name = "Salary", isIncome = true, colorHex = 0xFF059669L, iconName = "payments"),
      CategoryEntity(id = 4, name = "Bonus", isIncome = true, colorHex = 0xFF0D9488L, iconName = "work")
    )

    val expenseTypes = categories.filter { !it.isIncome }
    val incomeTypes = categories.filter { it.isIncome }

    assertEquals(2, expenseTypes.size)
    assertEquals(2, incomeTypes.size)
    assertTrue(expenseTypes.any { it.name == "Groceries" })
    assertTrue(incomeTypes.any { it.name == "Salary" })
  }

  @Test
  fun testCategoryIconHelperFallback() {
    val icon = CategoryIconHelper.getIconForName("unknown_custom_icon")
    assertNotNull(icon)
  }

  @Test
  fun testCsvExportHeaderAndContent() {
    val categories = listOf(
      CategoryEntity(id = 1, name = "Food & Dining", isIncome = false, colorHex = 0xFFF97316L, iconName = "restaurant")
    )
    val accounts = listOf(
      AccountEntity(id = 10, name = "Main Bank", balance = 500.0, currency = "$", accountType = "Bank", colorHex = 0xFF00796BL)
    )
    val transactions = listOf(
      TransactionEntity(
        id = 1,
        title = "Grocery \"Special\", Items",
        amount = 45.50,
        type = "EXPENSE",
        categoryId = 1,
        accountId = 10,
        timestamp = 1700000000000L,
        note = "Milk, Eggs & Bread"
      )
    )

    val csv = CsvExportHelper.generateCsv(transactions, categories, accounts, "$")
    val lines = csv.trim().split("\n")

    // Check header
    assertEquals("ID,Date,Time,Title,Type,Category,Amount,Currency,Account,To Account,Note", lines[0])
    // Check row count (1 header + 1 transaction row)
    assertEquals(2, lines.size)
    // Verify escaping of commas and quotes
    assertTrue(lines[1].contains("\"Grocery \"\"Special\"\", Items\""))
    assertTrue(lines[1].contains("Food & Dining"))
    assertTrue(lines[1].contains("Main Bank"))
    assertTrue(lines[1].contains("45.50"))
    assertTrue(lines[1].contains("\"Milk, Eggs & Bread\""))
  }

  @Test
  fun testCsvExportEmptyTransactions() {
    val csv = CsvExportHelper.generateCsv(
      emptyList<TransactionEntity>(),
      emptyList<CategoryEntity>(),
      emptyList<AccountEntity>(),
      "$"
    )
    val lines = csv.trim().split("\n")
    assertEquals(1, lines.size)
    assertEquals("ID,Date,Time,Title,Type,Category,Amount,Currency,Account,To Account,Note", lines[0])
  }
}
