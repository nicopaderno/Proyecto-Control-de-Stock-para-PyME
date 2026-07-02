package presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import presentation.component.FormField
import presentation.viewmodel.ProductViewModel

@Composable
fun ProductListScreen(viewModel: ProductViewModel) {
    val products = viewModel.products.value
    val isLoading = viewModel.isLoading.value
    val error = viewModel.error.value
    val showFormDialog = remember { mutableStateOf(false) }
    val editingProduct = remember { mutableStateOf<domain.model.Product?>(null) }
    val searchQuery = remember { mutableStateOf("") }

    val filteredProducts = remember(products, searchQuery.value) {
        val query = searchQuery.value.trim().lowercase()
        if (query.isEmpty()) {
            products
        } else {
            products.filter { product ->
                product.name.lowercase().contains(query) ||
                    product.barcode?.lowercase()?.contains(query) == true ||
                    product.description.lowercase().contains(query)
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.loadProducts()
    }

    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }
    } else {
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
            ) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "📋 Productos",
                            style = MaterialTheme.typography.headlineMedium,
                            modifier = Modifier.weight(1f),
                        )
                        Button(
                            onClick = {
                                editingProduct.value = null
                                showFormDialog.value = true
                            },
                        ) {
                            Text("+ Nuevo")
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = searchQuery.value,
                        onValueChange = { searchQuery.value = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        placeholder = { Text("Buscar por nombre, código o descripción...") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Buscar",
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.value.isNotEmpty()) {
                                IconButton(onClick = { searchQuery.value = "" }) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Limpiar búsqueda",
                                    )
                                }
                            }
                        },
                        singleLine = true,
                    )
                }

                if (!error.isNullOrEmpty()) {
                    item {
                        Text(
                            text = "Error: $error",
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(bottom = 16.dp),
                        )
                    }
                }

                item {
                    val countText = if (searchQuery.value.isNotEmpty()) {
                        "Mostrando ${filteredProducts.size} de ${products.size} productos"
                    } else {
                        "Total: ${products.size} productos"
                    }
                    Text(
                        text = countText,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(bottom = 16.dp),
                    )
                }

                if (filteredProducts.isEmpty()) {
                    item {
                        Text(
                            text = if (searchQuery.value.isNotEmpty())
                                "No se encontraron productos para \"${searchQuery.value}\"."
                            else
                                "No hay productos. Crea uno para comenzar.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    items(filteredProducts) { product ->
                        ProductListItem(
                            product = product,
                            onEdit = {
                                editingProduct.value = product
                                showFormDialog.value = true
                            },
                            onDelete = {
                                product.id?.let { id ->
                                    viewModel.deleteProduct(id)
                                }
                            },
                        )
                    }
                }
            }

            if (showFormDialog.value) {
                ProductFormDialog(
                    viewModel = viewModel,
                    editingProduct = editingProduct.value,
                    onDismiss = {
                        showFormDialog.value = false
                        editingProduct.value = null
                    },
                )
            }
        }
    }
}

@Composable
private fun ProductListItem(
    product: domain.model.Product,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = "Stock: ${product.currentStock}/${product.minimumStock} | Precio: $${String.format("%.2f", product.price)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (!product.barcode.isNullOrBlank()) {
                    Text(
                        text = "Codigo: ${product.barcode}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Button(onClick = onEdit, modifier = Modifier.padding(4.dp)) {
                Text("Editar")
            }
            Button(onClick = onDelete, modifier = Modifier.padding(4.dp)) {
                Text("Eliminar")
            }
        }
    }
}

@Composable
private fun ProductFormDialog(
    viewModel: ProductViewModel,
    editingProduct: domain.model.Product?,
    onDismiss: () -> Unit,
) {
    val editingProductId = editingProduct?.id
    val name = remember(editingProductId) { mutableStateOf(editingProduct?.name ?: "") }
    val barcode = remember(editingProductId) { mutableStateOf(editingProduct?.barcode ?: "") }
    val description = remember(editingProductId) { mutableStateOf(editingProduct?.description ?: "") }
    val price = remember(editingProductId) { mutableStateOf(editingProduct?.price?.toString() ?: "") }
    val currentStock = remember(editingProductId) { mutableStateOf(editingProduct?.currentStock?.toString() ?: "") }
    val minimumStock = remember(editingProductId) { mutableStateOf(editingProduct?.minimumStock?.toString() ?: "") }
    val unit = remember(editingProductId) { mutableStateOf(editingProduct?.unit ?: "unit") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.3f)),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .padding(16.dp),
            color = MaterialTheme.colorScheme.background,
            tonalElevation = 8.dp,
        ) {
            LazyColumn(
                modifier = Modifier.padding(16.dp),
            ) {
                item {
                    Text(
                        text = if (editingProduct != null) "Editar Producto" else "Nuevo Producto",
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.padding(bottom = 16.dp),
                    )
                }

                item {
                    FormField(
                        label = "Nombre",
                        value = name.value,
                        onValueChange = { name.value = it },
                        modifier = Modifier.padding(bottom = 12.dp),
                    )
                }

                item {
                    FormField(
                        label = "Codigo de barras (opcional)",
                        value = barcode.value,
                        onValueChange = { barcode.value = it },
                        modifier = Modifier.padding(bottom = 12.dp),
                    )
                }

                item {
                    FormField(
                        label = "Descripción",
                        value = description.value,
                        onValueChange = { description.value = it },
                        modifier = Modifier.padding(bottom = 12.dp),
                        multiline = true,
                    )
                }

                item {
                    FormField(
                        label = "Precio",
                        value = price.value,
                        onValueChange = { price.value = it },
                        modifier = Modifier.padding(bottom = 12.dp),
                    )
                }

                item {
                    FormField(
                        label = "Stock Actual",
                        value = currentStock.value,
                        onValueChange = { currentStock.value = it },
                        modifier = Modifier.padding(bottom = 12.dp),
                    )
                }

                item {
                    FormField(
                        label = "Stock Mínimo",
                        value = minimumStock.value,
                        onValueChange = { minimumStock.value = it },
                        modifier = Modifier.padding(bottom = 12.dp),
                    )
                }

                item {
                    FormField(
                        label = "Unidad",
                        value = unit.value,
                        onValueChange = { unit.value = it },
                        modifier = Modifier.padding(bottom = 16.dp),
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                    ) {
                        Button(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Cancelar")
                        }

                        Button(
                            onClick = {
                                if (name.value.isNotEmpty() && price.value.isNotEmpty() && currentStock.value.isNotEmpty()) {
                                    if (editingProduct?.id != null) {
                                        viewModel.updateProduct(
                                            id = editingProduct.id,
                                            name = name.value,
                                            barcode = barcode.value,
                                            description = description.value,
                                            price = price.value.toDoubleOrNull() ?: 0.0,
                                            currentStock = currentStock.value.toIntOrNull() ?: 0,
                                            minimumStock = minimumStock.value.toIntOrNull() ?: 0,
                                            unit = unit.value,
                                        )
                                    } else {
                                        viewModel.createProduct(
                                            name = name.value,
                                            barcode = barcode.value,
                                            description = description.value,
                                            price = price.value.toDoubleOrNull() ?: 0.0,
                                            currentStock = currentStock.value.toIntOrNull() ?: 0,
                                            minimumStock = minimumStock.value.toIntOrNull() ?: 0,
                                            unit = unit.value,
                                        )
                                    }
                                    onDismiss()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 8.dp),
                        ) {
                            Text(if (editingProduct != null) "Actualizar" else "Guardar")
                        }
                    }
                }
            }
        }
    }
}


