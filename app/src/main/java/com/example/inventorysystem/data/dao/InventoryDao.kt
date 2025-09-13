package com.example.inventorysystem.data.dao

import androidx.room.*
import com.example.inventorysystem.data.InventoryFile
import com.example.inventorysystem.data.InventoryItem
import kotlinx.coroutines.flow.Flow

@Dao
interface InventoryDao {
    // items
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(item: InventoryItem)
    @Update suspend fun update(item: InventoryItem)
    @Delete suspend fun delete(item: InventoryItem)

    @Query("SELECT * FROM inventory_table WHERE fileId = :fileId ORDER BY id ASC")
    fun getItemsForFile(fileId: Long): Flow<List<InventoryItem>>

    // files
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertFile(file: InventoryFile): Long
    @Query("SELECT * FROM files_table ORDER BY createdAt DESC")
    fun getAllFiles(): Flow<List<InventoryFile>>
    @Update suspend fun updateFile(file: InventoryFile)
    @Delete suspend fun deleteFile(file: InventoryFile)
}
