package infrastructure.database

import domain.model.Category
import domain.repository.CategoryRepository
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction

class ExposedCategoryRepository : CategoryRepository {
    override fun getAll(): List<Category> = transaction {
        CategoriesTable.selectAll().map { it.toCategory() }
    }

    override fun save(category: Category): Category = transaction {
        val id = CategoriesTable.insert {
            it[name] = category.name
        } get CategoriesTable.id

        category.copy(id = id.value)
    }

    override fun delete(id: Long): Boolean = transaction {
        val deleted = CategoriesTable.deleteWhere { CategoriesTable.id eq id }
        deleted > 0
    }

    private fun ResultRow.toCategory() = Category(
        id = this[CategoriesTable.id].value,
        name = this[CategoriesTable.name],
    )
}
