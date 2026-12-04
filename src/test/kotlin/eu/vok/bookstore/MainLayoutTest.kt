package eu.vok.bookstore

import com.github.mvysny.kaributesting.v10.*
import com.vaadin.flow.component.UI
import com.vaadin.flow.component.button.Button
import com.vaadin.flow.component.html.Span
import com.vaadin.flow.router.Location
import com.vaadin.flow.router.NavigationTrigger
import eu.vok.bookstore.authentication.LoginView
import org.junit.jupiter.api.Test

class MainLayoutTest : AbstractAppTests() {
    @Test fun `logout shows the login screen`() {
        _get<Button> { text = "Logout" }._click()
        _get<LoginView>()
    }

    @Test fun `an unknown route shows the not-found view to a logged-in user`() {
        // Opened as a page load: UI.navigate() hands an unknown route to the browser, which Karibu lacks.
        // One segment isn't unknown: SampleCrudView's "" alias takes it as its URL parameter.
        val ui = UI.getCurrent()
        ui.internals.router.navigate(ui, Location("no-such/view"), NavigationTrigger.PAGE_LOAD)
        _get<NotFoundView>()
        _get<Span> { text = "Could not navigate to 'no-such/view'." }
    }
}
