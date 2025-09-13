package com.example.inventorysystem.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.inventorysystem.data.InventoryItem
import com.example.inventorysystem.ui.viewmodel.InventoryViewModel
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryListScreen(
    viewModel: InventoryViewModel = viewModel(),
    onAddClick: () -> Unit,
    onEditClick: (InventoryItem) -> Unit,
    onDeleteClick: (InventoryItem) -> Unit,
    onExportClick: () -> Unit
) {
    val items by viewModel.allItems.collectAsState(initial = emptyList())

    // get current file name from ViewModel selection
    val files by viewModel.files.collectAsState(initial = emptyList())
    val selectedFileId by viewModel.selectedFileId.collectAsState(initial = null)
    val currentFileName = files.firstOrNull { it.id == selectedFileId }?.name ?: "Inventory"

    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    var query by remember { mutableStateOf("") }
    val hScroll = rememberScrollState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(currentFileName) },
                actions = {
                    IconButton(onClick = onExportClick) {
                        Icon(Icons.Default.Share, contentDescription = "Export")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .background(MaterialTheme.colorScheme.background)
            .padding(12.dp)
        ) {
            // Header row with add button
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                // Text(currentFileName, style = MaterialTheme.typography.titleLarge)
                Button(onClick = onAddClick) { Text("Add Item") }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Filter by item name or seller") },
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Wrap header + rows inside a horizontally-scrollable container
            val totalWidth = 60.dp + 180.dp + 110.dp + 140.dp + 70.dp + 100.dp + 100.dp + 80.dp + 80.dp + 80.dp + 140.dp

            Box(modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(hScroll)
            ) {
                Column(modifier = Modifier.width(totalWidth)) {
                    // Table header
                    Row(modifier = Modifier
                        .fillMaxWidth()
                        .border(0.5.dp, Color.LightGray)
                        .padding(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TableHeader("No", 60.dp)
                        TableHeader("Item", 180.dp)
                        TableHeader("Date", 110.dp)
                        TableHeader("Seller", 140.dp)
                        TableHeader("Qty", 70.dp)
                        TableHeader("Cost", 100.dp)
                        TableHeader("Sell", 100.dp)
                        TableHeader("CGST", 80.dp)
                        TableHeader("IGST", 80.dp)
                        TableHeader("SGST", 80.dp)
                        TableHeader("Actions", 140.dp)
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Rows (vertical scrolling handled by LazyColumn)
                    LazyColumn(modifier = Modifier.fillMaxHeight()) {
                        val filtered = if (query.isBlank()) items else items.filter {
                            it.itemName.contains(query, ignoreCase = true) || it.seller.contains(query, ignoreCase = true)
                        }

                        itemsIndexed(filtered) { idx, item ->
                            Row(modifier = Modifier
                                .fillMaxWidth()
                                .border(0.4.dp, Color.LightGray)
                                .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TableCell((idx + 1).toString(), 60.dp)
                                TableCell(item.itemName, 180.dp)
                                TableCell(sdf.format(item.dateOfImport), 110.dp)
                                TableCell(item.seller, 140.dp)
                                TableCell(item.quantity.toString(), 70.dp)
                                TableCell(String.format(Locale.getDefault(), "₹%.2f", item.costPrice), 100.dp)
                                TableCell(String.format(Locale.getDefault(), "₹%.2f", item.sellingPrice), 100.dp)
                                TableCell(String.format(Locale.getDefault(), "%.2f%%", item.cgst), 80.dp)
                                TableCell(String.format(Locale.getDefault(), "%.2f%%", item.igst), 80.dp)
                                TableCell(String.format(Locale.getDefault(), "%.2f%%", item.sgst), 80.dp)
                                // Actions cell
                                Row(modifier = Modifier.width(140.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End) {
                                    IconButton(onClick = { onEditClick(item) }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                                    }
                                    IconButton(onClick = { onDeleteClick(item) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete")
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TableHeader(text: String, widthDp: androidx.compose.ui.unit.Dp) {
    Text(
        text = text,
        modifier = Modifier
            .width(widthDp)
            .padding(horizontal = 6.dp),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        fontSize = 13.sp,
        color = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
fun TableCell(text: String, widthDp: androidx.compose.ui.unit.Dp) {
    Text(
        text = text,
        modifier = Modifier
            .width(widthDp)
            .padding(horizontal = 6.dp),
        fontSize = 13.sp
    )
}
