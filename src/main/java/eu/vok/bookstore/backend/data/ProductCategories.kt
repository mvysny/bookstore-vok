package eu.vok.bookstore.backend.data

import com.github.mvysny.ktormvaadin.db
import org.ktorm.dsl.delete
import org.ktorm.dsl.eq
import org.ktorm.schema.Table
import org.ktorm.schema.int

/**
 * The join table of the many-to-many between [Product] and [Category]; [Product.category]
 * reads and writes it. Its foreign keys don't cascade, so [Product.delete] and
 * [Category.delete] clear their rows here first.
 */
object ProductCategories : Table<Nothing>("PRODUCT_CATEGORY") {
    val productId = int("PRODUCT_ID")
    val categoryId = int("CATEGORY_ID")

    fun deleteForCategory(catId: Int) {
        db { database.delete(ProductCategories) { it.categoryId eq catId } }
    }

    fun deleteForProduct(id: Int) {
        db { database.delete(ProductCategories) { it.productId eq id } }
    }
}
