package dev.jotxee

import io.micronaut.core.annotation.Introspected
import io.micronaut.http.HttpResponse
import io.micronaut.http.MediaType
import io.micronaut.http.annotation.Body
import io.micronaut.http.annotation.Controller
import io.micronaut.http.annotation.Get
import io.micronaut.http.annotation.Post
import io.micronaut.serde.annotation.Serdeable
import io.micronaut.views.View

@Serdeable
data class LoginRequest(val username: String, val password: String)

@Serdeable.Serializable
data class LoginResponse(val token: String, val name: String, val username: String)

@Introspected
data class LoginPageProps(val error: String? = null)

private val users = mapOf(
    "admin" to "admin",
    "demo" to "demo"
)

@Controller
class AuthController {

    @View("Login")
    @Get("/login")
    fun loginPage(): HttpResponse<LoginPageProps> {
        return HttpResponse.ok(LoginPageProps())
    }

    @Post("/api/login", consumes = [MediaType.APPLICATION_JSON])
    fun login(@Body request: LoginRequest): HttpResponse<LoginResponse> {
        val password = users[request.username] ?: return HttpResponse.unauthorized()
        if (password != request.password) {
            return HttpResponse.unauthorized()
        }
        val displayName = request.username.replaceFirstChar { it.uppercase() }
        return HttpResponse.ok(LoginResponse("token-${request.username}", displayName, request.username))
    }
}
