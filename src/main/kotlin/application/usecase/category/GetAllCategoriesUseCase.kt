package application.usecase.category

import domain.model.Category
import domain.repository.CategoryRepository

class GetAllCategoriesUseCase(
    private val categoryRepository: CategoryRepository,
) {
    fun execute(): List<Category> = categoryRepository.getAll()
}

