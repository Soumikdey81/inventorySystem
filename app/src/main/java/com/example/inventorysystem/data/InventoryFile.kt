package com.example.inventorysystem.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a logical "file" or "project"
 * that groups multiple InventoryItems together.
 */
@Entity(tableName = "files_table")
data class InventoryFile(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis()
)
