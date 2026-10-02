package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.CashewDatabase
import com.example.data.model.AccountEntity
import com.example.data.model.ActivityLogEntity
import com.example.data.model.BudgetEntity
import com.example.data.model.CategoryEntity
import com.example.data.model.GoalEntity
import com.example.data.model.LoanEntity
import com.example.data.model.ScheduledEntity
import com.example.data.model.SubscriptionEntity
import com.example.data.model.TransactionEntity
import com.example.data.repository.CashewRepository
import com.example.ui.theme.AppThemePalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ThemeMode {
  SYSTEM, LIGHT, DARK
}

enum class AppTab(val id: String, val title: String) {
  HOME("home", "Home"),
  TRANSACTIONS("transactions", "Activity"),
  BUDGETS("budgets", "Budgets"),
  ACCOUNTS("accounts", "Accounts"),
  GOALS("goals", "Goals"),
  SUMMARY("summary", "Summary"),
  CALENDAR("calendar", "Calendar"),
  SUBSCRIPTIONS("subscriptions", "Subscriptions"),
  SCHEDULED("scheduled", "Scheduled"),
  LOANS("loans", "Loans"),
  MORE("more", "More")
}

sealed class SubScreen {
  object None : SubScreen()
  object Summary : SubScreen()
  object Calendar : SubScreen()
  object Subscriptions : SubScreen()
  object Scheduled : SubScreen()
  object Loans : SubScreen()
  object ActivityLog : SubScreen()
  object Settings : SubScreen()
  object About : SubScreen()
  data class AccountDetail(val accountId: Long) : SubScreen()
}

data class HomeScreenConfig(
  val showNetWorth: Boolean = true,
  val showAccounts: Boolean = true,
  val showSpendingGraph: Boolean = true,
  val showIncomeExpenseStats: Boolean = true,
  val showBudgets: Boolean = true,
  val showRecentActivity: Boolean = true
)

enum class WeekStartDay(val displayName: String, val calendarDay: Int) {
  MONDAY("Monday", java.util.Calendar.MONDAY),
  SUNDAY("Sunday", java.util.Calendar.SUNDAY),
  SATURDAY("Saturday", java.util.Calendar.SATURDAY)
}

data class GoogleUserState(
  val isLoggedIn: Boolean = false,
  val displayName: String = "",
  val email: String = "",
  val photoUrl: String? = null,
  val isSyncing: Boolean = false,
  val lastSyncedTime: String = "Never"
)

class CashewViewModel(application: Application) : AndroidViewModel(application) {
  private val repository: CashewRepository
  private val sharedPrefs = application.getSharedPreferences("cashew_user_prefs", Context.MODE_PRIVATE)

  init {
    val db = CashewDatabase.getDatabase(application)
    repository = CashewRepository(
      accountDao = db.accountDao(),
      categoryDao = db.categoryDao(),
      transactionDao = db.transactionDao(),
      budgetDao = db.budgetDao(),
      goalDao = db.goalDao(),
      subscriptionDao = db.subscriptionDao(),
      scheduledDao = db.scheduledDao(),
      loanDao = db.loanDao(),
      activityLogDao = db.activityLogDao()
    )

    viewModelScope.launch {
      repository.initializeDefaultDataIfEmpty(application.applicationContext)
    }
  }

  val accounts: StateFlow<List<AccountEntity>> = repository.allAccounts
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val categories: StateFlow<List<CategoryEntity>> = repository.allCategories
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val transactions: StateFlow<List<TransactionEntity>> = repository.allTransactions
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val budgets: StateFlow<List<BudgetEntity>> = repository.allBudgets
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val goals: StateFlow<List<GoalEntity>> = repository.allGoals
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val subscriptions: StateFlow<List<SubscriptionEntity>> = repository.allSubscriptions
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val scheduledTransactions: StateFlow<List<ScheduledEntity>> = repository.allScheduled
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val loans: StateFlow<List<LoanEntity>> = repository.allLoans
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val activityLogs: StateFlow<List<ActivityLogEntity>> = repository.allLogs
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  // Selected bottom tab (by AppTab)
  private val _currentTab = MutableStateFlow(AppTab.HOME)
  val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

  // Active tabs configured by the user on the bottom bar
  private val _activeNavTabs = MutableStateFlow(
    listOf(AppTab.HOME, AppTab.TRANSACTIONS, AppTab.BUDGETS, AppTab.ACCOUNTS, AppTab.MORE)
  )
  val activeNavTabs: StateFlow<List<AppTab>> = _activeNavTabs.asStateFlow()

  // Modal / sub-screen
  private val _currentSubScreen = MutableStateFlow<SubScreen>(SubScreen.None)
  val currentSubScreen: StateFlow<SubScreen> = _currentSubScreen.asStateFlow()

  // Google User Auth state (Default not logged in, user connects their own account)
  private val _googleUser = MutableStateFlow(
    GoogleUserState(
      isLoggedIn = sharedPrefs.getBoolean("google_logged_in", false),
      displayName = sharedPrefs.getString("google_name", "") ?: "",
      email = sharedPrefs.getString("google_email", "") ?: ""
    )
  )
  val googleUser: StateFlow<GoogleUserState> = _googleUser.asStateFlow()

  // Home Screen Layout Configuration (Customizable sections: Net worth, Accounts, Graph, Stats, Budgets, Recent)
  private val _homeScreenConfig = MutableStateFlow(
    HomeScreenConfig(
      showNetWorth = sharedPrefs.getBoolean("home_show_net_worth", true),
      showAccounts = sharedPrefs.getBoolean("home_show_accounts", true),
      showSpendingGraph = sharedPrefs.getBoolean("home_show_graph", true),
      showIncomeExpenseStats = sharedPrefs.getBoolean("home_show_stats", true),
      showBudgets = sharedPrefs.getBoolean("home_show_budgets", true),
      showRecentActivity = sharedPrefs.getBoolean("home_show_recent", true)
    )
  )
  val homeScreenConfig: StateFlow<HomeScreenConfig> = _homeScreenConfig.asStateFlow()

  fun updateHomeScreenConfig(config: HomeScreenConfig) {
    _homeScreenConfig.value = config
    sharedPrefs.edit()
      .putBoolean("home_show_net_worth", config.showNetWorth)
      .putBoolean("home_show_accounts", config.showAccounts)
      .putBoolean("home_show_graph", config.showSpendingGraph)
      .putBoolean("home_show_stats", config.showIncomeExpenseStats)
      .putBoolean("home_show_budgets", config.showBudgets)
      .putBoolean("home_show_recent", config.showRecentActivity)
      .apply()
  }

  fun resetHomeScreenConfig() {
    updateHomeScreenConfig(HomeScreenConfig())
  }

  fun navigateToAccountDetail(accountId: Long) {
    _currentSubScreen.value = SubScreen.AccountDetail(accountId)
  }

  // Currency preference (e.g. Rs, PKR, $, €)
  private val _currencySymbol = MutableStateFlow(
    sharedPrefs.getString("currency_symbol", "Rs") ?: "Rs"
  )
  val currencySymbol: StateFlow<String> = _currencySymbol.asStateFlow()

  private val _themeMode = MutableStateFlow(ThemeMode.SYSTEM)
  val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

  // Theme Palette
  private val _themePalette = MutableStateFlow(
    try {
      AppThemePalette.valueOf(sharedPrefs.getString("theme_palette", AppThemePalette.EMERALD.name) ?: AppThemePalette.EMERALD.name)
    } catch (e: Exception) {
      AppThemePalette.EMERALD
    }
  )
  val themePalette: StateFlow<AppThemePalette> = _themePalette.asStateFlow()

  fun setThemePalette(palette: AppThemePalette) {
    _themePalette.value = palette
    sharedPrefs.edit().putString("theme_palette", palette.name).apply()
  }

  // First day of week preference (Monday, Sunday, Saturday)
  private val _firstDayOfWeek = MutableStateFlow(
    try {
      WeekStartDay.valueOf(
        sharedPrefs.getString("first_day_of_week", WeekStartDay.MONDAY.name) ?: WeekStartDay.MONDAY.name
      )
    } catch (e: Exception) {
      WeekStartDay.MONDAY
    }
  )
  val firstDayOfWeek: StateFlow<WeekStartDay> = _firstDayOfWeek.asStateFlow()

  fun setFirstDayOfWeek(day: WeekStartDay) {
    _firstDayOfWeek.value = day
    sharedPrefs.edit().putString("first_day_of_week", day.name).apply()
  }

  // Daily Reminder Time Preference (Variable time configurable by user)
  private val _reminderEnabled = MutableStateFlow(
    sharedPrefs.getBoolean("reminder_enabled", true)
  )
  val reminderEnabled: StateFlow<Boolean> = _reminderEnabled.asStateFlow()

  private val _reminderHour = MutableStateFlow(
    sharedPrefs.getInt("reminder_hour", 20) // default 8 PM (20:00)
  )
  val reminderHour: StateFlow<Int> = _reminderHour.asStateFlow()

  private val _reminderMinute = MutableStateFlow(
    sharedPrefs.getInt("reminder_minute", 0) // default :00
  )
  val reminderMinute: StateFlow<Int> = _reminderMinute.asStateFlow()

  fun setReminderTime(hour: Int, minute: Int) {
    _reminderHour.value = hour
    _reminderMinute.value = minute
    sharedPrefs.edit()
      .putInt("reminder_hour", hour)
      .putInt("reminder_minute", minute)
      .apply()
  }

  fun setReminderEnabled(enabled: Boolean) {
    _reminderEnabled.value = enabled
    sharedPrefs.edit().putBoolean("reminder_enabled", enabled).apply()
  }

  // Frequent / Saved Transaction Titles
  private val defaultTitles = listOf(
    "Grocery", "Dining", "Fuel / Petrol", "Salary", "Freelance",
    "Rent", "Electricity", "Internet", "Shopping", "Medicine", "Coffee", "Mobile Recharge"
  )
  private val _frequentTitles = MutableStateFlow<List<String>>(loadFrequentTitles())
  val frequentTitles: StateFlow<List<String>> = _frequentTitles.asStateFlow()

  private fun loadFrequentTitles(): List<String> {
    val saved = sharedPrefs.getStringSet("frequent_titles", null)
    return if (saved != null && saved.isNotEmpty()) {
      saved.toList().sorted()
    } else {
      defaultTitles
    }
  }

  fun addTitle(title: String) {
    if (title.isBlank()) return
    val current = _frequentTitles.value.toMutableList()
    if (!current.contains(title.trim())) {
      current.add(0, title.trim())
      _frequentTitles.value = current
      sharedPrefs.edit().putStringSet("frequent_titles", current.toSet()).apply()
    }
  }

  fun editTitle(oldTitle: String, newTitle: String) {
    if (newTitle.isBlank()) return
    val current = _frequentTitles.value.toMutableList()
    val index = current.indexOf(oldTitle)
    if (index >= 0) {
      current[index] = newTitle.trim()
      _frequentTitles.value = current
      sharedPrefs.edit().putStringSet("frequent_titles", current.toSet()).apply()
    }
  }

  fun deleteTitle(title: String) {
    val current = _frequentTitles.value.toMutableList()
    current.remove(title)
    _frequentTitles.value = current
    sharedPrefs.edit().putStringSet("frequent_titles", current.toSet()).apply()
  }

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _filterType = MutableStateFlow("ALL") // ALL, EXPENSE, INCOME, TRANSFER
  val filterType: StateFlow<String> = _filterType.asStateFlow()

  // Filtered transactions based on search & filter chip
  val filteredTransactions: StateFlow<List<TransactionEntity>> = combine(
    transactions,
    _searchQuery,
    _filterType
  ) { list, query, filter ->
    list.filter { tx ->
      val matchesType = if (filter == "ALL") true else tx.type.equals(filter, ignoreCase = true)
      val matchesQuery = if (query.isBlank()) true else {
        tx.title.contains(query, ignoreCase = true) || tx.note.contains(query, ignoreCase = true)
      }
      matchesType && matchesQuery
    }
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  fun selectTab(tab: AppTab) {
    _currentTab.value = tab
    _currentSubScreen.value = SubScreen.None
  }

  fun navigateToSubScreen(subScreen: SubScreen) {
    _currentSubScreen.value = subScreen
  }

  fun closeSubScreen() {
    _currentSubScreen.value = SubScreen.None
  }

  fun updateActiveNavTabs(tabs: List<AppTab>) {
    // Ensure "More" is always present for accessibility
    val finalList = if (tabs.contains(AppTab.MORE)) tabs else tabs + AppTab.MORE
    _activeNavTabs.value = finalList
    if (!finalList.contains(_currentTab.value)) {
      _currentTab.value = finalList.firstOrNull() ?: AppTab.HOME
    }
  }

  fun setCurrencySymbol(symbol: String) {
    _currencySymbol.value = symbol
    sharedPrefs.edit().putString("currency_symbol", symbol).apply()
  }

  fun loginGoogle(name: String = "Shakeel Ahmad", email: String = "virtualshakeel@gmail.com") {
    _googleUser.value = GoogleUserState(
      isLoggedIn = true,
      displayName = name,
      email = email,
      isSyncing = false,
      lastSyncedTime = "Just now"
    )
    sharedPrefs.edit()
      .putBoolean("google_logged_in", true)
      .putString("google_name", name)
      .putString("google_email", email)
      .apply()
  }

  fun logoutGoogle() {
    _googleUser.value = GoogleUserState(
      isLoggedIn = false,
      displayName = "",
      email = ""
    )
    sharedPrefs.edit()
      .putBoolean("google_logged_in", false)
      .putString("google_name", "")
      .putString("google_email", "")
      .apply()
  }

  fun triggerCloudSync() {
    viewModelScope.launch {
      _googleUser.value = _googleUser.value.copy(isSyncing = true)
      delay(1200)
      _googleUser.value = _googleUser.value.copy(isSyncing = false, lastSyncedTime = "Just now")
    }
  }

  fun toggleThemeMode() {
    _themeMode.value = when (_themeMode.value) {
      ThemeMode.SYSTEM -> ThemeMode.DARK
      ThemeMode.DARK -> ThemeMode.LIGHT
      ThemeMode.LIGHT -> ThemeMode.SYSTEM
    }
  }

  fun setThemeMode(mode: ThemeMode) {
    _themeMode.value = mode
  }

  fun setSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun setFilterType(type: String) {
    _filterType.value = type
  }

  fun addTransaction(
    title: String,
    amount: Double,
    type: String,
    categoryId: Long,
    accountId: Long,
    toAccountId: Long? = null,
    note: String = "",
    timestamp: Long = System.currentTimeMillis()
  ) {
    viewModelScope.launch {
      repository.addTransaction(
        TransactionEntity(
          title = title,
          amount = amount,
          type = type,
          categoryId = categoryId,
          accountId = accountId,
          toAccountId = toAccountId,
          timestamp = timestamp,
          note = note
        )
      )
    }
  }

  fun updateTransaction(oldTx: TransactionEntity, newTx: TransactionEntity) {
    viewModelScope.launch {
      repository.updateTransaction(oldTx, newTx)
    }
  }

  fun updateTransaction(updatedTx: TransactionEntity) {
    viewModelScope.launch {
      val oldTx = transactions.value.firstOrNull { it.id == updatedTx.id }
      if (oldTx != null) {
        repository.updateTransaction(oldTx, updatedTx)
      } else {
        repository.updateTransaction(updatedTx, updatedTx)
      }
    }
  }

  fun deleteTransaction(transaction: TransactionEntity) {
    viewModelScope.launch {
      repository.deleteTransaction(transaction)
    }
  }

  fun addAccount(name: String, initialBalance: Double, type: String, colorHex: Long) {
    viewModelScope.launch {
      repository.addAccount(
        AccountEntity(
          name = name,
          balance = initialBalance,
          accountType = type,
          colorHex = colorHex
        )
      )
    }
  }

  fun deleteAccount(account: AccountEntity) {
    viewModelScope.launch {
      repository.deleteAccount(account)
    }
  }

  fun addCategory(name: String, isIncome: Boolean, colorHex: Long, iconName: String) {
    viewModelScope.launch {
      repository.addCategory(
        CategoryEntity(
          name = name,
          isIncome = isIncome,
          colorHex = colorHex,
          iconName = iconName
        )
      )
    }
  }

  fun deleteCategory(category: CategoryEntity) {
    viewModelScope.launch {
      repository.deleteCategory(category)
    }
  }

  fun addBudget(name: String, limitAmount: Double, categoryId: Long?, period: String = "MONTHLY") {
    viewModelScope.launch {
      repository.addBudget(
        BudgetEntity(
          name = name,
          limitAmount = limitAmount,
          categoryId = categoryId,
          period = period
        )
      )
    }
  }

  fun deleteBudget(budget: BudgetEntity) {
    viewModelScope.launch {
      repository.deleteBudget(budget)
    }
  }

  fun addGoal(name: String, targetAmount: Double, initialSaved: Double, colorHex: Long) {
    viewModelScope.launch {
      repository.addGoal(
        GoalEntity(
          name = name,
          targetAmount = targetAmount,
          currentAmount = initialSaved,
          colorHex = colorHex
        )
      )
    }
  }

  fun deleteGoal(goal: GoalEntity) {
    viewModelScope.launch {
      repository.deleteGoal(goal)
    }
  }

  fun contributeToGoal(goalId: Long, amount: Double, fromAccountId: Long) {
    viewModelScope.launch {
      repository.contributeToGoal(goalId, amount, fromAccountId)
    }
  }

  fun resetAllDataToZero() {
    viewModelScope.launch {
      repository.resetAllDataToZero()
    }
  }

  fun addSubscription(title: String, amount: Double, billingCycle: String, accountId: Long, categoryId: Long, colorHex: Long) {
    viewModelScope.launch {
      repository.addSubscription(
        SubscriptionEntity(
          title = title,
          amount = amount,
          billingCycle = billingCycle,
          accountId = accountId,
          categoryId = categoryId,
          colorHex = colorHex
        )
      )
    }
  }

  fun deleteSubscription(subscription: SubscriptionEntity) {
    viewModelScope.launch {
      repository.deleteSubscription(subscription)
    }
  }

  fun addScheduled(title: String, amount: Double, type: String, dueDate: Long, accountId: Long, categoryId: Long) {
    viewModelScope.launch {
      repository.addScheduled(
        ScheduledEntity(
          title = title,
          amount = amount,
          type = type,
          dueDate = dueDate,
          accountId = accountId,
          categoryId = categoryId
        )
      )
    }
  }

  fun deleteScheduled(scheduled: ScheduledEntity) {
    viewModelScope.launch {
      repository.deleteScheduled(scheduled)
    }
  }

  fun payScheduled(scheduled: ScheduledEntity) {
    viewModelScope.launch {
      repository.payScheduled(scheduled)
    }
  }

  fun addLoan(contactName: String, amount: Double, type: String, loanType: String, dueDate: Long, note: String) {
    viewModelScope.launch {
      repository.addLoan(
        LoanEntity(
          contactName = contactName,
          amount = amount,
          type = type,
          loanType = loanType,
          dueDate = dueDate,
          note = note
        )
      )
    }
  }

  fun settleLoan(loan: LoanEntity) {
    viewModelScope.launch {
      repository.settleLoan(loan)
    }
  }

  fun deleteLoan(loan: LoanEntity) {
    viewModelScope.launch {
      repository.deleteLoan(loan)
    }
  }

  fun restoreFromLog(log: ActivityLogEntity) {
    viewModelScope.launch {
      repository.restoreFromLog(log)
    }
  }

  fun deleteLog(log: ActivityLogEntity) {
    viewModelScope.launch {
      repository.deleteLog(log)
    }
  }
}
