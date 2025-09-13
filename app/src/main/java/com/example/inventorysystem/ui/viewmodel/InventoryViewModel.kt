package com.example.inventorysystem.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.inventorysystem.data.InventoryFile
import com.example.inventorysystem.data.InventoryItem
import com.example.inventorysystem.data.db.InventoryDatabase
import com.example.inventorysystem.repository.InventoryRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flowOf

@OptIn(ExperimentalCoroutinesApi::class)
class InventoryViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = InventoryDatabase.getDatabase(application).inventoryDao()
    private val repo = InventoryRepository(dao)

    // selected fileId state
    private val _selectedFileId = MutableStateFlow<Long?>(null)
    val selectedFileId: StateFlow<Long?> = _selectedFileId.asStateFlow()

    // files list
    val files: StateFlow<List<InventoryFile>> = repo.getAllFiles()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // items for selected file
    val allItems: StateFlow<List<InventoryItem>> = _selectedFileId
        .flatMapLatest { fileId ->
            if (fileId == null) flowOf(emptyList()) else repo.getItemsForFile(fileId)
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // operations
    fun selectFile(id: Long) {
        _selectedFileId.value = id
    }

    fun createFile(name: String) {
        viewModelScope.launch {
            try {
                val file = InventoryFile(name = name, createdAt = System.currentTimeMillis())
                val newId = repo.insertFile(file)
                _selectedFileId.value = newId
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun deleteFile(file: InventoryFile) {
        viewModelScope.launch {
            try {
                repo.deleteFile(file)
                if (selectedFileId.value == file.id) {
                    _selectedFileId.value = null
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun renameFile(file: InventoryFile, newName: String) {
        viewModelScope.launch {
            try {
                val updated = file.copy(name = newName)
                repo.updateFile(updated)
                // keep selection pointing to same id
                if (selectedFileId.value == file.id) {
                    _selectedFileId.value = updated.id
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun insert(item: InventoryItem) {
        viewModelScope.launch {
            try {
                repo.insertItem(item)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun update(item: InventoryItem) {
        viewModelScope.launch {
            try {
                repo.updateItem(item)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun delete(item: InventoryItem) {
        viewModelScope.launch {
            try {
                repo.deleteItem(item)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    @Suppress("unused")
    fun exportCsv(
        context: Context,
        items: List<InventoryItem>,
        fileName: String,
        onComplete: (String) -> Unit
    ) {
        viewModelScope.launch {
            val path = com.example.inventorysystem.util.ExportUtil.createCsv(context, items, fileName)
            onComplete(path)
        }
    }

    
    @Suppress("unused")
    fun exportXls(
        context: Context,
        items: List<InventoryItem>,
        fileName: String,
        onComplete: (String) -> Unit
    ) {
        viewModelScope.launch {
            val path = com.example.inventorysystem.util.ExportUtil.createXls(context, items, fileName)
            onComplete(path)
        }
    }

@Suppress("unused")
    fun exportPdf(
        context: Context,
        items: List<InventoryItem>,
        fileName: String,
        onComplete: (String) -> Unit
    ) {
        viewModelScope.launch {
            val path = com.example.inventorysystem.util.ExportUtil.createPdf(context, items, fileName)
            onComplete(path)
        }
    }
}
