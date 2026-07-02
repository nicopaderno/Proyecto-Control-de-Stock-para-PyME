package domain.service

import domain.model.Product

interface NotificationService {
    fun sendLowStockAlert(products: List<Product>)
}

