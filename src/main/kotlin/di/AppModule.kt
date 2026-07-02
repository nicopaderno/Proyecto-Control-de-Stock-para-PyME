package di

import org.koin.dsl.module
import domain.repository.CategoryRepository
import domain.repository.ProductRepository
import domain.repository.MovementRepository
import infrastructure.database.ExposedCategoryRepository
import infrastructure.database.ExposedProductRepository
import infrastructure.database.ExposedMovementRepository
import application.usecase.product.*
import application.usecase.movement.*
import application.usecase.category.*
import application.usecase.report.GenerateWeeklyReportUseCase
import application.usecase.report.SendWeeklyReportUseCase
import application.usecase.report.WeeklyReportNotificationService
import infrastructure.notification.SendGridNotificationService
import presentation.viewmodel.ProductViewModel
import presentation.viewmodel.DashboardViewModel
import presentation.viewmodel.MovementViewModel
import presentation.viewmodel.SettingsViewModel

val appModule = module {
    single<ProductRepository> { ExposedProductRepository() }
    single<MovementRepository> { ExposedMovementRepository() }
    single<CategoryRepository> { ExposedCategoryRepository() }

    single<WeeklyReportNotificationService> { SendGridNotificationService() }

    single { GetAllProductsUseCase(get()) }
    single { GetProductByIdUseCase(get()) }
    single { CreateProductUseCase(get()) }
    single { UpdateProductUseCase(get()) }
    single { DeleteProductUseCase(get(), get()) }
    single { GetLowStockProductsUseCase(get()) }

    single { RegisterEntryUseCase(get(), get()) }
    single { RegisterExitUseCase(get(), get()) }
    single { RegisterAdjustmentUseCase(get(), get()) }
    single { RegisterPurchaseOrderUseCase(get(), get()) }
    single { RegisterSaleOrderUseCase(get(), get()) }
    single { UpdateSaleMovementUseCase(get(), get()) }
    single { UpdateSaleOrderUseCase(get(), get()) }
    single { DeleteSaleMovementUseCase(get(), get()) }
    single { DeleteSaleOrderUseCase(get(), get()) }
    single { GetMovementHistoryUseCase(get()) }

    single { GetAllCategoriesUseCase(get()) }
    single { CreateCategoryUseCase(get()) }
    single { DeleteCategoryUseCase(get()) }

    single { GenerateWeeklyReportUseCase(get(), get()) }
    single { SendWeeklyReportUseCase(get(), get()) }

    single { DashboardViewModel() }
    single { ProductViewModel() }
    single { MovementViewModel() }
    single { SettingsViewModel() }
}
