package com.example.inventorysystem.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.inventorysystem.data.InventoryFile
import com.example.inventorysystem.ui.viewmodel.InventoryViewModel
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: InventoryViewModel = viewModel(),
    onOpenFile: (Long) -> Unit
) {
    val files by viewModel.files.collectAsState(initial = emptyList())
    val selectedFile by viewModel.selectedFileId.collectAsState(initial = null)

    var showCreateDialog by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf<InventoryFile?>(null) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("📦 Inventory System") },
                actions = {
                    IconButton(onClick = { /* settings */ }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
//                Column(modifier = Modifier.weight(1f)) {
//                    Text(
//                        text = files.firstOrNull { it.id == selectedFile }?.name ?: "No project selected",
//                        style = MaterialTheme.typography.titleMedium
//                    )
//                    Text(
//                        text = if (selectedFile != null) "File ID: $selectedFile" else "Create or rename a file below",
//                        style = MaterialTheme.typography.bodySmall
//                    )
//                }
                Button(onClick = { showCreateDialog = true }) {
                    Text("New File")
                }
            }

            // Files list
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(files) { file ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                            .clickable {
                                viewModel.selectFile(file.id)
                                onOpenFile(file.id)
                            }
                            .clip(RoundedCornerShape(10.dp)),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(file.name, style = MaterialTheme.typography.titleMedium)
                                // Text("ID: ${file.id}", style = MaterialTheme.typography.bodySmall)
                            }
                            TextButton(onClick = { showRenameDialog = file }) {
                                Text("Rename")
                            }
                            TextButton(onClick = { viewModel.deleteFile(file) }) {
                                Text("Delete")
                            }
                        }
                    }
                }
            }
        }

        // Create dialog
        if (showCreateDialog) {
            var newName by remember { mutableStateOf("") }
            AlertDialog(
                onDismissRequest = { showCreateDialog = false },
                title = { Text("Create New File") },
                text = {
                    OutlinedTextField(value = newName, onValueChange = { newName = it }, label = { Text("File Name") })
                },
                confirmButton = {
                    TextButton(onClick = {
                        if (newName.isNotBlank()) {
                            viewModel.createFile(newName)
                            showCreateDialog = false
                        }
                    }) { Text("Create") }
                },
                dismissButton = {
                    TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
                }
            )
        }

        // Rename dialog
        showRenameDialog?.let { file ->
            var updatedName by remember { mutableStateOf(file.name) }
            AlertDialog(
                onDismissRequest = { showRenameDialog = null },
                title = { Text("Rename File") },
                text = {
                    OutlinedTextField(value = updatedName, onValueChange = { updatedName = it }, label = { Text("File Name") })
                },
                confirmButton = {
                    TextButton(onClick = {
                        if (updatedName.isNotBlank()) {
                            viewModel.renameFile(file, updatedName)
                            showRenameDialog = null
                        }
                    }) { Text("Save") }
                },
                dismissButton = {
                    TextButton(onClick = { showRenameDialog = null }) { Text("Cancel") }
                }
            )
        }
    }
}
