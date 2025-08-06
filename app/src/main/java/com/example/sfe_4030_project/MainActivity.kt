package com.example.sfe_4030_project

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sfe_4030_project.ui.theme.SFE4030ProjectTheme

data class Product(val name: String, val quantity: Int)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SFE4030ProjectTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ProductInventoryScreen()
                }
            }
        }
    }
}

@Composable
fun ProductInventoryScreen() {
    var productName by remember { mutableStateOf("") }
    var productQuantity by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }

    val productList = remember { mutableStateListOf<Product>() }
    var editingIndex by remember { mutableStateOf(-1) }  // -1 = not editing

    Column(modifier = Modifier
        .padding(16.dp)
        .fillMaxSize()) {

        Text(text = "Product Inventory", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))

        // 🔍 Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text("Search Products") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        // ✏️ Name input
        OutlinedTextField(
            value = productName,
            onValueChange = { productName = it },
            label = { Text("Product Name") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        // 🔢 Quantity input
        OutlinedTextField(
            value = productQuantity,
            onValueChange = { productQuantity = it },
            label = { Text("Quantity") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // ➕ Add or ✅ Update button
        Button(
            onClick = {
                val quantity = productQuantity.toIntOrNull()
                if (productName.isNotBlank() && quantity != null) {
                    if (editingIndex >= 0) {
                        // ✅ Update product
                        productList[editingIndex] = Product(productName, quantity)
                        editingIndex = -1
                    } else {
                        // ➕ Add new product
                        productList.add(Product(productName, quantity))
                    }
                    productName = ""
                    productQuantity = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (editingIndex >= 0) "Update Product" else "Add Product")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(text = "Products List", style = MaterialTheme.typography.titleMedium)

        // 🔍 Filter list based on search query
        val filteredProducts = productList.filter {
            it.name.contains(searchQuery, ignoreCase = true)
        }

        LazyColumn {
            items(filteredProducts.indices.toList()) { index ->
                val product = filteredProducts[index]
                ProductItem(
                    product = product,
                    onDelete = {
                        productList.remove(product)
                        if (editingIndex == index) {
                            editingIndex = -1
                            productName = ""
                            productQuantity = ""
                        }
                    },
                    onEdit = {
                        editingIndex = productList.indexOf(product)
                        productName = product.name
                        productQuantity = product.quantity.toString()
                    }
                )
            }
        }
    }
}


@Composable
fun ProductItem(product: Product, onDelete: () -> Unit, onEdit: () -> Unit) {
    Card(modifier = Modifier
        .padding(vertical = 4.dp)
        .fillMaxWidth()) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = product.name, style = MaterialTheme.typography.bodyLarge)
                Text(text = "Quantity: ${product.quantity}", style = MaterialTheme.typography.bodyMedium)
            }
            Row {
                Button(onClick = onEdit, modifier = Modifier.padding(end = 8.dp)) {
                    Text("Edit")
                }
                Button(
                    onClick = onDelete,
                    colors = ButtonDefaults.buttonColors(MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            }
        }
    }
}
