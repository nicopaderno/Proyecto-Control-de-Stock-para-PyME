package presentation.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import application.usecase.movement.GetMovementHistoryUseCase
import application.usecase.movement.MovementOrderItem
import application.usecase.movement.MovementOrderResult
import application.usecase.movement.RegisterPurchaseOrderUseCase
import application.usecase.movement.RegisterAdjustmentUseCase
import application.usecase.movement.RegisterSaleOrderUseCase
import application.usecase.movement.RegisterEntryUseCase
import application.usecase.movement.RegisterExitUseCase
import application.usecase.movement.UpdateSaleOrderUseCase
import application.usecase.movement.UpdateSaleMovementUseCase
import application.usecase.movement.DeleteSaleMovementUseCase
import application.usecase.movement.DeleteSaleOrderUseCase
import application.usecase.product.GetAllProductsUseCase
import domain.model.Product
import domain.model.StockMovement
import org.koin.java.KoinJavaComponent.inject

class MovementViewModel {
    private val getAllProductsUseCase: GetAllProductsUseCase by inject(GetAllProductsUseCase::class.java)
    private val getMovementHistoryUseCase: GetMovementHistoryUseCase by inject(GetMovementHistoryUseCase::class.java)
    private val registerEntryUseCase: RegisterEntryUseCase by inject(RegisterEntryUseCase::class.java)
    private val registerExitUseCase: RegisterExitUseCase by inject(RegisterExitUseCase::class.java)
    private val registerAdjustmentUseCase: RegisterAdjustmentUseCase by inject(RegisterAdjustmentUseCase::class.java)
    private val registerPurchaseOrderUseCase: RegisterPurchaseOrderUseCase by inject(RegisterPurchaseOrderUseCase::class.java)
    private val registerSaleOrderUseCase: RegisterSaleOrderUseCase by inject(RegisterSaleOrderUseCase::class.java)
    private val updateSaleMovementUseCase: UpdateSaleMovementUseCase by inject(UpdateSaleMovementUseCase::class.java)
    private val updateSaleOrderUseCase: UpdateSaleOrderUseCase by inject(UpdateSaleOrderUseCase::class.java)
    private val deleteSaleMovementUseCase: DeleteSaleMovementUseCase by inject(DeleteSaleMovementUseCase::class.java)
    private val deleteSaleOrderUseCase: DeleteSaleOrderUseCase by inject(DeleteSaleOrderUseCase::class.java)

    private val _products = mutableStateOf<List<Product>>(emptyList())
    val products: State<List<Product>> = _products

    private val _movements = mutableStateOf<List<StockMovement>>(emptyList())
    val movements: State<List<StockMovement>> = _movements

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    private val _error = mutableStateOf<String?>(null)
    val error: State<String?> = _error

    fun loadData() {
        _isLoading.value = true
        try {
            _products.value = getAllProductsUseCase.execute()
            _movements.value = getMovementHistoryUseCase.executeAll()
            _error.value = null
        } catch (e: Exception) {
            _error.value = e.message ?: "Error al cargar los datos"
        } finally {
            _isLoading.value = false
        }
    }

    fun registerEntry(productId: Long, quantity: Int, reason: String) {
        _isLoading.value = true
        try {
            registerEntryUseCase.execute(productId, quantity, reason)
            _products.value = getAllProductsUseCase.execute()
            _movements.value = getMovementHistoryUseCase.executeAll()
            _error.value = null
        } catch (e: Exception) {
            _error.value = e.message ?: "Error al registrar la entrada"
        } finally {
            _isLoading.value = false
        }
    }

    fun registerExit(productId: Long, quantity: Int, reason: String) {
        _isLoading.value = true
        try {
            registerExitUseCase.execute(productId, quantity, reason)
            _products.value = getAllProductsUseCase.execute()
            _movements.value = getMovementHistoryUseCase.executeAll()
            _error.value = null
        } catch (e: Exception) {
            _error.value = e.message ?: "Error al registrar la salida"
        } finally {
            _isLoading.value = false
        }
    }

    fun registerAdjustment(productId: Long, newStock: Int, reason: String) {
        _isLoading.value = true
        try {
            registerAdjustmentUseCase.execute(productId, newStock, reason)
            _products.value = getAllProductsUseCase.execute()
            _movements.value = getMovementHistoryUseCase.executeAll()
            _error.value = null
        } catch (e: Exception) {
            _error.value = e.message ?: "Error al registrar el ajuste"
        } finally {
            _isLoading.value = false
        }
    }

    fun registerPurchaseOrder(items: List<MovementOrderItem>, vendorName: String): MovementOrderResult? {
        _isLoading.value = true
        return try {
            val result = registerPurchaseOrderUseCase.execute(items, vendorName)
            _products.value = getAllProductsUseCase.execute()
            _movements.value = getMovementHistoryUseCase.executeAll()
            _error.value = null
            result
        } catch (e: Exception) {
            _error.value = e.message ?: "Error al registrar la orden de compra"
            null
        } finally {
            _isLoading.value = false
        }
    }

    fun registerSaleOrder(items: List<MovementOrderItem>, customerName: String): MovementOrderResult? {
        _isLoading.value = true
        return try {
            val result = registerSaleOrderUseCase.execute(items, customerName)
            _products.value = getAllProductsUseCase.execute()
            _movements.value = getMovementHistoryUseCase.executeAll()
            _error.value = null
            result
        } catch (e: Exception) {
            _error.value = e.message ?: "Error al registrar la orden de venta"
            null
        } finally {
            _isLoading.value = false
        }
    }

    fun updateSaleMovement(movementId: Long, quantity: Int, customerName: String): Boolean {
        _isLoading.value = true
        return try {
            updateSaleMovementUseCase.execute(movementId, quantity, customerName)
            _products.value = getAllProductsUseCase.execute()
            _movements.value = getMovementHistoryUseCase.executeAll()
            _error.value = null
            true
        } catch (e: Exception) {
            _error.value = e.message ?: "Error al actualizar la venta"
            false
        } finally {
            _isLoading.value = false
        }
    }

    fun updateSaleOrder(
        orderReference: String,
        customerName: String,
        quantitiesByProductId: Map<Long, Int>,
    ): Boolean {
        _isLoading.value = true
        return try {
            updateSaleOrderUseCase.execute(orderReference, customerName, quantitiesByProductId)
            _products.value = getAllProductsUseCase.execute()
            _movements.value = getMovementHistoryUseCase.executeAll()
            _error.value = null
            true
        } catch (e: Exception) {
            _error.value = e.message ?: "Error al actualizar la orden de venta"
            false
        } finally {
            _isLoading.value = false
        }
    }

    fun deleteSaleMovement(movementId: Long): Boolean {
        _isLoading.value = true
        return try {
            deleteSaleMovementUseCase.execute(movementId)
            _products.value = getAllProductsUseCase.execute()
            _movements.value = getMovementHistoryUseCase.executeAll()
            _error.value = null
            true
        } catch (e: Exception) {
            _error.value = e.message ?: "Error al eliminar la venta"
            false
        } finally {
            _isLoading.value = false
        }
    }

    fun deleteSaleOrder(orderReference: String): Boolean {
        _isLoading.value = true
        return try {
            deleteSaleOrderUseCase.execute(orderReference)
            _products.value = getAllProductsUseCase.execute()
            _movements.value = getMovementHistoryUseCase.executeAll()
            _error.value = null
            true
        } catch (e: Exception) {
            _error.value = e.message ?: "Error al eliminar la orden de venta"
            false
        } finally {
            _isLoading.value = false
        }
    }
}
