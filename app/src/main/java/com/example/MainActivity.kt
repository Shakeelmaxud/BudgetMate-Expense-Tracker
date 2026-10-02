package com.example

import android.app.Activity
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.TransactionEntity
import com.example.ui.components.AboutSheet
import com.example.ui.components.AddAccountDialog
import com.example.ui.components.AddTransactionBottomSheet
import com.example.ui.components.CashewBottomBar
import com.example.ui.components.CashewTopBar
import com.example.ui.components.CustomizeHomeScreenDialog
import com.example.ui.components.EditDataSheet
import com.example.ui.components.EditNavTabsDialog
import com.example.ui.components.EditTransactionBottomSheet
import com.example.ui.components.ExportCsvDialog
import com.example.ui.components.FeedbackDialog
import com.example.ui.components.ManageCategoriesSheet
import com.example.ui.components.ManageTitlesSheet
import com.example.ui.screens.AccountDetailScreen
import com.example.ui.screens.AccountsScreen
import com.example.ui.screens.ActivityLogScreen
import com.example.ui.screens.BudgetsScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.GoalsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InsightsScreen
import com.example.ui.screens.LoansScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.ScheduledScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SubscriptionsScreen
import com.example.ui.screens.SummaryScreen
import com.example.ui.screens.TransactionsScreen
import com.example.ui.theme.AppThemePalette
import com.example.ui.theme.CashewTheme
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.CashewViewModel
import com.example.ui.viewmodel.SubScreen
import com.example.ui.viewmodel.ThemeMode
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  private val viewModel: CashewViewModel by viewModels()

  @OptIn(ExperimentalMaterial3Api::class)
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    setContent {
      val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
      val themePalette by viewModel.themePalette.collectAsStateWithLifecycle()
      val isDarkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
      }

      CashewTheme(darkTheme = isDarkTheme, palette = themePalette) {
        CashewAppContent(viewModel = viewModel)
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CashewAppContent(viewModel: CashewViewModel) {
  val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
  val activeNavTabs by viewModel.activeNavTabs.collectAsStateWithLifecycle()
  val currentSubScreen by viewModel.currentSubScreen.collectAsStateWithLifecycle()

  val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
  val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
  val filterType by viewModel.filterType.collectAsStateWithLifecycle()
  val currencySymbol by viewModel.currencySymbol.collectAsStateWithLifecycle()

  val transactions by viewModel.filteredTransactions.collectAsStateWithLifecycle()
  val allTransactions by viewModel.transactions.collectAsStateWithLifecycle()
  val accounts by viewModel.accounts.collectAsStateWithLifecycle()
  val categories by viewModel.categories.collectAsStateWithLifecycle()
  val budgets by viewModel.budgets.collectAsStateWithLifecycle()
  val goals by viewModel.goals.collectAsStateWithLifecycle()
  val subscriptions by viewModel.subscriptions.collectAsStateWithLifecycle()
  val scheduledTransactions by viewModel.scheduledTransactions.collectAsStateWithLifecycle()
  val loans by viewModel.loans.collectAsStateWithLifecycle()
  val activityLogs by viewModel.activityLogs.collectAsStateWithLifecycle()

  val themePalette by viewModel.themePalette.collectAsStateWithLifecycle()
  val frequentTitles by viewModel.frequentTitles.collectAsStateWithLifecycle()
  val firstDayOfWeek by viewModel.firstDayOfWeek.collectAsStateWithLifecycle()
  val reminderEnabled by viewModel.reminderEnabled.collectAsStateWithLifecycle()
  val reminderHour by viewModel.reminderHour.collectAsStateWithLifecycle()
  val reminderMinute by viewModel.reminderMinute.collectAsStateWithLifecycle()
  val homeScreenConfig by viewModel.homeScreenConfig.collectAsStateWithLifecycle()

  val context = LocalContext.current
  var lastBackPressTime by remember { mutableStateOf(0L) }

  // Global Back Button Handler:
  // If in any subscreen (e.g. Settings, Calendar) -> go to Home
  // If on another tab (e.g. Transactions, Budgets, More) -> go to Home
  // If on Home -> 1st back press warns "Press back again to exit", 2nd back press within 2s exits the app
  BackHandler {
    if (currentSubScreen != SubScreen.None) {
      viewModel.closeSubScreen()
      viewModel.selectTab(AppTab.HOME)
    } else if (currentTab != AppTab.HOME) {
      viewModel.selectTab(AppTab.HOME)
    } else {
      val currentTime = System.currentTimeMillis()
      if (currentTime - lastBackPressTime < 2000) {
        (context as? Activity)?.finish()
      } else {
        lastBackPressTime = currentTime
        Toast.makeText(context, "Press back again to exit", Toast.LENGTH_SHORT).show()
      }
    }
  }

  var showAddTransactionSheet by remember { mutableStateOf(false) }
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var transactionToEdit by remember { mutableStateOf<TransactionEntity?>(null) }
  val editTransactionSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var showManageTitlesSheet by remember { mutableStateOf(false) }
  val manageTitlesSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var showManageCategoriesSheet by remember { mutableStateOf(false) }
  val manageCategoriesSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var showAddAccountDialog by remember { mutableStateOf(false) }
  var showEditNavTabsDialog by remember { mutableStateOf(false) }
  var showFeedbackDialog by remember { mutableStateOf(false) }
  var showExportCsvDialog by remember { mutableStateOf(false) }
  var showCustomizeHomeScreenDialog by remember { mutableStateOf(false) }

  var showEditDataSheet by remember { mutableStateOf(false) }
  val editDataSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  var showAboutSheet by remember { mutableStateOf(false) }
  val aboutSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

  val coroutineScope = rememberCoroutineScope()

  // Handle modal sub-screens first
  when (val subScreen = currentSubScreen) {
    is SubScreen.AccountDetail -> {
      val account = accounts.find { it.id == subScreen.accountId }
      if (account != null) {
        AccountDetailScreen(
          account = account,
          allAccounts = accounts,
          categories = categories,
          transactions = allTransactions,
          currencySymbol = currencySymbol,
          onBack = {
            viewModel.closeSubScreen()
          },
          onEditTransaction = { tx -> transactionToEdit = tx },
          onDeleteTransaction = { tx -> viewModel.deleteTransaction(tx) },
          onAddTransactionForAccount = {
            showAddTransactionSheet = true
          }
        )
        return
      } else {
        viewModel.closeSubScreen()
      }
    }
    SubScreen.Summary -> {
      SummaryScreen(
        transactions = allTransactions,
        categories = categories,
        currencySymbol = currencySymbol,
        onBack = {
          viewModel.closeSubScreen()
          viewModel.selectTab(AppTab.HOME)
        },
        onOpenExportCsv = { showExportCsvDialog = true }
      )
      return
    }
    SubScreen.Calendar -> {
      CalendarScreen(
        transactions = allTransactions,
        categories = categories,
        accounts = accounts,
        currencySymbol = currencySymbol,
        firstDayOfWeek = firstDayOfWeek,
        onBack = {
          viewModel.closeSubScreen()
          viewModel.selectTab(AppTab.HOME)
        },
        onAddTransactionForDate = {
          showAddTransactionSheet = true
        }
      )
      return
    }
    SubScreen.Subscriptions -> {
      SubscriptionsScreen(
        subscriptions = subscriptions,
        accounts = accounts,
        categories = categories,
        currencySymbol = currencySymbol,
        onBack = {
          viewModel.closeSubScreen()
          viewModel.selectTab(AppTab.HOME)
        },
        onAddSubscription = { title, amt, cycle, accId, catId, color ->
          viewModel.addSubscription(title, amt, cycle, accId, catId, color)
        },
        onDeleteSubscription = { viewModel.deleteSubscription(it) }
      )
      return
    }
    SubScreen.Scheduled -> {
      ScheduledScreen(
        scheduledList = scheduledTransactions,
        accounts = accounts,
        categories = categories,
        currencySymbol = currencySymbol,
        onBack = {
          viewModel.closeSubScreen()
          viewModel.selectTab(AppTab.HOME)
        },
        onAddScheduled = { title, amt, type, dueDate, accId, catId ->
          viewModel.addScheduled(title, amt, type, dueDate, accId, catId)
        },
        onPayScheduled = { viewModel.payScheduled(it) },
        onDeleteScheduled = { viewModel.deleteScheduled(it) }
      )
      return
    }
    SubScreen.Loans -> {
      LoansScreen(
        loans = loans,
        currencySymbol = currencySymbol,
        onBack = {
          viewModel.closeSubScreen()
          viewModel.selectTab(AppTab.HOME)
        },
        onAddLoan = { contact, amt, type, loanType, dueDate, note ->
          viewModel.addLoan(contact, amt, type, loanType, dueDate, note)
        },
        onSettleLoan = { viewModel.settleLoan(it) },
        onDeleteLoan = { viewModel.deleteLoan(it) }
      )
      return
    }
    SubScreen.ActivityLog -> {
      ActivityLogScreen(
        logs = activityLogs,
        currencySymbol = currencySymbol,
        onBack = {
          viewModel.closeSubScreen()
          viewModel.selectTab(AppTab.HOME)
        },
        onRestore = { viewModel.restoreFromLog(it) },
        onDeleteLog = { viewModel.deleteLog(it) }
      )
      return
    }
    SubScreen.Settings -> {
      SettingsScreen(
        currentThemeMode = themeMode,
        currentPalette = themePalette,
        currencySymbol = currencySymbol,
        firstDayOfWeek = firstDayOfWeek,
        reminderEnabled = reminderEnabled,
        reminderHour = reminderHour,
        reminderMinute = reminderMinute,
        onBack = {
          viewModel.closeSubScreen()
          viewModel.selectTab(AppTab.HOME)
        },
        onThemeChange = { viewModel.setThemeMode(it) },
        onPaletteChange = { viewModel.setThemePalette(it) },
        onCurrencyChange = { viewModel.setCurrencySymbol(it) },
        onFirstDayOfWeekChange = { viewModel.setFirstDayOfWeek(it) },
        onSetReminderTime = { h, m -> viewModel.setReminderTime(h, m) },
        onSetReminderEnabled = { viewModel.setReminderEnabled(it) },
        onOpenAbout = { showAboutSheet = true },
        onResetAllData = { viewModel.resetAllDataToZero() },
        onOpenExportCsv = { showExportCsvDialog = true }
      )
      return
    }
    SubScreen.About -> {
      showAboutSheet = true
      viewModel.closeSubScreen()
    }
    SubScreen.None -> {
      // Normal tabs navigation
    }
  }

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    topBar = {
      CashewTopBar(
        currentTab = currentTab,
        themeMode = themeMode,
        onToggleTheme = { viewModel.toggleThemeMode() },
        onManageCategories = { showManageCategoriesSheet = true },
        onCustomizeHomeScreen = { showCustomizeHomeScreenDialog = true },
        onExportCsv = { showExportCsvDialog = true },
        onOpenSettings = { viewModel.navigateToSubScreen(SubScreen.Settings) },
        onResetHomeLayout = { viewModel.resetHomeScreenConfig() },
        searchQuery = searchQuery,
        onSearchQueryChange = { viewModel.setSearchQuery(it) }
      )
    },
    bottomBar = {
      CashewBottomBar(
        currentTab = currentTab,
        activeTabs = activeNavTabs,
        onTabSelected = { viewModel.selectTab(it) }
      )
    }
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
    ) {
      when (currentTab) {
        AppTab.HOME -> HomeScreen(
          accounts = accounts,
          categories = categories,
          transactions = allTransactions,
          budgets = budgets,
          currencySymbol = currencySymbol,
          config = homeScreenConfig,
          onAddTransactionClick = { showAddTransactionSheet = true },
          onAddAccountClick = { showAddAccountDialog = true },
          onAccountClick = { account -> viewModel.navigateToAccountDetail(account.id) },
          onCustomizeClick = { showCustomizeHomeScreenDialog = true },
          onNavigateToTransactions = { viewModel.selectTab(AppTab.TRANSACTIONS) },
          onNavigateToBudgets = { viewModel.selectTab(AppTab.BUDGETS) },
          onNavigateToSummary = { viewModel.navigateToSubScreen(SubScreen.Summary) }
        )
        AppTab.TRANSACTIONS -> TransactionsScreen(
          transactions = transactions,
          accounts = accounts,
          categories = categories,
          filterType = filterType,
          onFilterChange = { viewModel.setFilterType(it) },
          onAddTransactionClick = { showAddTransactionSheet = true },
          onEditTransaction = { tx -> transactionToEdit = tx },
          onDeleteTransaction = { viewModel.deleteTransaction(it) },
          onOpenExportCsv = { showExportCsvDialog = true }
        )
        AppTab.BUDGETS -> BudgetsScreen(
          budgets = budgets,
          categories = categories,
          transactions = allTransactions,
          onAddBudget = { name, limit, catId, period ->
            viewModel.addBudget(name, limit, catId, period)
          },
          onDeleteBudget = { viewModel.deleteBudget(it) }
        )
        AppTab.ACCOUNTS -> AccountsScreen(
          accounts = accounts,
          onAddAccount = { name, balance, type, colorHex ->
            viewModel.addAccount(name, balance, type, colorHex)
          },
          onDeleteAccount = { viewModel.deleteAccount(it) },
          onResetAllData = { viewModel.resetAllDataToZero() },
          onAccountClick = { account -> viewModel.navigateToAccountDetail(account.id) }
        )
        AppTab.GOALS -> GoalsScreen(
          goals = goals,
          accounts = accounts,
          onAddGoal = { name, target, initial, colorHex ->
            viewModel.addGoal(name, target, initial, colorHex)
          },
          onDeleteGoal = { viewModel.deleteGoal(it) },
          onContributeToGoal = { goalId, amount, accountId ->
            viewModel.contributeToGoal(goalId, amount, accountId)
          }
        )
        AppTab.SUMMARY -> SummaryScreen(
          transactions = allTransactions,
          categories = categories,
          currencySymbol = currencySymbol,
          onBack = { viewModel.selectTab(AppTab.HOME) },
          onOpenExportCsv = { showExportCsvDialog = true }
        )
        AppTab.CALENDAR -> CalendarScreen(
          transactions = allTransactions,
          categories = categories,
          accounts = accounts,
          currencySymbol = currencySymbol,
          onBack = { viewModel.selectTab(AppTab.HOME) },
          onAddTransactionForDate = { showAddTransactionSheet = true }
        )
        AppTab.SUBSCRIPTIONS -> SubscriptionsScreen(
          subscriptions = subscriptions,
          accounts = accounts,
          categories = categories,
          currencySymbol = currencySymbol,
          onBack = { viewModel.selectTab(AppTab.HOME) },
          onAddSubscription = { title, amt, cycle, accId, catId, color ->
            viewModel.addSubscription(title, amt, cycle, accId, catId, color)
          },
          onDeleteSubscription = { viewModel.deleteSubscription(it) }
        )
        AppTab.SCHEDULED -> ScheduledScreen(
          scheduledList = scheduledTransactions,
          accounts = accounts,
          categories = categories,
          currencySymbol = currencySymbol,
          onBack = { viewModel.selectTab(AppTab.HOME) },
          onAddScheduled = { title, amt, type, dueDate, accId, catId ->
            viewModel.addScheduled(title, amt, type, dueDate, accId, catId)
          },
          onPayScheduled = { viewModel.payScheduled(it) },
          onDeleteScheduled = { viewModel.deleteScheduled(it) }
        )
        AppTab.LOANS -> LoansScreen(
          loans = loans,
          currencySymbol = currencySymbol,
          onBack = { viewModel.selectTab(AppTab.HOME) },
          onAddLoan = { contact, amt, type, loanType, dueDate, note ->
            viewModel.addLoan(contact, amt, type, loanType, dueDate, note)
          },
          onSettleLoan = { viewModel.settleLoan(it) },
          onDeleteLoan = { viewModel.deleteLoan(it) }
        )
        AppTab.MORE -> MoreScreen(
          onOpenEditNavTabs = { showEditNavTabsDialog = true },
          onOpenEditData = { showEditDataSheet = true },
          onOpenSummary = { viewModel.navigateToSubScreen(SubScreen.Summary) },
          onOpenCalendar = { viewModel.navigateToSubScreen(SubScreen.Calendar) },
          onOpenSubscriptions = { viewModel.navigateToSubScreen(SubScreen.Subscriptions) },
          onOpenScheduled = { viewModel.navigateToSubScreen(SubScreen.Scheduled) },
          onOpenLoans = { viewModel.navigateToSubScreen(SubScreen.Loans) },
          onOpenActivityLog = { viewModel.navigateToSubScreen(SubScreen.ActivityLog) },
          onOpenSettings = { viewModel.navigateToSubScreen(SubScreen.Settings) },
          onOpenFeedback = { showFeedbackDialog = true },
          onOpenAbout = { showAboutSheet = true },
          onOpenExportCsv = { showExportCsvDialog = true },
          onOpenManageCategories = { showManageCategoriesSheet = true },
          onToggleTheme = { viewModel.toggleThemeMode() },
          onOpenCustomizeHome = { showCustomizeHomeScreenDialog = true }
        )
      }
    }

    if (showAddTransactionSheet) {
      AddTransactionBottomSheet(
        sheetState = sheetState,
        accounts = accounts,
        categories = categories,
        frequentTitles = frequentTitles,
        onDismiss = {
          coroutineScope.launch {
            sheetState.hide()
            showAddTransactionSheet = false
          }
        },
        onAddCategory = { name, isIncome, colorHex, iconName ->
          viewModel.addCategory(name, isIncome, colorHex, iconName)
        },
        onSave = { title, amount, type, categoryId, accountId, toAccountId, note, timestamp ->
          viewModel.addTransaction(
            title = title,
            amount = amount,
            type = type,
            categoryId = categoryId,
            accountId = accountId,
            toAccountId = toAccountId,
            note = note,
            timestamp = timestamp
          )
          coroutineScope.launch {
            sheetState.hide()
            showAddTransactionSheet = false
          }
        }
      )
    }

    transactionToEdit?.let { txToEdit ->
      EditTransactionBottomSheet(
        sheetState = editTransactionSheetState,
        transaction = txToEdit,
        accounts = accounts,
        categories = categories,
        frequentTitles = frequentTitles,
        onDismiss = {
          coroutineScope.launch {
            editTransactionSheetState.hide()
            transactionToEdit = null
          }
        },
        onSave = { updatedTx ->
          viewModel.updateTransaction(updatedTx)
          coroutineScope.launch {
            editTransactionSheetState.hide()
            transactionToEdit = null
          }
        }
      )
    }

    if (showManageCategoriesSheet) {
      ManageCategoriesSheet(
        sheetState = manageCategoriesSheetState,
        categories = categories,
        onDismiss = {
          coroutineScope.launch {
            manageCategoriesSheetState.hide()
            showManageCategoriesSheet = false
          }
        },
        onAddCategory = { name, isIncome, colorHex, iconName ->
          viewModel.addCategory(name, isIncome, colorHex, iconName)
        },
        onDeleteCategory = { category ->
          viewModel.deleteCategory(category)
        }
      )
    }

    if (showManageTitlesSheet) {
      ManageTitlesSheet(
        sheetState = manageTitlesSheetState,
        titles = frequentTitles,
        onDismiss = {
          coroutineScope.launch {
            manageTitlesSheetState.hide()
            showManageTitlesSheet = false
          }
        },
        onAddTitle = { viewModel.addTitle(it) },
        onEditTitle = { old, new -> viewModel.editTitle(old, new) },
        onDeleteTitle = { viewModel.deleteTitle(it) }
      )
    }

    if (showAddAccountDialog) {
      AddAccountDialog(
        onDismiss = { showAddAccountDialog = false },
        onSave = { name, balance, type, colorHex ->
          viewModel.addAccount(name, balance, type, colorHex)
          showAddAccountDialog = false
        }
      )
    }

    if (showEditNavTabsDialog) {
      EditNavTabsDialog(
        activeTabs = activeNavTabs,
        onDismiss = { showEditNavTabsDialog = false },
        onSave = { updatedTabs ->
          viewModel.updateActiveNavTabs(updatedTabs)
        }
      )
    }

    if (showEditDataSheet) {
      EditDataSheet(
        sheetState = editDataSheetState,
        onDismiss = {
          coroutineScope.launch {
            editDataSheetState.hide()
            showEditDataSheet = false
          }
        },
        onOpenAccounts = { viewModel.selectTab(AppTab.ACCOUNTS) },
        onOpenCategories = { showManageCategoriesSheet = true },
        onOpenBudgets = { viewModel.selectTab(AppTab.BUDGETS) },
        onOpenGoals = { viewModel.selectTab(AppTab.GOALS) },
        onOpenLoans = { viewModel.navigateToSubScreen(SubScreen.Loans) },
        onOpenTitles = { showManageTitlesSheet = true }
      )
    }

    if (showFeedbackDialog) {
      FeedbackDialog(
        onDismiss = { showFeedbackDialog = false }
      )
    }

    if (showAboutSheet) {
      AboutSheet(
        sheetState = aboutSheetState,
        onDismiss = {
          coroutineScope.launch {
            aboutSheetState.hide()
            showAboutSheet = false
          }
        },
        onOpenFeedback = {
          showFeedbackDialog = true
        }
      )
    }

    if (showExportCsvDialog) {
      ExportCsvDialog(
        transactions = allTransactions,
        categories = categories,
        accounts = accounts,
        currencySymbol = currencySymbol,
        onDismiss = { showExportCsvDialog = false }
      )
    }

    if (showCustomizeHomeScreenDialog) {
      CustomizeHomeScreenDialog(
        currentConfig = homeScreenConfig,
        onDismiss = { showCustomizeHomeScreenDialog = false },
        onSaveConfig = { newConfig -> viewModel.updateHomeScreenConfig(newConfig) },
        onResetToDefault = { viewModel.resetHomeScreenConfig() }
      )
    }
  }
}
