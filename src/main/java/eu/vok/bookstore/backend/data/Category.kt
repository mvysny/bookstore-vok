package eu.vok.bookstore.backend.data

import com.github.mvysny.ktormvaadin.ActiveEntity
import com.github.mvysny.ktormvaadin.db
import jakarta.validation.constraints.NotNull
import org.ktorm.dsl.delete
import org.ktorm.dsl.eq
import org.ktorm.dsl.from
import org.ktorm.dsl.innerJoin
import org.ktorm.dsl.map
import org.ktorm.dsl.select
import org.ktorm.dsl.where
import org.ktorm.entity.Entity
import org.ktorm.schema.Table
import org.ktorm.schema.int
import org.ktorm.schema.varchar

interface Category : ActiveEntity<Category> {
    var id: Int?

    @get:NotNull
    var name: String?

    override val table: Table<Category> get() = Categories

    override fun delete(): Int = db {
        ProductCategories.deleteForCategory(id!!)
        database.delete(Categories) { it.id eq id!! }
    }

    companion object : Entity.Factory<Category>() {
        fun getAllForProduct(id: Int): List<Category> = db {
            database.from(Categories)
                .innerJoin(ProductCategories, on = Categories.id eq ProductCategories.categoryId)
                .select(Categories.columns)
                .where { ProductCategories.productId eq id }
                .map { Categories.createEntity(it) }
        }
    }
}

/** The `Category` table; upper-case names for the reason on [Products]. */
object Categories : Table<Category>("CATEGORY") {
    val id = int("ID").primaryKey().bindTo { it.id }
    val name = varchar("NAME").bindTo { it.name }
}
