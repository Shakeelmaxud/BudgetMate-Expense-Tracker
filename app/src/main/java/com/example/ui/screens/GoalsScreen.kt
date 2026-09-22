package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AccountEntity
import com.example.data.model.GoalEntity
import com.example.ui.components.AddGoalDialog
import com.example.ui.components.CategoryIconHelper
import com.example.ui.components.ContributeGoalDialog
import com.example.ui.theme.IncomeGreen

@Composable
fun GoalsScreen(
  goals: List<GoalEntity>,
  accounts: List<AccountEntity>,
  onAddGoal: (name: String, target: Double, initial: Double, colorHex: Long) -> Unit,
  onDeleteGoal: (GoalEntity) -> Unit,
  onContributeToGoal: (goalId: Long, amount: Double, accountId: Long) -> Unit
) {
  var showAddDialog by remember { mutableStateOf(false) }
  var goalForContribute by remember { mutableStateOf<GoalEntity?>(null) }

  val totalSaved = goals.sumOf { it.currentAmount }
  val totalTarget = goals.sumOf { it.targetAmount }
  val totalProgress = if (totalTarget > 0) (totalSaved / totalTarget).toFloat() else 0f

  Scaffold(
    floatingActionButton = {
      FloatingActionButton(
        onClick = { showAddDialog = true },
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier.testTag("fab_add_goal")
      ) {
        Icon(Icons.Default.Add, contentDescription = "Add Goal")
      }
    },
    containerColor = MaterialTheme.colorScheme.background
  ) { paddingValues ->
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues),
      contentPadding = PaddingValues(bottom = 80.dp)
    ) {
      // 1. Overall Goals Summary Card
      item {
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .testTag("goals_summary_card"),
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
          ),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
          Column(modifier = Modifier.padding(20.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "Total Savings Progress",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = "${(totalProgress * 100).toInt()}%",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.primary
              )
            }

            Spacer(modifier = Modifier.height(12.dp))

            LinearProgressIndicator(
              progress = { totalProgress.coerceIn(0f, 1f) },
              modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(5.dp)),
              color = MaterialTheme.colorScheme.primary,
              trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Column {
                Text("Saved So Far", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                  CategoryIconHelper.formatCurrency(totalSaved),
                  fontWeight = FontWeight.Bold,
                  fontSize = 15.sp,
                  color = IncomeGreen
                )
              }
              Column(horizontalAlignment = Alignment.End) {
                Text("Total Target", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                  CategoryIconHelper.formatCurrency(totalTarget),
                  fontWeight = FontWeight.Bold,
                  fontSize = 15.sp,
                  color = MaterialTheme.colorScheme.onSurface
                )
              }
            }
          }
        }
      }

      // Goals List Header
      item {
        Text(
          text = "Active Savings Goals",
          fontWeight = FontWeight.Bold,
          fontSize = 16.sp,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
      }

      if (goals.isEmpty()) {
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(40.dp),
            contentAlignment = Alignment.Center
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Icon(
                Icons.Default.Flag,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
              )
              Spacer(modifier = Modifier.height(12.dp))
              Text("No savings goals yet", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
              Text("Set a goal for an emergency fund, vacation, or purchase", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
          }
        }
      } else {
        items(goals, key = { it.id }) { goal ->
          val progress = if (goal.targetAmount > 0) (goal.currentAmount / goal.targetAmount).toFloat() else 0f
          val goalColor = Color(goal.colorHex)
          val isReached = goal.currentAmount >= goal.targetAmount

          Card(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 6.dp)
              .testTag("goal_card_${goal.id}"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Box(
                    modifier = Modifier
                      .size(38.dp)
                      .clip(CircleShape)
                      .background(goalColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(
                      Icons.Default.Savings,
                      contentDescription = null,
                      tint = goalColor,
                      modifier = Modifier.size(20.dp)
                    )
                  }

                  Spacer(modifier = Modifier.width(12.dp))

                  Column {
                    Text(
                      text = goal.name,
                      fontWeight = FontWeight.SemiBold,
                      fontSize = 16.sp,
                      color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                      text = if (isReached) "Goal completed!" else "${(progress * 100).toInt()}% completed",
                      fontSize = 12.sp,
                      fontWeight = if (isReached) FontWeight.Bold else FontWeight.Normal,
                      color = if (isReached) IncomeGreen else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                  }
                }

                IconButton(
                  onClick = { onDeleteGoal(goal) },
                  modifier = Modifier.testTag("delete_goal_${goal.id}")
                ) {
                  Icon(
                    Icons.Default.DeleteOutline,
                    contentDescription = "Delete Goal",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }

              Spacer(modifier = Modifier.height(12.dp))

              LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                  .fillMaxWidth()
                  .height(8.dp)
                  .clip(RoundedCornerShape(4.dp)),
                color = if (isReached) IncomeGreen else goalColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
              )

              Spacer(modifier = Modifier.height(10.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "${CategoryIconHelper.formatCurrency(goal.currentAmount)} / ${CategoryIconHelper.formatCurrency(goal.targetAmount)}",
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Medium,
                  color = MaterialTheme.colorScheme.onSurface
                )

                Button(
                  onClick = { goalForContribute = goal },
                  shape = RoundedCornerShape(20.dp),
                  contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                  colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                  modifier = Modifier.testTag("contribute_button_${goal.id}")
                ) {
                  Text(
                    text = "+ Add Funds",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                  )
                }
              }
            }
          }
        }
      }
    }

    if (showAddDialog) {
      AddGoalDialog(
        onDismiss = { showAddDialog = false },
        onSave = { name, target, initial, colorHex ->
          onAddGoal(name, target, initial, colorHex)
          showAddDialog = false
        }
      )
    }

    goalForContribute?.let { goal ->
      ContributeGoalDialog(
        goalName = goal.name,
        accounts = accounts,
        onDismiss = { goalForContribute = null },
        onContribute = { amount, accountId ->
          onContributeToGoal(goal.id, amount, accountId)
          goalForContribute = null
        }
      )
    }
  }
}
