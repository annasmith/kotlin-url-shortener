package com.urlshortener

import com.urlshortener.model.ShortenUrlRequest
import com.urlshortener.repository.ShortenedUrlRepository
import com.urlshortener.service.UrlShortenerService
import java.util.concurrent.CompletableFuture
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.datasource.SingleConnectionDataSource

class UrlShortenerServiceTests {

    private lateinit var service: UrlShortenerService

    @BeforeEach
    fun setUp() {
        val dataSource = SingleConnectionDataSource("jdbc:sqlite::memory:", true)
        val jdbcTemplate = JdbcTemplate(dataSource)
        val repository = ShortenedUrlRepository(jdbcTemplate)
        repository.init()
        service = UrlShortenerService(repository)
    }

    @Test
    fun shorten_WithValidUrl_ReturnsShortUrlResponse() {
        val request = ShortenUrlRequest(fullUrl = "https://example.com/test")

        val response = service.shorten(request, BASE_URL)

        assertNotNull(response.alias)
        assertEquals(response.alias.length, 7)
        assertTrue(response.alias.matches(Regex("^[A-Za-z0-9]+$")))

        assertEquals("https://example.com/test", response.fullUrl)
        assertTrue(response.shortUrl.startsWith("$BASE_URL/"))
    }

    @Test
    fun shorten_WithCustomAlias_ReturnsCustomAlias() {
        val request = ShortenUrlRequest(fullUrl = "https://example.com", customAlias = "my-alias")

        val response = service.shorten(request, BASE_URL)

        assertEquals("my-alias", response.alias)
        assertEquals("$BASE_URL/my-alias", response.shortUrl)
    }

    @Test
    fun getFullUrl_ReturnsExistingUrl() {
        val request = ShortenUrlRequest(fullUrl = "https://example.com/very/long/path", customAlias = "example")
        service.shorten(request, BASE_URL)

        val fullUrl = CompletableFuture.supplyAsync { service.getFullUrl("example") }.get()

        assertEquals("https://example.com/very/long/path", fullUrl)
    }

    @Test
    fun getFullUrl_ReturnsNullForUnknownAlias() {
        val fullUrl = CompletableFuture.supplyAsync { service.getFullUrl("example") }.get()

        assertNull(fullUrl)
    }

    @Test
    fun getAll_ReturnsEmptyList() {
        val allUrls = CompletableFuture.supplyAsync { service.getAll(BASE_URL, 1, 20) }.get()

        assertEquals(allUrls.urls.size, 0)
    }

    @Test
    fun getAll_ReturnsUrlList() {
        val request = ShortenUrlRequest(fullUrl = "https://example.com/very/long/path", customAlias = "example")
        service.shorten(request, BASE_URL)

        val allUrls = CompletableFuture.supplyAsync { service.getAll(BASE_URL, 1, 20) }.get()
        assertEquals(allUrls.urls.size, 1)
        assertEquals(allUrls.pageSize, 20)
    }

    @Test
    fun getAll_ReturnsUrlListWithLimit() {
        service.shorten(ShortenUrlRequest(fullUrl = "https://example.com/very/long/path", customAlias = "example"), BASE_URL)
        service.shorten(ShortenUrlRequest(fullUrl = "https://example.com/different/path", customAlias = "different"), BASE_URL)

        val allUrls = CompletableFuture.supplyAsync { service.getAll(BASE_URL, 1, 20) }.get()
        assertEquals(allUrls.urls.size, 2)

        val limitUrls = CompletableFuture.supplyAsync { service.getAll(BASE_URL, 1, 1) }.get()
        assertEquals(limitUrls.urls.size, 1)
        assertEquals(limitUrls.pageSize, 1)
    }

    @Test
    fun deleteAlias_deletesAlias() {
        val request = ShortenUrlRequest(fullUrl = "https://example.com", customAlias = "example")
        service.shorten(request, BASE_URL)

        val success = CompletableFuture.supplyAsync { service.delete("example") }.get()
        assertTrue(success)

        val fullUrl = CompletableFuture.supplyAsync { service.getFullUrl("example") }.get()
        assertNull(fullUrl)
    }

    @Test
    fun deleteAlias_falseIfNotDeleted() {
        val success = CompletableFuture.supplyAsync { service.delete("example") }.get()
        assertFalse(success)
    }

    companion object {
        private const val BASE_URL = "http://localhost:8080"
    }
}
