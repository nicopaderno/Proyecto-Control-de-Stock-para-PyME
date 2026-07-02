package application.usecase.category

import domain.repository.CategoryRepository

class DeleteCategoryUseCase(
    private val categoryRepository: CategoryRepository,
) {
    fun execute(id: Long): Boolean = categoryRepository.delete(id)
}

