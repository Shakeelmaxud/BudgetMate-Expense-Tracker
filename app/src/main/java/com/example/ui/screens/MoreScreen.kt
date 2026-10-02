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
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DashboardCustomize
import androidx.compose.material.icons.filled.Dataset
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

data class MoreGridTile(
  val title: String,
  val subtitle: String,
  val icon: ImageVector,
  val iconBgColor: Color,
  val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreScreen(
  onOpenEditNavTabs: () -> Unit,
  onOpenEditData: () -> Unit,
  onOpenSummary: () -> Unit,
  onOpenCalendar: () -> Unit,
  onOpenSubscriptions: () -> Unit,
  onOpenScheduled: () -> Unit,
  onOpenLoans: () -> Unit,
  onOpenActivityLog: () -> Unit,
  onOpenSettings: () -> Unit,
  onOpenFeedback: () -> Unit,
  onOpenAbout: () -> Unit,
  onOpenExportCsv: () -> Unit = {},
  onOpenManageCategories: () -> Unit = {},
  onToggleTheme: () -> Unit = {},
  onOpenCustomizeHome: () -> Unit = {}
) {
  val tiles = listOf(
    MoreGridTile(
      title = "Categories & Types",
      subtitle = "Add, edit or delete income & expense types",
      icon = Icons.Default.Category,
      iconBgColor = Color(0xFFF43F5E),
      onClick = onOpenManageCategories
    ),
    MoreGridTile(
      title = "Customize Home Screen",
      subtitle = "Show or hide widgets & spending trend graph",
      icon = Icons.Default.DashboardCustomize,
      iconBgColor = Color(0xFF0EA5E9),
      onClick = onOpenCustomizeHome
    ),
    MoreGridTile(
      title = "Switch Theme Mode",
      subtitle = "Toggle dark, light or system appearance",
      icon = Icons.Default.Brightness4,
      iconBgColor = Color(0xFF8B5CF6),
      onClick = onToggleTheme
    ),
    MoreGridTile(
      title = "Edit Navigation Bar",
      subtitle = "Customize bottom bar tabs & order",
      icon = Icons.Default.ViewCarousel,
      iconBgColor = Color(0xFF6366F1),
      onClick = onOpenEditNavTabs
    ),
    MoreGridTile(
      title = "Export to CSV",
      subtitle = "Spreadsheet export of transactions",
      icon = Icons.Default.TableChart,
      iconBgColor = Color(0xFF059669),
      onClick = onOpenExportCsv
    ),
    MoreGridTile(
      title = "Edit, Delete Data",
      subtitle = "Manage accounts, categories & budgets",
      icon = Icons.Default.Dataset,
      iconBgColor = Color(0xFF3B82F6),
      onClick = onOpenEditData
    ),
    MoreGridTile(
      title = "All Spending Summary",
      subtitle = "Net totals, trajectory & breakdown",
      icon = Icons.Default.Analytics,
      iconBgColor = Color(0xFF10B981),
      onClick = onOpenSummary
    ),
    MoreGridTile(
      title = "Calendar",
      subtitle = "Daily expense & income view",
      icon = Icons.Default.CalendarMonth,
      iconBgColor = Color(0xFFF59E0B),
      onClick = onOpenCalendar
    ),
    MoreGridTile(
      title = "Subscriptions",
      subtitle = "Track recurring monthly/yearly services",
      icon = Icons.Default.Subscriptions,
      iconBgColor = Color(0xFFEC4899),
      onClick = onOpenSubscriptions
    ),
    MoreGridTile(
      title = "Scheduled Transactions",
      subtitle = "Upcoming bills and salary plans",
      icon = Icons.Default.EventRepeat,
      iconBgColor = Color(0xFF8B5CF6),
      onClick = onOpenScheduled
    ),
    MoreGridTile(
      title = "Loans & Debts",
      subtitle = "Track lent and borrowed amounts",
      icon = Icons.Default.Handshake,
      iconBgColor = Color(0xFF14B8A6),
      onClick = onOpenLoans
    ),
    MoreGridTile(
      title = "Activity Log",
      subtitle = "Audit history & restore deleted data",
      icon = Icons.Default.History,
      iconBgColor = Color(0xFF06B6D4),
      onClick = onOpenActivityLog
    ),
    MoreGridTile(
      title = "Settings",
      subtitle = "Theme, currency, reminders & backup",
      icon = Icons.Default.Settings,
      iconBgColor = Color(0xFF64748B),
      onClick = onOpenSettings
    ),
    MoreGridTile(
      title = "Feedback",
      subtitle = "Contact virtualshakeel@gmail.com",
      icon = Icons.Default.Email,
      iconBgColor = Color(0xFF0EA5E9),
      onClick = onOpenFeedback
    ),
    MoreGridTile(
      title = "About",
      subtitle = "Shakeel Ahmad • Pakistan • 100% Free",
      icon = Icons.Default.Info,
      iconBgColor = Color(0xFF10B981),
      onClick = onOpenAbout
    )
  )

  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp)
      .padding(bottom = 90.dp)
  ) {
    Spacer(modifier = Modifier.height(12.dp))

    // 1. BudgetMate Brand Header Card
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .clickable { onOpenAbout() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
          containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        )
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(52.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.Center
          ) {
            androidx.compose.foundation.Image(
              painter = painterResource(id = R.drawable.ic_budgetmate_logo),
              contentDescription = "BudgetMate Logo",
              modifier = Modifier.size(46.dp)
            )
          }

          Spacer(modifier = Modifier.width(14.dp))

          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "BudgetMate",
              fontWeight = FontWeight.Bold,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary
            )
            Text(
              text = "Expense Tracker • 100% Offline & Private",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = "Tap to view app info & developer details",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.outline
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

      Spacer(modifier = Modifier.height(18.dp))

      Text(
        text = "Features & Tools",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
      )

      Spacer(modifier = Modifier.height(10.dp))

      // List of feature tiles
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        tiles.forEach { tile ->
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
            modifier = Modifier
              .fillMaxWidth()
              .clickable { tile.onClick() }
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(42.dp)
                  .clip(CircleShape)
                  .background(tile.iconBgColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = tile.icon,
                  contentDescription = tile.title,
                  tint = tile.iconBgColor,
                  modifier = Modifier.size(22.dp)
                )
              }

              Spacer(modifier = Modifier.width(14.dp))

              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = tile.title,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 15.sp
                )
                Text(
                  text = tile.subtitle,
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
      }
    }
  }
