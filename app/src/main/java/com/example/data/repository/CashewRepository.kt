package com.example.data.repository

import android.content.Context
import com.example.data.local.AccountDao
import com.example.data.local.ActivityLogDao
import com.example.data.local.BudgetDao
import com.example.data.local.CategoryDao
import com.example.data.local.GoalDao
import com.example.data.local.LoanDao
import com.example.data.local.ScheduledDao
import com.example.data.local.SubscriptionDao
import com.example.data.local.TransactionDao
import com.example.data.model.AccountEntity
import com.example.data.model.ActivityLogEntity
import com.example.data.model.BudgetEntity
import com.example.data.model.CategoryEntity
import com.example.data.model.GoalEntity
import com.example.data.model.LoanEntity
import com.example.data.model.ScheduledEntity
import com.example.data.model.SubscriptionEntity
import com.example.data.model.TransactionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class CashewRepository(
  private val accountDao: AccountDao,
  private val categoryDao: CategoryDao,
  private val transactionDao: TransactionDao,
  private val budgetDao: BudgetDao,
  private val goalDao: GoalDao,
  private val subscriptionDao: SubscriptionDao,
  private val scheduledDao: ScheduledDao,
  private val loanDao: LoanDao,
  private val activityLogDao: ActivityLogDao
) {
  val allAccounts: Flow<List<AccountEntity>> = accountDao.getAllAccounts()
  val allCategories: Flow<List<CategoryEntity>> = categoryDao.getAllCategories()
  val allTransactions: Flow<List<TransactionEntity>> = transactionDao.getAllTransactions()
  val allBudgets: Flow<List<BudgetEntity>> = budgetDao.getAllBudgets()
  val allGoals: Flow<List<GoalEntity>> = goalDao.getAllGoals()
  val allSubscriptions: Flow<List<SubscriptionEntity>> = subscriptionDao.getAllSubscriptions()
  val allScheduled: Flow<List<ScheduledEntity>> = scheduledDao.getAllScheduled()
  val allLoans: Flow<List<LoanEntity>> = loanDao.getAllLoans()
  val allLogs: Flow<List<ActivityLogEntity>> = activityLogDao.getAllLogs()

  companion object {
    private const val PREFS_NAME = "cashew_app_prefs"
    private const val KEY_ZERO_INIT_COMPLETED = "has_initialized_cash_bank_v4"
  }

  suspend fun initializeDefaultDataIfEmpty(context: Context) = withContext(Dispatchers.IO) {
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val hasInitialized = prefs.getBoolean(KEY_ZERO_INIT_COMPLETED, false)

    // Ensure categories exist (categories are reference labels, not user financial balances)
    val existingCategories = categoryDao.getAllCategories().first()
    if (existingCategories.isEmpty()) {
      val defaultCategories = listOf(
        CategoryEntity(id = 1, name = "Groceries", isIncome = false, colorHex = 0xFF10B981L, iconName = "shopping_cart"),
        CategoryEntity(id = 2, name = "Dining & Cafes", isIncome = false, colorHex = 0xFFF97316L, iconName = "restaurant"),
        CategoryEntity(id = 3, name = "Transport", isIncome = false, colorHex = 0xFF3B82F6L, iconName = "directions_car"),
        CategoryEntity(id = 4, name = "Shopping", isIncome = false, colorHex = 0xFFEC4899L, iconName = "shopping_bag"),
        CategoryEntity(id = 5, name = "Entertainment", isIncome = false, colorHex = 0xFF8B5CF6L, iconName = "movie"),
        CategoryEntity(id = 6, name = "Housing & Bills", isIncome = false, colorHex = 0xFF64748BL, iconName = "home"),
        CategoryEntity(id = 7, name = "Health & Care", isIncome = false, colorHex = 0xFFEF4444L, iconName = "favorite"),
        CategoryEntity(id = 8, name = "Salary", isIncome = true, colorHex = 0xFF059669L, iconName = "payments"),
        CategoryEntity(id = 9, name = "Freelance & Bonus", isIncome = true, colorHex = 0xFF0D9488L, iconName = "work"),
        CategoryEntity(id = 10, name = "Investments", isIncome = true, colorHex = 0xFF6366F1L, iconName = "trending_up")
      )
      categoryDao.insertCategories(defaultCategories)
    }

    val currentAccounts = accountDao.getAllAccounts().first()
    val needsCashBankInit = !hasInitialized || currentAccounts.isEmpty() ||
      (currentAccounts.size == 1 && currentAccounts[0].name == "Primary Wallet")

    if (needsCashBankInit) {
      if (currentAccounts.isEmpty() || (currentAccounts.size == 1 && currentAccounts[0].name == "Primary Wallet")) {
        // Replace with Cash and Bank starter accounts with 0.00 balance
        accountDao.deleteAllAccounts()
        accountDao.insertAccount(
          AccountEntity(
            id = 1,
            name = "Cash",
            balance = 0.0,
            currency = "$",
            accountType = "Cash",
            colorHex = 0xFF10B981L
          )
        )
        accountDao.insertAccount(
          AccountEntity(
            id = 2,
            name = "Bank",
            balance = 0.0,
            currency = "$",
            accountType = "Bank",
            colorHex = 0xFF00796BL
          )
        )
      }
      prefs.edit().putBoolean(KEY_ZERO_INIT_COMPLETED, true).apply()
    }
  }

  suspend fun resetAllDataToZero() = withContext(Dispatchers.IO) {
    transactionDao.deleteAllTransactions()
    budgetDao.deleteAllBudgets()
    goalDao.deleteAllGoals()
    accountDao.deleteAllAccounts()

    // Start with Cash and Bank at zero balance
    accountDao.insertAccount(
      AccountEntity(
        id = 1,
        name = "Cash",
        balance = 0.0,
        currency = "$",
        accountType = "Cash",
        colorHex = 0xFF10B981L
      )
    )
    accountDao.insertAccount(
      AccountEntity(
        id = 2,
        name = "Bank",
        balance = 0.0,
        currency = "$",
        accountType = "Bank",
        colorHex = 0xFF00796BL
      )
    )
  }

  suspend fun addTransaction(transaction: TransactionEntity) = withContext(Dispatchers.IO) {
    val txId = transactionDao.insertTransaction(transaction)

    // Adjust account balances
    when (transaction.type) {
      "EXPENSE" -> {
        val account = accountDao.getAccountById(transaction.accountId)
        if (account != null) {
          accountDao.updateAccount(account.copy(balance = account.balance - transaction.amount))
        }
      }
      "INCOME" -> {
        val account = accountDao.getAccountById(transaction.accountId)
        if (account != null) {
          accountDao.updateAccount(account.copy(balance = account.balance + transaction.amount))
        }
      }
      "TRANSFER" -> {
        val fromAccount = accountDao.getAccountById(transaction.accountId)
        if (fromAccount != null) {
          accountDao.updateAccount(fromAccount.copy(balance = fromAccount.balance - transaction.amount))
        }
        val toId = transaction.toAccountId
        if (toId != null) {
          val toAccount = accountDao.getAccountById(toId)
          if (toAccount != null) {
            accountDao.updateAccount(toAccount.copy(balance = toAccount.balance + transaction.amount))
          }
        }
      }
    }
    activityLogDao.insertLog(
      ActivityLogEntity(
        action = "ADDED",
        entityType = "TRANSACTION",
        title = transaction.title,
        amount = transaction.amount,
        details = "${transaction.type} • ${transaction.note.ifBlank { "Recorded" }}"
      )
    )
    txId
  }

  suspend fun deleteTransaction(transaction: TransactionEntity) = withContext(Dispatchers.IO) {
    // Reverse account balance adjustment
    when (transaction.type) {
      "EXPENSE" -> {
        val account = accountDao.getAccountById(transaction.accountId)
        if (account != null) {
          accountDao.updateAccount(account.copy(balance = account.balance + transaction.amount))
        }
      }
      "INCOME" -> {
        val account = accountDao.getAccountById(transaction.accountId)
        if (account != null) {
          accountDao.updateAccount(account.copy(balance = account.balance - transaction.amount))
        }
      }
      "TRANSFER" -> {
        val fromAccount = accountDao.getAccountById(transaction.accountId)
        if (fromAccount != null) {
          accountDao.updateAccount(fromAccount.copy(balance = fromAccount.balance + transaction.amount))
        }
        val toId = transaction.toAccountId
        if (toId != null) {
          val toAccount = accountDao.getAccountById(toId)
          if (toAccount != null) {
            accountDao.updateAccount(toAccount.copy(balance = toAccount.balance - transaction.amount))
          }
        }
      }
    }
    transactionDao.deleteTransaction(transaction)

    activityLogDao.insertLog(
      ActivityLogEntity(
        action = "DELETED",
        entityType = "TRANSACTION",
        title = transaction.title,
        amount = transaction.amount,
        details = "${transaction.type} • Tap Restore to recover",
        canRestore = true,
        payloadJson = "${transaction.id}|${transaction.title}|${transaction.amount}|${transaction.type}|${transaction.categoryId}|${transaction.accountId}|${transaction.toAccountId ?: -1}|${transaction.timestamp}|${transaction.note}"
      )
    )
  }

  suspend fun updateTransaction(oldTx: TransactionEntity, newTx: TransactionEntity) = withContext(Dispatchers.IO) {
    // 1. Revert effect of old transaction
    when (oldTx.type) {
      "EXPENSE" -> {
        val account = accountDao.getAccountById(oldTx.accountId)
        if (account != null) {
          accountDao.updateAccount(account.copy(balance = account.balance + oldTx.amount))
        }
      }
      "INCOME" -> {
        val account = accountDao.getAccountById(oldTx.accountId)
        if (account != null) {
          accountDao.updateAccount(account.copy(balance = account.balance - oldTx.amount))
        }
      }
      "TRANSFER" -> {
        val fromAccount = accountDao.getAccountById(oldTx.accountId)
        if (fromAccount != null) {
          accountDao.updateAccount(fromAccount.copy(balance = fromAccount.balance + oldTx.amount))
        }
        val toId = oldTx.toAccountId
        if (toId != null) {
          val toAccount = accountDao.getAccountById(toId)
          if (toAccount != null) {
            accountDao.updateAccount(toAccount.copy(balance = toAccount.balance - oldTx.amount))
          }
        }
      }
    }

    // 2. Apply effect of new transaction
    when (newTx.type) {
      "EXPENSE" -> {
        val account = accountDao.getAccountById(newTx.accountId)
        if (account != null) {
          accountDao.updateAccount(account.copy(balance = account.balance - newTx.amount))
        }
      }
      "INCOME" -> {
        val account = accountDao.getAccountById(newTx.accountId)
        if (account != null) {
          accountDao.updateAccount(account.copy(balance = account.balance + newTx.amount))
        }
      }
      "TRANSFER" -> {
        val fromAccount = accountDao.getAccountById(newTx.accountId)
        if (fromAccount != null) {
          accountDao.updateAccount(fromAccount.copy(balance = fromAccount.balance - newTx.amount))
        }
        val toId = newTx.toAccountId
        if (toId != null) {
          val toAccount = accountDao.getAccountById(toId)
          if (toAccount != null) {
            accountDao.updateAccount(toAccount.copy(balance = toAccount.balance + newTx.amount))
          }
        }
      }
    }

    // 3. Update transaction record
    transactionDao.updateTransaction(newTx)

    // 4. Log the edit
    activityLogDao.insertLog(
      ActivityLogEntity(
        action = "EDITED",
        entityType = "TRANSACTION",
        title = newTx.title,
        amount = newTx.amount,
        details = "${newTx.type} • Updated details"
      )
    )
  }

  suspend fun addAccount(account: AccountEntity) = withContext(Dispatchers.IO) {
    accountDao.insertAccount(account)
  }

  suspend fun updateAccount(account: AccountEntity) = withContext(Dispatchers.IO) {
    accountDao.updateAccount(account)
  }

  suspend fun deleteAccount(account: AccountEntity) = withContext(Dispatchers.IO) {
    // Clean up any transactions tied to this account so there are no dangling records
    transactionDao.deleteTransactionsByAccountId(account.id)
    accountDao.deleteAccount(account)
  }

  suspend fun addCategory(category: CategoryEntity) = withContext(Dispatchers.IO) {
    categoryDao.insertCategory(category)
  }

  suspend fun deleteCategory(category: CategoryEntity) = withContext(Dispatchers.IO) {
    categoryDao.deleteCategory(category)
  }

  suspend fun addBudget(budget: BudgetEntity) = withContext(Dispatchers.IO) {
    budgetDao.insertBudget(budget)
  }

  suspend fun updateBudget(budget: BudgetEntity) = withContext(Dispatchers.IO) {
    budgetDao.updateBudget(budget)
  }

  suspend fun deleteBudget(budget: BudgetEntity) = withContext(Dispatchers.IO) {
    budgetDao.deleteBudget(budget)
  }

  suspend fun addGoal(goal: GoalEntity) = withContext(Dispatchers.IO) {
    goalDao.insertGoal(goal)
  }

  suspend fun updateGoal(goal: GoalEntity) = withContext(Dispatchers.IO) {
    goalDao.updateGoal(goal)
  }

  suspend fun deleteGoal(goal: GoalEntity) = withContext(Dispatchers.IO) {
    goalDao.deleteGoal(goal)
  }

  suspend fun contributeToGoal(goalId: Long, amount: Double, fromAccountId: Long) = withContext(Dispatchers.IO) {
    val goals = goalDao.getAllGoals().first()
    val goal = goals.find { it.id == goalId } ?: return@withContext
    val newAmount = (goal.currentAmount + amount).coerceAtMost(goal.targetAmount * 2)
    goalDao.updateGoal(goal.copy(currentAmount = newAmount))

    // Record as transfer / expense towards goal
    addTransaction(
      TransactionEntity(
        title = "Contribution: ${goal.name}",
        amount = amount,
        type = "EXPENSE",
        categoryId = 0,
        accountId = fromAccountId,
        note = "Added savings to goal"
      )
    )
  }

  // Subscription operations
  suspend fun addSubscription(subscription: SubscriptionEntity) = withContext(Dispatchers.IO) {
    subscriptionDao.insertSubscription(subscription)
    activityLogDao.insertLog(
      ActivityLogEntity(
        action = "ADDED",
        entityType = "SUBSCRIPTION",
        title = subscription.title,
        amount = subscription.amount,
        details = "Billing cycle: ${subscription.billingCycle}"
      )
    )
  }

  suspend fun deleteSubscription(subscription: SubscriptionEntity) = withContext(Dispatchers.IO) {
    subscriptionDao.deleteSubscription(subscription)
  }

  // Scheduled transaction operations
  suspend fun addScheduled(scheduled: ScheduledEntity) = withContext(Dispatchers.IO) {
    scheduledDao.insertScheduled(scheduled)
    activityLogDao.insertLog(
      ActivityLogEntity(
        action = "ADDED",
        entityType = "SCHEDULED",
        title = scheduled.title,
        amount = scheduled.amount,
        details = "Due date scheduled"
      )
    )
  }

  suspend fun deleteScheduled(scheduled: ScheduledEntity) = withContext(Dispatchers.IO) {
    scheduledDao.deleteScheduled(scheduled)
  }

  suspend fun payScheduled(scheduled: ScheduledEntity) = withContext(Dispatchers.IO) {
    // Record as transaction
    addTransaction(
      TransactionEntity(
        title = scheduled.title,
        amount = scheduled.amount,
        type = scheduled.type,
        categoryId = scheduled.categoryId,
        accountId = scheduled.accountId,
        note = "Paid scheduled bill"
      )
    )
    scheduledDao.updateScheduled(scheduled.copy(isPaid = true))
  }

  // Loan operations
  suspend fun addLoan(loan: LoanEntity) = withContext(Dispatchers.IO) {
    loanDao.insertLoan(loan)
    activityLogDao.insertLog(
      ActivityLogEntity(
        action = "ADDED",
        entityType = "LOAN",
        title = "${loan.type}: ${loan.contactName}",
        amount = loan.amount,
        details = "${loan.loanType} loan"
      )
    )
  }

  suspend fun settleLoan(loan: LoanEntity) = withContext(Dispatchers.IO) {
    loanDao.updateLoan(loan.copy(isSettled = true))
    activityLogDao.insertLog(
      ActivityLogEntity(
        action = "MODIFIED",
        entityType = "LOAN",
        title = "Settled: ${loan.contactName}",
        amount = loan.amount,
        details = "Marked as fully settled"
      )
    )
  }

  suspend fun deleteLoan(loan: LoanEntity) = withContext(Dispatchers.IO) {
    loanDao.deleteLoan(loan)
  }

  // Activity Log and restore operations
  suspend fun deleteLog(log: ActivityLogEntity) = withContext(Dispatchers.IO) {
    activityLogDao.deleteLog(log)
  }

  suspend fun restoreFromLog(log: ActivityLogEntity) = withContext(Dispatchers.IO) {
    if (!log.canRestore || log.payloadJson.isBlank()) return@withContext
    val parts = log.payloadJson.split("|")
    if (parts.size >= 8) {
      val title = parts[1]
      val amount = parts[2].toDoubleOrNull() ?: 0.0
      val type = parts[3]
      val categoryId = parts[4].toLongOrNull() ?: 0L
      val accountId = parts[5].toLongOrNull() ?: 0L
      val toAccountIdRaw = parts[6].toLongOrNull()
      val toAccountId = if (toAccountIdRaw != null && toAccountIdRaw > 0) toAccountIdRaw else null
      val note = if (parts.size >= 9) parts[8] else ""
      addTransaction(
        TransactionEntity(
          title = title,
          amount = amount,
          type = type,
          categoryId = categoryId,
          accountId = accountId,
          toAccountId = toAccountId,
          note = note
        )
      )
      activityLogDao.deleteLog(log)
    }
  }
}
