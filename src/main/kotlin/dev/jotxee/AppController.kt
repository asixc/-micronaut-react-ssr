package dev.jotxee

import io.micronaut.http.annotation.Controller
import io.micronaut.http.annotation.Get
import io.micronaut.http.HttpResponse
import io.micronaut.serde.annotation.Serdeable
import io.micronaut.views.View

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Controller
public class AppController {
    @Serdeable.Serializable
    public data class CurrentTime(val now: String)

    @View("App")
    @Get
    public fun index(): HttpResponse<Map<String, Any>> {
        return HttpResponse.ok(mapOf("name" to "'your name goes here'"))
    }

    @Get("/api/time")
    public fun time(): CurrentTime {
        return CurrentTime(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM).format(LocalDateTime.now()))
    }

    @View("Dashboard")
    @Get("/dashboard-legacy")
    public fun dashboardLegacy(): HttpResponse<Map<String, String>> {
        return HttpResponse.ok(mapOf("name" to "User", "username" to "user", "time" to DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM).format(LocalDateTime.now())))
    }
}
