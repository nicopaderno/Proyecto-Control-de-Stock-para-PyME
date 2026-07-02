package infrastructure.database

import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction

object DatabaseFactory {
    fun init(url: String = "jdbc:sqlite:stock.db") {
        Database.connect(
            url = url,
            driver = "org.sqlite.JDBC",
        )

        transaction {
            SchemaUtils.createMissingTablesAndColumns(
                CategoriesTable,
                ProductsTable,
                StockMovementsTable,
            )
        }
    }
}

