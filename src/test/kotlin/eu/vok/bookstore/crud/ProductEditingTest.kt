package eu.vok.bookstore.crud

import com.github.mvysny.kaributesting.v10.*
import com.github.mvysny.ktormvaadin.count
import com.vaadin.flow.component.Key
import com.vaadin.flow.component.UI
import com.vaadin.flow.component.button.Button
import com.vaadin.flow.component.combobox.ComboBox
import com.vaadin.flow.component.textfield.TextField
import eu.vok.bookstore.AbstractAppTests
import eu.vok.bookstore.backend.data.Availability
import eu.vok.bookstore.backend.data.Product
import eu.vok.bookstore.backend.data.Products
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import kotlin.test.expect

/**
 * The inventory as the `admin`, the one role allowed to edit.
 */
class ProductEditingTest : AbstractAppTests("admin") {
    private lateinit var product: Product

    @BeforeEach fun createProduct() {
        product = Product.blank().apply { productName = "Alpha" }.save()
    }

    private fun click(caption: String) = _get<Button> { text = caption }._click()
    private val nameField: TextField get() = _get<TextField> { label = "Product name" }

    private fun editProduct() {
        _get<ProductGrid>().select(product)
        _expectOne<ProductForm>()
    }

    @Test fun `the form is hidden until a product is chosen`() {
        _expectNone<ProductForm>()
    }

    @Test fun `creating a product`() {
        click("New product")
        nameField._setValue("Beta")
        _get<TextField> { label = "Price" }._setValue("12.50")
        _get<TextField> { label = "In stock" }._setValue("5")
        _get<ComboBox<Availability>> { label = "Availability" }._setValue(Availability.AVAILABLE)
        click("Save")

        expectNotifications("Beta created")
        _get<ProductGrid>().expectRows(2)
        val saved = Product.findById(product.id!! + 1)!!
        expect(0) { BigDecimal("12.50").compareTo(saved.price) }
        expect(5) { saved.stockCount }
        expect(Availability.AVAILABLE) { saved.availability }
    }

    @Test fun `a new product can't be deleted`() {
        click("New product")
        _expectNone<Button> { text = "Delete" }
    }

    @Test fun `editing a product`() {
        editProduct()
        expect("Alpha") { nameField.value }
        nameField._setValue("Alpha 2")
        click("Save")

        expectNotifications("Alpha 2 updated")
        expect("Alpha 2") { Product.findById(product.id!!)!!.productName }
    }

    @Test fun `an invalid name can't be saved`() {
        editProduct()
        nameField._setValue("A")
        _get<Button> { text = "Save" }._expectDisabled()
    }

    @Test fun `discarding changes restores the form`() {
        editProduct()
        nameField._setValue("Changed")
        click("Discard changes")
        expect("Alpha") { nameField.value }
    }

    @Test fun `cancel hides the form`() {
        editProduct()
        click("Cancel")
        _expectNone<ProductForm>()
    }

    @Test fun `escape hides the form`() {
        editProduct()
        _get<ProductForm>()._fireShortcut(Key.ESCAPE)
        _expectNone<ProductForm>()
    }

    @Test fun `deleting a product`() {
        editProduct()
        click("Delete")

        expectNotifications("Alpha removed")
        expect(0) { Products.count() }
        _get<ProductGrid>().expectRows(0)
    }

    @Test fun `the URL opens a product in the form`() {
        UI.getCurrent().navigate("inventory/${product.id}")
        expect("Alpha") { nameField.value }
    }

    @Test fun `the URL opens an empty form for a new product`() {
        UI.getCurrent().navigate("inventory/new")
        expect("") { nameField.value }
    }

    @Test fun `a malformed or unknown id in the URL opens nothing`() {
        UI.getCurrent().navigate("inventory/abc")
        _expectNone<ProductForm>()
        UI.getCurrent().navigate("inventory/${product.id!! + 1}")
        _expectNone<ProductForm>()
    }
}
