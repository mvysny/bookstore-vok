package eu.vok.bookstore.authentication

import com.github.mvysny.ktormvaadin.ActiveEntity
import com.github.mvysny.ktormvaadin.db
import com.github.mvysny.vaadinsimplesecurity.AbstractLoginService
import com.github.mvysny.vaadinsimplesecurity.HasPassword
import com.github.mvysny.vaadinsimplesecurity.SimpleUserWithRoles
import eu.vaadinonkotlin.vaadin.Session
import org.ktorm.dsl.eq
import org.ktorm.entity.Entity
import org.ktorm.entity.find
import org.ktorm.entity.sequenceOf
import org.ktorm.schema.Table
import org.ktorm.schema.long
import org.ktorm.schema.varchar
import java.io.Serializable

/**
 * A user who can log in. Set the password via [HasPassword.setPassword], check it via
 * [HasPassword.passwordMatches].
 *
 * @property username unique.
 * @property roles comma-separated, e.g. `admin,user`.
 * @property passwordHash the `hashedPassword` column, named apart from it because a Kotlin
 *   `var hashedPassword` would clash with [HasPassword]'s Java accessors on the JVM.
 */
interface User : ActiveEntity<User>, HasPassword, Serializable {
    var id: Long?
    var username: String
    var passwordHash: String?
    var roles: String

    override fun getHashedPassword(): String? = passwordHash
    override fun setHashedPassword(hashedPassword: String?) {
        passwordHash = hashedPassword
    }

    override val table: Table<User> get() = Users

    companion object : Entity.Factory<User>() {
        fun findByUsername(username: String): User? = db {
            database.sequenceOf(Users).find { it.username eq username }
        }
    }
}

/** The `users` table; upper-case names for the reason on [eu.vok.bookstore.backend.data.Products]. */
object Users : Table<User>("USERS") {
    val id = long("ID").primaryKey().bindTo { it.id }
    val username = varchar("USERNAME").bindTo { it.username }
    val passwordHash = varchar("HASHEDPASSWORD").bindTo { it.passwordHash }
    val roles = varchar("ROLES").bindTo { it.roles }
}

/**
 * Handles the logged-in user. Stored in a session per-user. Get the login manager instance via the [loginManager] property, never construct
 * it yourself.
 */
class LoginManager: AbstractLoginService<User>() {
    /**
     * The currently logged-in user, `null` if there is no user logged in.
     */
    var user: User? = null
    private set

    fun login(username: String, password: String): Boolean {
        val user: User = User.findByUsername(username) ?: return false
        if (!user.passwordMatches(password)) return false
        login(user)
        return true
    }

    fun isAdmin(): Boolean = isUserInRole("admin")

    override fun toUserWithRoles(user: User): SimpleUserWithRoles = SimpleUserWithRoles(user.username, user.roles.split(',').toSet())
}

/**
 * This code will tie the [LoginManager] to the session. Make sure to always ask for the login manager via this property, never create it yourself.
 */
val Session.loginManager: LoginManager get() = getOrPut(LoginManager::class) { LoginManager() }
