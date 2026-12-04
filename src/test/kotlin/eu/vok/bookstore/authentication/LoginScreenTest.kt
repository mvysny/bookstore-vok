package eu.vok.bookstore.authentication

import com.github.mvysny.kaributesting.v10.*
import com.vaadin.flow.component.UI
import com.vaadin.flow.component.login.LoginForm
import eu.vaadinonkotlin.vaadin.Session
import eu.vok.bookstore.AbstractAppTests
import eu.vok.bookstore.crud.SampleCrudView
import org.junit.jupiter.api.Test
import kotlin.test.expect

class LoginScreenTest : AbstractAppTests(null) {
    @Test fun `the app is protected by the login screen`() {
        UI.getCurrent().navigate(SampleCrudView::class.java)
        _get<LoginView>()
    }

    @Test fun `a wrong password is refused`() {
        _get<LoginForm>()._login("user", "admin")
        expect(true) { _get<LoginForm>().isError }
        expect(null) { Session.loginManager.user }
    }

    @Test fun `an unknown user is refused`() {
        _get<LoginForm>()._login("nobody", "nobody")
        expect(true) { _get<LoginForm>().isError }
    }

    @Test fun `admin logs in as an admin`() {
        _get<LoginForm>()._login("admin", "admin")
        _get<SampleCrudView>()
        expect(true) { Session.loginManager.isAdmin() }
    }
}
