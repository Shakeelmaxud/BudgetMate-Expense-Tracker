package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ExpenseRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageTitlesSheet(
  sheetState: SheetState,
  titles: List<String>,
  onDismiss: () -> Unit,
  onAddTitle: (String) -> Unit,
  onEditTitle: (oldTitle: String, newTitle: String) -> Unit,
  onDeleteTitle: (String) -> Unit
) {
  var searchQuery by remember { mutableStateOf("") }
  var newTitleInput by remember { mutableStateOf("") }
  var editingTitle by remember { mutableStateOf<String?>(null) }
  var editedTitleText by remember { mutableStateOf("") }
  var deletingTitle by remember { mutableStateOf<String?>(null) }

  val filteredTitles = titles.filter {
    searchQuery.isBlank() || it.contains(searchQuery.trim(), ignoreCase = true)
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = MaterialTheme.colorScheme.surface,
    modifier = Modifier.testTag("manage_titles_sheet")
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .padding(bottom = 32.dp)
    ) {
      // Header
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "Transaction Titles",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
          )
          Text(
            text = "${titles.size} frequent payees & descriptions",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_titles_sheet")) {
          Icon(Icons.Default.Close, contentDescription = "Close")
        }
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Add New Title Input
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        OutlinedTextField(
          value = newTitleInput,
          onValueChange = { newTitleInput = it },
          placeholder = { Text("Add new title (e.g. Cinema, Gym)") },
          singleLine = true,
          modifier = Modifier
            .weight(1f)
            .testTag("new_title_input"),
          shape = RoundedCornerShape(12.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Button(
          onClick = {
            if (newTitleInput.isNotBlank()) {
              onAddTitle(newTitleInput.trim())
              newTitleInput = ""
            }
          },
          enabled = newTitleInput.isNotBlank(),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.testTag("add_title_button")
        ) {
          Icon(Icons.Default.Add, contentDescription = "Add")
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Search Field
      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        placeholder = { Text("Search titles...") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        trailingIcon = if (searchQuery.isNotEmpty()) {
          {
            IconButton(onClick = { searchQuery = "" }) {
              Icon(Icons.Default.Close, contentDescription = "Clear")
            }
          }
        } else null,
        singleLine = true,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("search_titles_input"),
        shape = RoundedCornerShape(12.dp)
      )

      Spacer(modifier = Modifier.height(16.dp))

      // Titles List
      if (filteredTitles.isEmpty()) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
          contentAlignment = Alignment.Center
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
              imageVector = Icons.Default.Title,
              contentDescription = null,
              modifier = Modifier.size(40.dp),
              tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = if (searchQuery.isNotEmpty()) "No matching titles" else "No titles saved yet",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier
            .fillMaxWidth()
            .height(300.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          items(filteredTitles, key = { it }) { title ->
            Card(
              modifier = Modifier
                .fillMaxWidth()
                .testTag("title_item_$title"),
              shape = RoundedCornerShape(12.dp),
              colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
              )
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Box(
                  modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Default.Title,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                  )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                  text = title,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 15.sp,
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.weight(1f)
                )

                // Edit Button
                IconButton(
                  onClick = {
                    editingTitle = title
                    editedTitleText = title
                  },
                  modifier = Modifier.size(36.dp)
                ) {
                  Icon(
                    Icons.Default.Edit,
                    contentDescription = "Edit",
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.primary
                  )
                }

                // Delete Button
                IconButton(
                  onClick = { deletingTitle = title },
                  modifier = Modifier.size(36.dp)
                ) {
                  Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete",
                    modifier = Modifier.size(18.dp),
                    tint = ExpenseRed
                  )
                }
              }
            }
          }
        }
      }
    }

    // Edit Title Dialog
    editingTitle?.let { original ->
      AlertDialog(
        onDismissRequest = { editingTitle = null },
        title = { Text("Edit Title", fontWeight = FontWeight.Bold) },
        text = {
          OutlinedTextField(
            value = editedTitleText,
            onValueChange = { editedTitleText = it },
            label = { Text("Title Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp)
          )
        },
        confirmButton = {
          Button(
            onClick = {
              if (editedTitleText.isNotBlank()) {
                onEditTitle(original, editedTitleText.trim())
                editingTitle = null
              }
            },
            enabled = editedTitleText.isNotBlank()
          ) {
            Text("Save")
          }
        },
        dismissButton = {
          TextButton(onClick = { editingTitle = null }) {
            Text("Cancel")
          }
        }
      )
    }

    // Delete Title Confirmation Dialog
    deletingTitle?.let { titleToDelete ->
      AlertDialog(
        onDismissRequest = { deletingTitle = null },
        title = { Text("Delete Title", fontWeight = FontWeight.Bold) },
        text = { Text("Are you sure you want to remove '$titleToDelete' from frequent titles?") },
        confirmButton = {
          Button(
            onClick = {
              onDeleteTitle(titleToDelete)
              deletingTitle = null
            },
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = ExpenseRed)
          ) {
            Text("Delete")
          }
        },
        dismissButton = {
          TextButton(onClick = { deletingTitle = null }) {
            Text("Cancel")
          }
        }
      )
    }
  }
}
