package application.usecase.category

import domain.model.Category
import domain.repository.CategoryRepository

class CreateCategoryUseCase(
    private val categoryRepository: CategoryRepository,
) {
    fun execute(category: Category): Category = categoryRepository.save(category)
}

