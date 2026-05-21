package dev.jotxee


import io.micronaut.http.client.HttpClient
import io.micronaut.http.client.annotation.Client
import io.micronaut.test.extensions.junit5.annotation.MicronautTest
import jakarta.inject.Inject
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

@MicronautTest
public class RootViewTest(@Inject @Client("/") val client: HttpClient) {
    @Test
    fun rootViewRendersServerSide() {
        val html = client.toBlocking().exchange("/", String::class.java).body() ?: ""
        assertTrue("<title>Hello World!</title>" in html, html)
        assertTrue("""
            "rootProps":{"name":"'your name goes here'","url":"/"}
        """.trimIndent() in html, html)
    }
}
