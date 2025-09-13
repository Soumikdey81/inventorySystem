package com.example.inventorysystem.repository

import com.example.inventorysystem.data.InventoryFile
import com.example.inventorysystem.data.InventoryItem
import com.example.inventorysystem.data.dao.InventoryDao
import kotlinx.coroutines.flow.Flow

class InventoryRepository(private val dao: InventoryDao) {
    fun getItemsForFile(fileId: Long): Flow<List<InventoryItem>> = dao.getItemsForFile(fileId)
    suspend fun insertItem(item: InventoryItem) = dao.insert(item)
    suspend fun updateItem(item: InventoryItem) = dao.update(item)
    suspend fun deleteItem(item: InventoryItem) = dao.delete(item)

    fun getAllFiles(): Flow<List<InventoryFile>> = dao.getAllFiles()
    suspend fun insertFile(file: InventoryFile): Long = dao.insertFile(file)
    suspend fun updateFile(file: InventoryFile) = dao.updateFile(file)
    suspend fun deleteFile(file: InventoryFile) = dao.deleteFile(file)
}
