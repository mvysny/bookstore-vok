package eu.vok.bookstore.backend.data

import com.github.mvysny.kaributesting.v10.expectList
import eu.vok.bookstore.AbstractDBTests
import org.junit.jupiter.api.Test

class CategoryTest : AbstractDBTests() {
    @Test fun `a product without categories has none`() {
        expectList() { Category.getAllForProduct(2) }
    }
}
