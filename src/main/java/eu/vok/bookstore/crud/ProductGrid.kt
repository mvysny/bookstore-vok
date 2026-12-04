package eu.vok.bookstore.crud

import com.github.mvysny.karibudsl.v10.VaadinDsl
import com.github.mvysny.karibudsl.v10.columnFor
import com.github.mvysny.karibudsl.v10.init
import com.github.mvysny.ktormvaadin.dataProvider
import com.github.mvysny.ktormvaadin.e
import com.vaadin.flow.component.HasComponents
import com.vaadin.flow.component.grid.ColumnTextAlign
import com.vaadin.flow.component.grid.Grid
import com.vaadin.flow.data.renderer.LitRenderer
import eu.vok.bookstore.backend.data.Availability
import eu.vok.bookstore.backend.data.Product
import eu.vok.bookstore.backend.data.Products
import org.ktorm.dsl.inList
import org.ktorm.dsl.or
import org.ktorm.schema.ColumnDeclaring
import org.ktorm.support.postgresql.ilike
import java.math.BigDecimal
import java.text.DecimalFormat

/**
 * Grid of products, handling the visual presentation and filtering of a set of
 * items. Fetches them from the database page by page, sorted and filtered in SQL.
 */
class ProductGrid : Grid<Product>() {

    val selectedRow: Product
        get() = asSingleSelect().value

    init {
        setSizeFull()

        // Each sortable column's key is its ktorm column name: EntityDataProvider sorts by it.
        columnFor(Product::productName, key = Products.productName.e.key) {
            setHeader("Product name")
            flexGrow = 20
        }

        // To change the text alignment of the column, a template is used.
        columnFor(Product::price, key = Products.price.e.key, converter = { formatCurrency(it) }) {
            setHeader("Price")
            textAlign = ColumnTextAlign.END
            flexGrow = 3
        }

        // Add an traffic light icon in front of availability
        // Three css classes with the same names of three availability values,
        // Available, Coming and Discontinued, are defined in shared-styles.css and are
        // used here in availabilityTemplate.
        val availabilityTemplate = """<vaadin-icon icon="vaadin:circle" class="${"$"}{item.availability}"></vaadin-icon> ${"$"}{item.availability}"""
        addColumn(LitRenderer.of<Product>(availabilityTemplate)
                .withProperty("availability") { it.availability.displayableName }).apply {
            setHeader("Availability")
            isSortable = true
            flexGrow = 5
            key = Products.availability.e.key
        }

        columnFor(Product::stockCount, key = Products.stockCount.e.key, converter = { it ?: "-" }) {
            setHeader("Stock count")
            textAlign = ColumnTextAlign.END
            flexGrow = 3
        }

        // Show all categories the product is in, separated by commas
        addColumn { formatCategories(it) }.apply {
            setHeader("Category")
            flexGrow = 12
        }

        setFilter("")
    }

    private fun formatCategories(product: Product): String = product.category.map { it.name!! }.sorted().joinToString()

    /**
     * Shows the products whose name, or whose availability, starts with [filter], ignoring case;
     * all products when it's blank.
     */
    fun setFilter(filter: String) {
        val dp = Products.dataProvider
        val prefix = filter.trim()
        if (prefix.isNotEmpty()) {
            var condition: ColumnDeclaring<Boolean> = Products.productName.ilike("$prefix%")
            val availabilities = Availability.entries.filter { it.name.startsWith(prefix, ignoreCase = true) }
            if (availabilities.isNotEmpty()) {
                condition = condition or Products.availability.inList(availabilities)
            }
            dp.setFilter(condition)
        }
        dataProvider = dp
    }

    private val decimalFormat = DecimalFormat().apply {
        maximumFractionDigits = 2
        minimumFractionDigits = 2
    }

    /**
     * Formats and add " €" to [amount]
     */
    private fun formatCurrency(amount: BigDecimal?): String = if (amount == null) "" else decimalFormat.format(amount) + " €"
}

fun (@VaadinDsl HasComponents).productGrid(block: (@VaadinDsl ProductGrid).() -> Unit = {}) = init(ProductGrid(), block)
