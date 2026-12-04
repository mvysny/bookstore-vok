package eu.vok.bookstore.crud

import com.github.mvysny.kaributesting.v10.*
import com.vaadin.flow.component.button.Button
import com.vaadin.flow.component.textfield.TextField
import com.vaadin.flow.data.provider.QuerySortOrder
import com.vaadin.flow.data.provider.SortDirection
import eu.vok.bookstore.AbstractAppTests
import eu.vok.bookstore.backend.data.Availability
import eu.vok.bookstore.backend.data.Product
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import kotlin.test.expect

class SampleCrudViewTest : AbstractAppTests() {
    @BeforeEach fun createProducts() {
        product("Alpha", Availability.COMING)
        product("Beta", Availability.AVAILABLE)
        product("Gamma", Availability.DISCONTINUED)
    }

    private fun product(name: String, availability: Availability) {
        Product.blank().apply { productName = name; this.availability = availability }.save()
    }

    private val shownNames: List<String> get() = _get<ProductGrid>()._fetch(0, 100).map { it.productName }

    @Test fun `the grid lists all products`() {
        _get<ProductGrid>().expectRows(3)
    }

    @Test fun `a user other than admin can't edit`() {
        _get<Button> { text = "New product" }._expectDisabled()
        val grid = _get<ProductGrid>()
        grid.select(grid._get(0))
        _get<TextField> { label = "Product name" }._expectDisabled()
    }

    @Test fun `the filter matches the start of the name or of the availability`() {
        val filter = _get<TextField> { placeholder = "Filter name, availability or category" }
        filter._setValue("al")
        expect(listOf("Alpha")) { shownNames }
        filter._setValue("AV")
        expect(listOf("Beta")) { shownNames }
    }

    @Test fun `every sortable column sorts`() {
        val grid = _get<ProductGrid>()
        val sortable = grid.columns.filter { it.isSortable }
        expect(4) { sortable.size }
        for (column in sortable) {
            grid._sort(QuerySortOrder(column.key, SortDirection.DESCENDING))
            expect(3, column.key) { grid._fetch(0, 100).size }
        }
        grid._sort(QuerySortOrder(sortable.first().key, SortDirection.DESCENDING))
        expect(listOf("Gamma", "Beta", "Alpha")) { shownNames }
    }
}
