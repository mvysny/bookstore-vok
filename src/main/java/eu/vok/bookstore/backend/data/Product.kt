package eu.vok.bookstore.backend.data

import com.github.mvysny.ktormvaadin.ActiveEntity
import com.github.mvysny.ktormvaadin.db
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import org.ktorm.database.Database
import org.ktorm.dsl.delete
import org.ktorm.dsl.eq
import org.ktorm.dsl.insert
import org.ktorm.entity.Entity
import org.ktorm.entity.find
import org.ktorm.entity.sequenceOf
import org.ktorm.schema.Table
import org.ktorm.schema.decimal
import org.ktorm.schema.enum
import org.ktorm.schema.int
import org.ktorm.schema.varchar
import java.math.BigDecimal

/**
 * A book in the inventory. Start a new one from [blank]: ktorm reads an unset non-null
 * property as a default value but never inserts it, so `Product()` fails on save.
 *
 * ```
 * val p = Product.blank().apply { productName = "Mastering meditation" }.save()
 * p.category = setOf(cookbooks)   // written to Product_Category right away
 * ```
 */
interface Product : ActiveEntity<Product> {
    var id: Int?

    @get:NotNull
    @get:Size(min = 2, message = "Product name must have at least two characters")
    var productName: String

    @get:Min(0)
    var price: BigDecimal?

    @get:Min(value = 0, message = "Can't have negative amount in stock")
    var stockCount: Int?

    @get:NotNull
    var availability: Availability

    override val table: Table<Product> get() = Products

    val isNewProduct: Boolean get() = id == null

    /**
     * The categories this product is in. Assigning one replaces the product's rows in
     * [ProductCategories] at once; an unsaved product ignores the assignment.
     */
    var category: Set<Category>
        get() = id?.let { Category.getAllForProduct(it).toSet() } ?: emptySet()
        set(value) {
            val productId = id ?: return
            db {
                ProductCategories.deleteForProduct(productId)
                for (category in value) {
                    database.insert(ProductCategories) {
                        set(it.productId, productId)
                        set(it.categoryId, category.id!!)
                    }
                }
            }
        }

    override fun delete(): Int = db {
        ProductCategories.deleteForProduct(id!!)
        database.delete(Products) { it.id eq id!! }
    }

    companion object : Entity.Factory<Product>() {
        /** A new, unsaved product, with the values the edit form starts from. */
        fun blank(): Product = Product {
            productName = ""
            price = BigDecimal.ZERO
            stockCount = 0
            availability = Availability.COMING
        }

        fun findById(id: Int): Product? = db { database.products.find { it.id eq id } }
    }
}

/**
 * The `Product` table. Column names are upper case to match H2, which stores the unquoted
 * names of the Flyway DDL upper-cased: ktorm quotes a mixed-case name verbatim, so it
 * would miss them.
 */
object Products : Table<Product>("PRODUCT") {
    val id = int("ID").primaryKey().bindTo { it.id }
    val productName = varchar("PRODUCT_NAME").bindTo { it.productName }
    val price = decimal("PRICE").bindTo { it.price }
    val stockCount = int("STOCK_COUNT").bindTo { it.stockCount }
    val availability = enum<Availability>("AVAILABILITY").bindTo { it.availability }
}

val Database.products get() = sequenceOf(Products)
