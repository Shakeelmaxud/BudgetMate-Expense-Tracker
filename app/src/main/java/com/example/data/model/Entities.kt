package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "accounts")
data class AccountEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val name: String,
  val balance: Double,
  val currency: String = "$",
  val accountType: String = "Cash", // Cash, Bank, Savings, Credit
  val colorHex: Long = 0xFF00796BL
)

@Entity(tableName = "categories")
data class CategoryEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val name: String,
  val isIncome: Boolean,
  val colorHex: Long,
  val iconName: String
)

@Entity(tableName = "transactions")
data class TransactionEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val title: String,
  val amount: Double,
  val type: String, // EXPENSE, INCOME, TRANSFER
  val categoryId: Long,
  val accountId: Long,
  val toAccountId: Long? = null,
  val timestamp: Long = System.currentTimeMillis(),
  val note: String = ""
)

@Entity(tableName = "budgets")
data class BudgetEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val name: String,
  val limitAmount: Double,
  val categoryId: Long? = null, // null for overall budget
  val period: String = "MONTHLY" // MONTHLY, WEEKLY
)

@Entity(tableName = "goals")
data class GoalEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val name: String,
  val targetAmount: Double,
  val currentAmount: Double = 0.0,
  val deadlineTimestamp: Long? = null,
  val colorHex: Long = 0xFFF59E0BL
)

@Entity(tableName = "subscriptions")
data class SubscriptionEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val title: String,
  val amount: Double,
  val billingCycle: String = "MONTHLY", // MONTHLY, YEARLY
  val accountId: Long = 0,
  val categoryId: Long = 0,
  val nextDueDate: Long = System.currentTimeMillis() + 30L * 86400000L,
  val colorHex: Long = 0xFF4F46E5L
)

@Entity(tableName = "scheduled_transactions")
data class ScheduledEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val title: String,
  val amount: Double,
  val type: String = "EXPENSE", // EXPENSE, INCOME
  val dueDate: Long = System.currentTimeMillis() + 7L * 86400000L,
  val accountId: Long = 0,
  val categoryId: Long = 0,
  val isPaid: Boolean = false,
  val isAutoPay: Boolean = false
)

@Entity(tableName = "loans")
data class LoanEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val contactName: String,
  val amount: Double,
  val type: String = "LENT", // LENT, BORROWED
  val loanType: String = "ONE_TIME", // ONE_TIME, LONG_TERM
  val dueDate: Long = System.currentTimeMillis() + 14L * 86400000L,
  val note: String = "",
  val isSettled: Boolean = false,
  val createdTimestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "activity_logs")
data class ActivityLogEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val action: String, // ADDED, MODIFIED, DELETED
  val entityType: String, // TRANSACTION, ACCOUNT, BUDGET, GOAL
  val title: String,
  val amount: Double = 0.0,
  val details: String = "",
  val timestamp: Long = System.currentTimeMillis(),
  val canRestore: Boolean = false,
  val payloadJson: String = ""
)

