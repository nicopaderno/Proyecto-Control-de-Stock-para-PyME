package presentation.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import application.usecase.product.CreateProductUseCase
import application.usecase.product.DeleteProductUseCase
import application.usecase.product.GetAllProductsUseCase
import application.usecase.product.UpdateProductUseCase
import domain.model.Product
import org.koin.java.KoinJavaComponent.inject

class ProductViewModel {
    private val getAllProductsUseCase: GetAllProductsUseCase by inject(GetAllProductsUseCase::class.java)
    private val createProductUseCase: CreateProductUseCase by inject(CreateProductUseCase::class.java)
    private val updateProductUseCase: UpdateProductUseCase by inject(UpdateProductUseCase::class.java)
    private val deleteProductUseCase: DeleteProductUseCase by inject(DeleteProductUseCase::class.java)

    private val _products = mutableStateOf<List<Product>>(emptyList())
    val products: State<List<Product>> = _products

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    private val _error = mutableStateOf<String?>(null)
    val error: State<String?> = _error

    fun loadProducts() {
        _isLoading.value = true
        try {
            _products.value = getAllProductsUseCase.execute()
            _error.value = null
        } catch (e: Exception) {
            _error.value = e.message ?: "Error al cargar los productos"
        } finally {
            _isLoading.value = false
        }
    }

    fun createProduct(
        name: String,
        barcode: String?,
        description: String,
        price: Double,
        currentStock: Int,
        minimumStock: Int,
        unit: String,
    ) {
        _isLoading.value = true
        try {
            val product = Product(
                name = name,
                barcode = barcode?.trim()?.ifBlank { null },
                description = description,
                category = null,
                price = price,
                currentStock = currentStock,
                minimumStock = minimumStock,
                unit = unit,
            )
            createProductUseCase.execute(product)
            loadProducts()
            _error.value = null
        } catch (e: Exception) {
            _error.value = e.message ?: "Error al crear el producto"
        } finally {
            _isLoading.value = false
        }
    }

    fun updateProduct(
        id: Long,
        name: String,
        barcode: String?,
        description: String,
        price: Double,
        currentStock: Int,
        minimumStock: Int,
        unit: String,
    ) {
        _isLoading.value = true
        try {
            val product = Product(
                id = id,
                name = name,
                barcode = barcode?.trim()?.ifBlank { null },
                description = description,
                category = null,
                price = price,
                currentStock = currentStock,
                minimumStock = minimumStock,
                unit = unit,
            )
            updateProductUseCase.execute(product)
            loadProducts()
            _error.value = null
        } catch (e: Exception) {
            _error.value = e.message ?: "Error al actualizar el producto"
        } finally {
            _isLoading.value = false
        }
    }

    fun deleteProduct(id: Long) {
        _isLoading.value = true
        try {
            deleteProductUseCase.execute(id)
            loadProducts()
            _error.value = null
        } catch (e: Exception) {
            _error.value = e.message ?: "Error al eliminar el producto"
        } finally {
            _isLoading.value = false
        }
    }
}
