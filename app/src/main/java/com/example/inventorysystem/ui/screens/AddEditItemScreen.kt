package com.example.inventorysystem.ui.screens

import android.app.DatePickerDialog
import android.widget.DatePicker
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.inventorysystem.data.InventoryItem
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditItemScreen(
    itemToEdit: InventoryItem? = null,
    currentFileId: Long,
    onSave: (InventoryItem) -> Unit,
    onCancel: () -> Unit
) {
    var itemName by remember { mutableStateOf(itemToEdit?.itemName ?: "") }
    var seller by remember { mutableStateOf(itemToEdit?.seller ?: "") }
    var quantity by remember { mutableStateOf(itemToEdit?.quantity?.toString() ?: "") }
    var costPrice by remember { mutableStateOf(itemToEdit?.costPrice?.toString() ?: "") }
    var sellingPrice by remember { mutableStateOf(itemToEdit?.sellingPrice?.toString() ?: "") }
    var cgst by remember { mutableStateOf(itemToEdit?.cgst?.toString() ?: "") }
    var igst by remember { mutableStateOf(itemToEdit?.igst?.toString() ?: "") }
    var sgst by remember { mutableStateOf(itemToEdit?.sgst?.toString() ?: "") }

    val calendar = remember { Calendar.getInstance() }
    val initial = itemToEdit?.dateOfImport ?: Date()
    LaunchedEffect(itemToEdit) { calendar.time = initial }
    var dateOfImport by remember { mutableStateOf(calendar.time) }
    val dateFmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    val ctx = LocalContext.current

    val datePicker = DatePickerDialog(
        ctx,
        { _: DatePicker, y: Int, m: Int, d: Int ->
            calendar.set(y, m, d); dateOfImport = calendar.time
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)
    )

    Scaffold(topBar = { CenterAlignedTopAppBar(title = { Text(if (itemToEdit==null) "Add Item" else "Edit Item") }) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState())) {
            OutlinedTextField(itemName, { itemName = it }, label = { Text("Item Name") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(dateFmt.format(dateOfImport), {}, label = { Text("Date of Import (tap)") },
                modifier = Modifier.fillMaxWidth().clickable { datePicker.show() },
                readOnly = true
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(seller, { seller = it }, label = { Text("Seller") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(quantity, { quantity = it.filter { ch -> ch.isDigit() } }, label = { Text("Quantity") }, modifier = Modifier.weight(1f))
                OutlinedTextField(costPrice, { costPrice = it }, label = { Text("Cost (₹)") }, modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(sellingPrice, { sellingPrice = it }, label = { Text("Selling Price (₹)") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(cgst, { cgst = it }, label = { Text("CGST (%)") }, modifier = Modifier.weight(1f))
                OutlinedTextField(igst, { igst = it }, label = { Text("IGST (%)") }, modifier = Modifier.weight(1f))
                OutlinedTextField(sgst, { sgst = it }, label = { Text("SGST (%)") }, modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) { Text("Cancel") }
                Button(onClick = {
                    val item = InventoryItem(
                        id = itemToEdit?.id ?: 0,
                        fileId = currentFileId,
                        itemName = itemName.trim(),
                        dateOfImport = dateOfImport,
                        seller = seller.trim(),
                        quantity = quantity.toIntOrNull() ?: 0,
                        costPrice = costPrice.toDoubleOrNull() ?: 0.0,
                        sellingPrice = sellingPrice.toDoubleOrNull() ?: 0.0,
                        cgst = cgst.toDoubleOrNull() ?: 0.0,
                        igst = igst.toDoubleOrNull() ?: 0.0,
                        sgst = sgst.toDoubleOrNull() ?: 0.0
                    )
                    onSave(item)
                }, modifier = Modifier.weight(1f)) { Text("Save") }
            }
        }
    }
}
