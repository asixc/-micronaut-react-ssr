package dev.jotxee

import io.micronaut.core.annotation.Introspected
import io.micronaut.http.HttpResponse
import io.micronaut.http.HttpStatus
import io.micronaut.http.annotation.Controller
import io.micronaut.http.annotation.Get
import io.micronaut.http.annotation.QueryValue
import io.micronaut.views.View
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Introspected
data class DashboardProps(val name: String, val username: String, val time: String)

@Controller
class DashboardController {

    @View("Dashboard")
    @Get("/dashboard")
    fun dashboard(@QueryValue token: String?): HttpResponse<DashboardProps> {
        if (token == null || !token.startsWith("token-")) {
            return HttpResponse.status(HttpStatus.UNAUTHORIZED)
        }
        val username = token.removePrefix("token-")
        val displayName = username.replaceFirstChar { it.uppercase() }
        val now = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM).format(LocalDateTime.now())
        return HttpResponse.ok(DashboardProps(displayName, username, now))
    }
}
