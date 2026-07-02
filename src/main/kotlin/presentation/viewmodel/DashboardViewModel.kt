package presentation.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import application.usecase.product.GetAllProductsUseCase
import application.usecase.product.GetLowStockProductsUseCase
import domain.model.Product
import org.koin.java.KoinJavaComponent.inject

class DashboardViewModel {
    private val getAllProductsUseCase: GetAllProductsUseCase by inject(GetAllProductsUseCase::class.java)
    private val getLowStockProductsUseCase: GetLowStockProductsUseCase by inject(GetLowStockProductsUseCase::class.java)

    private val _allProducts = mutableStateOf<List<Product>>(emptyList())
    val allProducts: State<List<Product>> = _allProducts

    private val _lowStockProducts = mutableStateOf<List<Product>>(emptyList())
    val lowStockProducts: State<List<Product>> = _lowStockProducts

    private val _totalInventoryValue = mutableStateOf(0.0)
    val totalInventoryValue: State<Double> = _totalInventoryValue

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    fun loadData() {
        _isLoading.value = true
        try {
            _allProducts.value = getAllProductsUseCase.execute()
            _lowStockProducts.value = getLowStockProductsUseCase.execute()
            _totalInventoryValue.value = _allProducts.value.sumOf { it.price * it.currentStock }
        } finally {
            _isLoading.value = false
        }
    }
}

