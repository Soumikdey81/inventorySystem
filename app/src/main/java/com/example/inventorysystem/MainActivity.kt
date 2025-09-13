package com.example.inventorysystem

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.inventorysystem.data.InventoryItem
import com.example.inventorysystem.ui.screens.AddEditItemScreen
import com.example.inventorysystem.ui.screens.InventoryListScreen
import com.example.inventorysystem.ui.screens.HomeScreen
import com.example.inventorysystem.ui.theme.InventorySystemTheme
import com.example.inventorysystem.ui.viewmodel.InventoryViewModel
import com.example.inventorysystem.util.ExportUtil

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            InventorySystemTheme {
                val nav = rememberNavController()
                val vm: InventoryViewModel = viewModel()

                val items by vm.allItems.collectAsState(initial = emptyList())
                val selectedFileId by vm.selectedFileId.collectAsState(initial = null)

                NavHost(navController = nav, startDestination = "home") {

                    composable("home") {
                        HomeScreen(viewModel = vm, onOpenFile = { id ->
                            nav.navigate("list")
                        })
                    }

                    composable("list") {
                        InventoryListScreen(
                            viewModel = vm,
                            onAddClick = { nav.navigate("add") },
                            onEditClick = { item -> nav.navigate("edit/${item.id}") },
                            onDeleteClick = { item -> vm.delete(item) },
                            onExportClick = {
                                vm.exportXls(this@MainActivity, items, "inventory_export") { path ->
                                    val uri = ExportUtil.getUriForFile(this@MainActivity, path)
                                    val share = Intent(Intent.ACTION_SEND).apply {
                                        // use Excel MIME type for .xls
                                        type = "application/vnd.ms-excel"
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    startActivity(Intent.createChooser(share, "Share Excel"))
                                }
                            }
                        )
                    }

                    composable("add") {
                        val fileId = selectedFileId
                        if (fileId == null) {
                            nav.popBackStack()
                        } else {
                            AddEditItemScreen(
                                itemToEdit = null,
                                currentFileId = fileId,
                                onSave = {
                                    vm.insert(it)
                                    nav.popBackStack()
                                },
                                onCancel = { nav.popBackStack() }
                            )
                        }
                    }

                    composable(
                        route = "edit/{itemId}",
                        arguments = listOf(navArgument("itemId") { type = NavType.IntType })
                    ) { backStack ->
                        val itemId = backStack.arguments?.getInt("itemId") ?: 0
                        val item: InventoryItem? = items.find { it.id == itemId }
                        val fileId = selectedFileId ?: 0L
                        if (item != null) {
                            AddEditItemScreen(
                                itemToEdit = item,
                                currentFileId = fileId,
                                onSave = {
                                    vm.update(it)
                                    nav.popBackStack()
                                },
                                onCancel = { nav.popBackStack() }
                            )
                        } else {
                            nav.popBackStack()
                        }
                    }
                }
            }
        }
    }
}
