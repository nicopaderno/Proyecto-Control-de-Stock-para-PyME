package domain.repository

import domain.model.Category

interface CategoryRepository {
    fun getAll(): List<Category>

    fun save(category: Category): Category

    fun delete(id: Long): Boolean
}

