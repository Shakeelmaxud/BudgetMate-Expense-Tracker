package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.AccountEntity
import com.example.data.model.ActivityLogEntity
import com.example.data.model.BudgetEntity
import com.example.data.model.CategoryEntity
import com.example.data.model.GoalEntity
import com.example.data.model.LoanEntity
import com.example.data.model.ScheduledEntity
import com.example.data.model.SubscriptionEntity
import com.example.data.model.TransactionEntity

@Database(
  entities = [
    AccountEntity::class,
    CategoryEntity::class,
    TransactionEntity::class,
    BudgetEntity::class,
    GoalEntity::class,
    SubscriptionEntity::class,
    ScheduledEntity::class,
    LoanEntity::class,
    ActivityLogEntity::class
  ],
  version = 2,
  exportSchema = false
)
abstract class CashewDatabase : RoomDatabase() {
  abstract fun accountDao(): AccountDao
  abstract fun categoryDao(): CategoryDao
  abstract fun transactionDao(): TransactionDao
  abstract fun budgetDao(): BudgetDao
  abstract fun goalDao(): GoalDao
  abstract fun subscriptionDao(): SubscriptionDao
  abstract fun scheduledDao(): ScheduledDao
  abstract fun loanDao(): LoanDao
  abstract fun activityLogDao(): ActivityLogDao

  companion object {
    @Volatile
    private var INSTANCE: CashewDatabase? = null

    fun getDatabase(context: Context): CashewDatabase {
      return INSTANCE ?: synchronized(this) {
        val instance = Room.databaseBuilder(
          context.applicationContext,
          CashewDatabase::class.java,
          "cashew_database"
        ).fallbackToDestructiveMigration().build()
        INSTANCE = instance
        instance
      }
    }
  }
}
