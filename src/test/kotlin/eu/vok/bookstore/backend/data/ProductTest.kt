package eu.vok.bookstore.backend.data

import com.github.mvysny.kaributesting.v10.expectList
import com.github.mvysny.ktormvaadin.count
import eu.vok.bookstore.AbstractDBTests
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import kotlin.test.expect

class ProductTest : AbstractDBTests() {
    lateinit var cat1: Category
    lateinit var cat2: Category
    @BeforeEach fun createTestCategories() {
        cat1 = Category { name = "cat1" }.save()
        cat2 = Category { name = "cat2" }.save()
    }

    private fun newProduct(): Product = Product.blank().apply { productName = "foo" }.save()

    @Test fun `findById finds the saved product`() {
        val p = newProduct()
        expect("foo") { Product.findById(p.id!!)?.productName }
        expect(null) { Product.findById(p.id!! + 1) }
    }

    @Nested inner class `product-category binding` {
        @Test fun `an unsaved Product ignores categories`() {
            val p = Product.blank()
            p.category = setOf(cat1)
            expectList() { p.category.toList() }
            expect(0) { ProductCategories.count() }
        }

        @Test fun `by default Product has no categories`() {
            val p = newProduct()
            expectList() { p.category.toList() }
        }

        @Test fun `Product retains its category`() {
            val p = newProduct()
            p.category = setOf(cat1)
            expectList(cat1) { p.category.toList() }
        }


        @Test fun `Product retains all of its categories`() {
            val p = newProduct()
            p.category = setOf(cat1, cat2)
            expect(setOf(cat1, cat2)) { p.category }
        }

        @Test fun `Deleting a product detaches the categories`() {
            val p = newProduct()
            p.category = setOf(cat1, cat2)
            p.delete()
            expect(0) { ProductCategories.count() }
            expect(0) { Products.count() }
        }

        @Test fun `Deleting a category detaches the products`() {
            val p = newProduct()
            p.category = setOf(cat1, cat2)
            cat1.delete()
            expectList(cat2) { p.category.toList() }
            expect(1) { Categories.count() }
        }
    }
}
