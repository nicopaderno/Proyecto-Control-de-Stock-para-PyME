package presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import application.usecase.movement.MovementOrderItem
import domain.model.StockMovementType
import domain.model.Product
import domain.model.StockMovement
import presentation.viewmodel.MovementViewModel
import presentation.component.FormField
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private enum class OrderMode {
    PURCHASE,
    SALE,
}

private data class DraftOrderItem(
    val productId: Long,
    val productName: String,
    val unitPrice: Double,
    val quantity: Int,
)

private val historyDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yy")

@Composable
fun MovementScreen(viewModel: MovementViewModel) {
    val products = viewModel.products.value
    val movements = viewModel.movements.value
    val isLoading = viewModel.isLoading.value
    val error = viewModel.error.value

    var orderMode by remember { mutableStateOf(OrderMode.SALE) }
    var selectedProductId by remember { mutableStateOf<Long?>(null) }
    var quantityInput by remember { mutableStateOf("") }
    var barcodeInput by remember { mutableStateOf("") }
    var counterpartyInput by remember { mutableStateOf("") }
    var orderItems by remember { mutableStateOf<List<DraftOrderItem>>(emptyList()) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    var localFormError by remember { mutableStateOf<String?>(null) }
    var editingMovementId by remember { mutableStateOf<Long?>(null) }
    var editQuantityInput by remember { mutableStateOf("") }
    var editCustomerInput by remember { mutableStateOf("") }
    var editingOrderReference by remember { mutableStateOf<String?>(null) }
    var editOrderCustomerInput by remember { mutableStateOf("") }
    var editOrderQuantities by remember { mutableStateOf<Map<Long, String>>(emptyMap()) }
    var deletingMovementId by remember { mutableStateOf<Long?>(null) }
    var deletingOrderReference by remember { mutableStateOf<String?>(null) }

    var modeExpanded by remember { mutableStateOf(false) }
    var productExpanded by remember { mutableStateOf(false) }
    var quantityInputError by remember { mutableStateOf<String?>(null) }
    var barcodeInputError by remember { mutableStateOf<String?>(null) }
    var counterpartyInputError by remember { mutableStateOf<String?>(null) }
    var editQuantityInputError by remember { mutableStateOf<String?>(null) }
    var editCustomerInputError by remember { mutableStateOf<String?>(null) }
    var editOrderCustomerInputError by remember { mutableStateOf<String?>(null) }
    var editOrderQuantitiesError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadData()
    }

    if (isLoading && movements.isEmpty() && products.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }
    } else {
        val productNameById = products.associateBy({ it.id }, { it.name })
        val selectedProductName = products.firstOrNull { it.id == selectedProductId }?.name.orEmpty()
        val totalAmount = orderItems.sumOf { it.unitPrice * it.quantity }
        val sortedMovements = movements.sortedByDescending { it.date }
        val historyEntries = buildHistoryEntries(sortedMovements, productNameById)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            item {
                Text(
                    text = "📦 Movimientos de Stock",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(bottom = 16.dp),
                )
            }


            if (!successMessage.isNullOrBlank()) {
                item {
                    Text(
                        text = successMessage.orEmpty(),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 12.dp),
                    )
                }
            }

            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    tonalElevation = 2.dp,
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Registrar pedido",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(bottom = 12.dp),
                        )

                        Text(
                            text = "Tipo de pedido",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(bottom = 6.dp),
                        )
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { modeExpanded = !modeExpanded },
                                modifier = Modifier
                                    .fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(if (orderMode == OrderMode.PURCHASE) "Compra" else "Venta")
                                    Text("▼")
                                }
                            }

                            DropdownMenu(
                                expanded = modeExpanded,
                                onDismissRequest = { modeExpanded = false },
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Compra") },
                                    onClick = {
                                        orderMode = OrderMode.PURCHASE
                                        modeExpanded = false
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text("Venta") },
                                    onClick = {
                                        orderMode = OrderMode.SALE
                                        modeExpanded = false
                                    },
                                )
                            }
                        }

                        Text(
                            text = "Producto",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(top = 12.dp, bottom = 6.dp),
                        )
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { productExpanded = !productExpanded },
                                modifier = Modifier
                                    .fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        if (selectedProductName.isBlank()) {
                                            "Selecciona un producto"
                                        } else {
                                            selectedProductName
                                        },
                                    )
                                    Text("▼")
                                }
                            }

                            DropdownMenu(
                                expanded = productExpanded,
                                onDismissRequest = { productExpanded = false },
                            ) {
                                if (products.isEmpty()) {
                                    DropdownMenuItem(
                                        text = { Text("No hay productos cargados") },
                                        onClick = { productExpanded = false },
                                    )
                                } else {
                                    products.forEach { product ->
                                        DropdownMenuItem(
                                            text = { Text(product.name) },
                                            onClick = {
                                                selectedProductId = product.id
                                                productExpanded = false
                                            },
                                        )
                                    }
                                }
                            }
                        }

                        if (orderMode == OrderMode.SALE) {
                            FormField(
                                value = barcodeInput,
                                onValueChange = {
                                    barcodeInput = it.trim()
                                    barcodeInputError = null
                                },
                                label = "Codigo de barras",
                                placeholder = "Escanear o escribir codigo",
                                errorMessage = barcodeInputError,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp),
                            )

                            Button(
                                onClick = {
                                    barcodeInputError = null
                                    successMessage = null

                                    val barcode = barcodeInput.trim()
                                    if (barcode.isBlank()) {
                                        barcodeInputError = "Ingresa o escanea un codigo de barras"
                                        return@Button
                                    }

                                    val product = products.firstOrNull {
                                        it.barcode?.equals(barcode, ignoreCase = true) == true
                                    }
                                    if (product == null || product.id == null) {
                                        barcodeInputError = "No se encontro un producto con ese codigo"
                                        return@Button
                                    }

                                    val quantity = quantityInput.toIntOrNull() ?: 1
                                    if (quantity <= 0) {
                                        quantityInputError = "Ingresa una cantidad valida"
                                        return@Button
                                    }

                                    selectedProductId = product.id
                                    orderItems = addOrUpdateItem(
                                        items = orderItems,
                                        product = product,
                                        quantity = quantity,
                                    )
                                    barcodeInput = ""
                                    quantityInput = ""
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp),
                            ) {
                                Text("Agregar por codigo")
                            }
                        }

                        FormField(
                            value = quantityInput,
                            onValueChange = {
                                quantityInput = it.trim()
                                quantityInputError = null
                            },
                            label = "Cantidad",
                            errorMessage = quantityInputError,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                        )

                        Button(
                            onClick = {
                                quantityInputError = null
                                successMessage = null

                                val product = products.firstOrNull { it.id == selectedProductId }
                                if (product == null || product.id == null) {
                                    quantityInputError = "Selecciona un producto"
                                    return@Button
                                }

                                val quantity = quantityInput.toIntOrNull()
                                if (quantity == null || quantity <= 0) {
                                    quantityInputError = "Ingresa una cantidad valida"
                                    return@Button
                                }

                                orderItems = addOrUpdateItem(
                                    items = orderItems,
                                    product = product,
                                    quantity = quantity,
                                )
                                quantityInput = ""
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                        ) {
                            Text("Agregar producto")
                        }

                        if (orderItems.isEmpty()) {
                            Text(
                                text = "No hay productos en el pedido.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 12.dp),
                            )
                        } else {
                            orderItems.forEach { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.productName,
                                            style = MaterialTheme.typography.bodyMedium,
                                        )
                                        Text(
                                            text = "${item.quantity} x $${"%.2f".format(item.unitPrice)} = $${"%.2f".format(item.quantity * item.unitPrice)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            orderItems = orderItems.filterNot { it.productId == item.productId }
                                        },
                                    ) {
                                        Text("Quitar")
                                    }
                                }
                            }
                        }

                        FormField(
                            value = counterpartyInput,
                            onValueChange = {
                                counterpartyInput = it
                                counterpartyInputError = null
                            },
                            label = if (orderMode == OrderMode.SALE) {
                                "Cliente"
                            } else {
                                "Vendedor"
                            },
                            errorMessage = counterpartyInputError,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                        )

                        Text(
                            text = "Total estimado: $${"%.2f".format(totalAmount)}",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(top = 12.dp),
                        )

                        Button(
                            onClick = {
                                counterpartyInputError = null
                                successMessage = null

                                if (counterpartyInput.isBlank()) {
                                    counterpartyInputError = if (orderMode == OrderMode.SALE) {
                                        "Ingresa el cliente"
                                    } else {
                                        "Ingresa el vendedor"
                                    }
                                    return@Button
                                }

                                if (orderItems.isEmpty()) {
                                    quantityInputError = "Agrega al menos un producto al pedido"
                                    return@Button
                                }

                                val requestItems = orderItems.map {
                                    MovementOrderItem(
                                        productId = it.productId,
                                        quantity = it.quantity,
                                    )
                                }

                                val result = when (orderMode) {
                                    OrderMode.PURCHASE -> viewModel.registerPurchaseOrder(requestItems, counterpartyInput)
                                    OrderMode.SALE -> viewModel.registerSaleOrder(requestItems, counterpartyInput)
                                }

                                if (result != null) {
                                    val action = if (orderMode == OrderMode.PURCHASE) "Compra" else "Venta"
                                    successMessage = "$action registrada: ${result.totalUnits} unidades, total $${"%.2f".format(result.totalAmount)}"
                                    selectedProductId = null
                                    quantityInput = ""
                                    barcodeInput = ""
                                    counterpartyInput = ""
                                    orderItems = emptyList()
                                }

                                if (viewModel.error.value != null) {
                                    counterpartyInputError = viewModel.error.value
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp),
                        ) {
                            Text(if (orderMode == OrderMode.PURCHASE) "Confirmar compra" else "Confirmar venta")
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Historial (${historyEntries.size})",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 16.dp),
                )
            }

            if (historyEntries.isEmpty()) {
                item {
                    Text(
                        text = "No hay movimientos registrados.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                items(historyEntries) { entry ->
                    when (entry) {
                        is HistoryEntry.GroupedSale -> {
                            val isEditingThisOrder = editingOrderReference == entry.orderReference
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                            ) {
                                Text(
                                    text = "Cliente: ${entry.customerName}",
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                Text(
                                    text = "Productos: ${entry.productsSummary}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = "Cantidad total: ${entry.totalQuantity}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = "Fecha: ${entry.date.format(historyDateFormatter)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )

                                if (isEditingThisOrder) {
                                    FormField(
                                        value = editOrderCustomerInput,
                                        onValueChange = {
                                            editOrderCustomerInput = it
                                            editOrderCustomerInputError = null
                                        },
                                        label = "Cliente",
                                        errorMessage = editOrderCustomerInputError,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 8.dp),
                                    )

                                    Text(
                                        text = "Tip: usa cantidad 0 para quitar un producto de la venta",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(top = 8.dp),
                                    )

                                    entry.lines.forEach { line ->
                                        FormField(
                                            value = editOrderQuantities[line.productId].orEmpty(),
                                            onValueChange = { value ->
                                                editOrderQuantities = editOrderQuantities.toMutableMap().apply {
                                                    this[line.productId] = value.trim()
                                                }
                                                editOrderQuantitiesError = null
                                            },
                                            label = "${line.productName} - Cantidad",
                                            errorMessage = editOrderQuantitiesError,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 8.dp),
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.padding(top = 8.dp),
                                    ) {
                                        Button(
                                            onClick = {
                                                editOrderCustomerInputError = null
                                                editOrderQuantitiesError = null
                                                successMessage = null

                                                if (editOrderCustomerInput.isBlank()) {
                                                    editOrderCustomerInputError = "Ingresa el cliente para editar la venta"
                                                    return@Button
                                                }

                                                val parsedQuantities = entry.lines.associate { line ->
                                                    val value = editOrderQuantities[line.productId].orEmpty().toIntOrNull()
                                                        ?: 0
                                                    line.productId to value
                                                }

                                                if (parsedQuantities.values.any { it < 0 }) {
                                                    editOrderQuantitiesError = "Las cantidades no pueden ser negativas"
                                                    return@Button
                                                }

                                                if (parsedQuantities.values.all { it == 0 }) {
                                                    editOrderQuantitiesError = "Debe quedar al menos un producto con cantidad mayor a cero"
                                                    return@Button
                                                }

                                                val updated = viewModel.updateSaleOrder(
                                                    orderReference = entry.orderReference,
                                                    customerName = editOrderCustomerInput,
                                                    quantitiesByProductId = parsedQuantities,
                                                )

                                                if (updated) {
                                                    successMessage = "Venta actualizada correctamente"
                                                    editingOrderReference = null
                                                    editOrderCustomerInput = ""
                                                    editOrderQuantities = emptyMap()
                                                }
                                            },
                                        ) {
                                            Text("Guardar venta")
                                        }

                                        Button(
                                            onClick = {
                                                editingOrderReference = null
                                                editOrderCustomerInput = ""
                                                editOrderQuantities = emptyMap()
                                                editOrderCustomerInputError = null
                                                editOrderQuantitiesError = null
                                            },
                                            modifier = Modifier.padding(start = 8.dp),
                                        ) {
                                            Text("Cancelar")
                                        }
                                    }
                                } else {
                                    if (deletingOrderReference == entry.orderReference) {
                                        Text(
                                            text = "¿Eliminar esta venta? El stock sera restaurado.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.padding(top = 8.dp),
                                        )
                                        Row(modifier = Modifier.padding(top = 8.dp)) {
                                            Button(
                                                onClick = {
                                                    val deleted = viewModel.deleteSaleOrder(entry.orderReference)
                                                    if (deleted) {
                                                        successMessage = "Venta eliminada correctamente"
                                                    }
                                                    deletingOrderReference = null
                                                },
                                            ) {
                                                Text("Sí, eliminar")
                                            }
                                            Button(
                                                onClick = { deletingOrderReference = null },
                                                modifier = Modifier.padding(start = 8.dp),
                                            ) {
                                                Text("Cancelar")
                                            }
                                        }
                                    } else {
                                        Row(modifier = Modifier.padding(top = 8.dp)) {
                                            Button(
                                                onClick = {
                                                    editingOrderReference = entry.orderReference
                                                    editOrderCustomerInput = entry.customerName
                                                    editOrderQuantities = entry.lines.associate { it.productId to it.quantity.toString() }
                                                },
                                            ) {
                                                Text("Editar venta")
                                            }
                                            OutlinedButton(
                                                onClick = { deletingOrderReference = entry.orderReference },
                                                modifier = Modifier.padding(start = 8.dp),
                                            ) {
                                                Text(
                                                    text = "Eliminar",
                                                    color = MaterialTheme.colorScheme.error,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        is HistoryEntry.SingleMovement -> {
                            val movement = entry.movement
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                            ) {
                                val movementLabel = when (movement.type) {
                                    StockMovementType.ENTRY -> "Compra / Entrada"
                                    StockMovementType.EXIT -> "Venta / Salida"
                                    StockMovementType.ADJUSTMENT -> "Ajuste"
                                }
                                val productLabel = productNameById[movement.productId].orEmpty()

                                Text(
                                    text = "$movementLabel - ${if (productLabel.isBlank()) "Producto #${movement.productId}" else productLabel}",
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                Text(
                                    text = "Cantidad: ${movement.quantity} | ${movement.reason}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = "Fecha: ${movement.date.format(historyDateFormatter)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )

                                if (movement.type == StockMovementType.EXIT && movement.id != null) {
                                    val isEditingThisMovement = editingMovementId == movement.id

                                    if (isEditingThisMovement) {
                                        FormField(
                                            value = editQuantityInput,
                                            onValueChange = {
                                                editQuantityInput = it.trim()
                                                editQuantityInputError = null
                                            },
                                            label = "Nueva cantidad",
                                            errorMessage = editQuantityInputError,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 8.dp),
                                        )

                                        FormField(
                                            value = editCustomerInput,
                                            onValueChange = {
                                                editCustomerInput = it
                                                editCustomerInputError = null
                                            },
                                            label = "Cliente",
                                            errorMessage = editCustomerInputError,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 8.dp),
                                        )

                                        Row(
                                            modifier = Modifier.padding(top = 8.dp),
                                        ) {
                                            Button(
                                                onClick = {
                                                    editQuantityInputError = null
                                                    editCustomerInputError = null
                                                    successMessage = null

                                                    val quantity = editQuantityInput.toIntOrNull()
                                                    if (quantity == null || quantity < 0) {
                                                        editQuantityInputError = "Ingresa una cantidad valida para editar la venta"
                                                        return@Button
                                                    }
                                                    if (editCustomerInput.isBlank()) {
                                                        editCustomerInputError = "Ingresa el cliente para editar la venta"
                                                        return@Button
                                                    }

                                                    val updated = viewModel.updateSaleMovement(
                                                        movementId = movement.id,
                                                        quantity = quantity,
                                                        customerName = editCustomerInput,
                                                    )
                                                    if (updated) {
                                                        successMessage = "Venta actualizada correctamente"
                                                        editingMovementId = null
                                                        editQuantityInput = ""
                                                        editCustomerInput = ""
                                                    }
                                                },
                                            ) {
                                                Text("Guardar cambio")
                                            }

                                            Button(
                                                onClick = {
                                                    editingMovementId = null
                                                    editQuantityInput = ""
                                                    editCustomerInput = ""
                                                    editQuantityInputError = null
                                                    editCustomerInputError = null
                                                },
                                                modifier = Modifier.padding(start = 8.dp),
                                            ) {
                                                Text("Cancelar")
                                            }
                                        }
                                    } else {
                                        if (deletingMovementId == movement.id) {
                                            Text(
                                                text = "¿Eliminar esta venta? El stock sera restaurado.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.padding(top = 8.dp),
                                            )
                                            Row(modifier = Modifier.padding(top = 8.dp)) {
                                                Button(
                                                    onClick = {
                                                        val deleted = viewModel.deleteSaleMovement(movement.id)
                                                        if (deleted) {
                                                            successMessage = "Venta eliminada correctamente"
                                                        }
                                                        deletingMovementId = null
                                                    },
                                                ) {
                                                    Text("Sí, eliminar")
                                                }
                                                Button(
                                                    onClick = { deletingMovementId = null },
                                                    modifier = Modifier.padding(start = 8.dp),
                                                ) {
                                                    Text("Cancelar")
                                                }
                                            }
                                        } else {
                                            Row(modifier = Modifier.padding(top = 8.dp)) {
                                                Button(
                                                    onClick = {
                                                        editingMovementId = movement.id
                                                        editQuantityInput = movement.quantity.toString()
                                                        editCustomerInput = extractCustomerName(movement.reason)
                                                    },
                                                ) {
                                                    Text("Editar venta")
                                                }
                                                OutlinedButton(
                                                    onClick = { deletingMovementId = movement.id },
                                                    modifier = Modifier.padding(start = 8.dp),
                                                ) {
                                                    Text(
                                                        text = "Eliminar",
                                                        color = MaterialTheme.colorScheme.error,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                if (isLoading) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
        }
    }
}

private sealed interface HistoryEntry {
    val date: LocalDateTime

    data class SingleMovement(
        val movement: StockMovement,
    ) : HistoryEntry {
        override val date: LocalDateTime = movement.date
    }

    data class GroupedSale(
        val orderReference: String,
        val customerName: String,
        val totalQuantity: Int,
        val productsSummary: String,
        val lines: List<GroupedSaleLine>,
        override val date: LocalDateTime,
    ) : HistoryEntry

    data class GroupedSaleLine(
        val productId: Long,
        val productName: String,
        val quantity: Int,
    )
}

private fun buildHistoryEntries(
    sortedMovements: List<StockMovement>,
    productNameById: Map<Long?, String>,
): List<HistoryEntry> {
    val groupedSales = sortedMovements
        .filter { it.type == StockMovementType.EXIT && !it.orderReference.isNullOrBlank() }
        .groupBy { it.orderReference!! }
        .map { (orderReference, movements) ->
            val customer = extractCustomerName(movements.first().reason)
            val lines = movements.map { movement ->
                val productName = productNameById[movement.productId].orEmpty()
                val label = if (productName.isBlank()) "Producto #${movement.productId}" else productName
                HistoryEntry.GroupedSaleLine(
                    productId = movement.productId,
                    productName = label,
                    quantity = movement.quantity,
                )
            }
            val productsSummary = lines.joinToString(", ") { "${it.productName} x${it.quantity}" }

            HistoryEntry.GroupedSale(
                orderReference = orderReference,
                customerName = customer,
                totalQuantity = movements.sumOf { it.quantity },
                productsSummary = productsSummary,
                lines = lines,
                date = movements.maxOf { it.date },
            )
        }

    val singleMovements = sortedMovements
        .filter { !(it.type == StockMovementType.EXIT && !it.orderReference.isNullOrBlank()) }
        .map { HistoryEntry.SingleMovement(it) }

    return (groupedSales + singleMovements)
        .sortedByDescending { it.date }
}

private fun extractCustomerName(reason: String): String {
    val prefix = "Cliente:"
    return if (reason.startsWith(prefix, ignoreCase = true)) {
        reason.substring(prefix.length).trim()
    } else {
        reason.trim()
    }
}

private fun addOrUpdateItem(
    items: List<DraftOrderItem>,
    product: Product,
    quantity: Int,
): List<DraftOrderItem> {
    val productId = product.id ?: return items
    val existing = items.firstOrNull { it.productId == productId }

    return if (existing == null) {
        items + DraftOrderItem(
            productId = productId,
            productName = product.name,
            unitPrice = product.price,
            quantity = quantity,
        )
    } else {
        items.map {
            if (it.productId == productId) {
                it.copy(quantity = it.quantity + quantity)
            } else {
                it
            }
        }
    }
}
