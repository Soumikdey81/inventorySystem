package com.example.inventorysystem.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

/**
 * Represents an individual inventory entry.
 * Linked to InventoryFile through fileId.
 */
@Entity(tableName = "inventory_table")
data class InventoryItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fileId: Long,   // foreign key to InventoryFile.id
    val itemName: String,
    val dateOfImport: Date,
    val seller: String,
    val quantity: Int,
    val costPrice: Double,
    val sellingPrice: Double,
    val cgst: Double,
    val igst: Double,
    val sgst: Double
)
