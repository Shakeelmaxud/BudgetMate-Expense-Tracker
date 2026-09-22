package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.AccountEntity
import com.example.data.model.ActivityLogEntity
import com.example.data.model.BudgetEntity
import com.example.data.model.CategoryEntity
import com.example.data.model.GoalEntity
import com.example.data.model.LoanEntity
import com.example.data.model.ScheduledEntity
import com.example.data.model.SubscriptionEntity
import com.example.data.model.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {
  @Query("SELECT * FROM accounts ORDER BY id ASC")
  fun getAllAccounts(): Flow<List<AccountEntity>>

  @Query("SELECT * FROM accounts WHERE id = :id")
  suspend fun getAccountById(id: Long): AccountEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAccount(account: AccountEntity): Long

  @Update
  suspend fun updateAccount(account: AccountEntity)

  @Delete
  suspend fun deleteAccount(account: AccountEntity)

  @Query("DELETE FROM accounts")
  suspend fun deleteAllAccounts()
}

@Dao
interface CategoryDao {
  @Query("SELECT * FROM categories ORDER BY name ASC")
  fun getAllCategories(): Flow<List<CategoryEntity>>

  @Query("SELECT * FROM categories WHERE isIncome = :isIncome ORDER BY name ASC")
  fun getCategoriesByType(isIncome: Boolean): Flow<List<CategoryEntity>>

  @Query("SELECT * FROM categories WHERE id = :id")
  suspend fun getCategoryById(id: Long): CategoryEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCategory(category: CategoryEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCategories(categories: List<CategoryEntity>)

  @Update
  suspend fun updateCategory(category: CategoryEntity)

  @Delete
  suspend fun deleteCategory(category: CategoryEntity)
}

@Dao
interface TransactionDao {
  @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
  fun getAllTransactions(): Flow<List<TransactionEntity>>

  @Query("SELECT * FROM transactions WHERE type = :type ORDER BY timestamp DESC")
  fun getTransactionsByType(type: String): Flow<List<TransactionEntity>>

  @Query("SELECT * FROM transactions WHERE accountId = :accountId OR toAccountId = :accountId ORDER BY timestamp DESC")
  fun getTransactionsByAccount(accountId: Long): Flow<List<TransactionEntity>>

  @Query("SELECT * FROM transactions WHERE timestamp >= :startTime AND timestamp <= :endTime ORDER BY timestamp DESC")
  fun getTransactionsBetween(startTime: Long, endTime: Long): Flow<List<TransactionEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTransaction(transaction: TransactionEntity): Long

  @Update
  suspend fun updateTransaction(transaction: TransactionEntity)

  @Delete
  suspend fun deleteTransaction(transaction: TransactionEntity)

  @Query("DELETE FROM transactions WHERE id = :id")
  suspend fun deleteTransactionById(id: Long)

  @Query("DELETE FROM transactions WHERE accountId = :accountId OR toAccountId = :accountId")
  suspend fun deleteTransactionsByAccountId(accountId: Long)

  @Query("DELETE FROM transactions")
  suspend fun deleteAllTransactions()
}

@Dao
interface BudgetDao {
  @Query("SELECT * FROM budgets ORDER BY id ASC")
  fun getAllBudgets(): Flow<List<BudgetEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertBudget(budget: BudgetEntity): Long

  @Update
  suspend fun updateBudget(budget: BudgetEntity)

  @Delete
  suspend fun deleteBudget(budget: BudgetEntity)

  @Query("DELETE FROM budgets WHERE id = :id")
  suspend fun deleteBudgetById(id: Long)

  @Query("DELETE FROM budgets")
  suspend fun deleteAllBudgets()
}

@Dao
interface GoalDao {
  @Query("SELECT * FROM goals ORDER BY id ASC")
  fun getAllGoals(): Flow<List<GoalEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertGoal(goal: GoalEntity): Long

  @Update
  suspend fun updateGoal(goal: GoalEntity)

  @Delete
  suspend fun deleteGoal(goal: GoalEntity)

  @Query("DELETE FROM goals WHERE id = :id")
  suspend fun deleteGoalById(id: Long)

  @Query("DELETE FROM goals")
  suspend fun deleteAllGoals()
}

@Dao
interface SubscriptionDao {
  @Query("SELECT * FROM subscriptions ORDER BY id ASC")
  fun getAllSubscriptions(): Flow<List<SubscriptionEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSubscription(subscription: SubscriptionEntity): Long

  @Update
  suspend fun updateSubscription(subscription: SubscriptionEntity)

  @Delete
  suspend fun deleteSubscription(subscription: SubscriptionEntity)

  @Query("DELETE FROM subscriptions")
  suspend fun deleteAllSubscriptions()
}

@Dao
interface ScheduledDao {
  @Query("SELECT * FROM scheduled_transactions ORDER BY dueDate ASC")
  fun getAllScheduled(): Flow<List<ScheduledEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertScheduled(scheduled: ScheduledEntity): Long

  @Update
  suspend fun updateScheduled(scheduled: ScheduledEntity)

  @Delete
  suspend fun deleteScheduled(scheduled: ScheduledEntity)

  @Query("DELETE FROM scheduled_transactions")
  suspend fun deleteAllScheduled()
}

@Dao
interface LoanDao {
  @Query("SELECT * FROM loans ORDER BY createdTimestamp DESC")
  fun getAllLoans(): Flow<List<LoanEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertLoan(loan: LoanEntity): Long

  @Update
  suspend fun updateLoan(loan: LoanEntity)

  @Delete
  suspend fun deleteLoan(loan: LoanEntity)

  @Query("DELETE FROM loans")
  suspend fun deleteAllLoans()
}

@Dao
interface ActivityLogDao {
  @Query("SELECT * FROM activity_logs ORDER BY timestamp DESC LIMIT 100")
  fun getAllLogs(): Flow<List<ActivityLogEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertLog(log: ActivityLogEntity): Long

  @Delete
  suspend fun deleteLog(log: ActivityLogEntity)

  @Query("DELETE FROM activity_logs")
  suspend fun deleteAllLogs()
}

