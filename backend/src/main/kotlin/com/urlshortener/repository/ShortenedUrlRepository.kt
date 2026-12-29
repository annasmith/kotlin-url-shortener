package com.urlshortener.repository

import com.urlshortener.model.UrlListItem
import com.urlshortener.model.UrlPagedResponse
import jakarta.annotation.PostConstruct
import java.time.Instant
import kotlin.math.ceil
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.jdbc.core.RowMapper
import org.springframework.stereotype.Repository

@Repository
class ShortenedUrlRepository(private val jdbc: JdbcTemplate) {

    @PostConstruct
    fun init() {
        jdbc.execute(
            "CREATE TABLE IF NOT EXISTS shortened_urls (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "alias TEXT NOT NULL UNIQUE, " +
                "full_url TEXT NOT NULL, " +
                "created_at TEXT NOT NULL" +
                ")"
        )
    }

    fun existsByAlias(alias: String): Boolean {
        val count = jdbc.queryForObject(
            "SELECT COUNT(1) FROM shortened_urls WHERE alias = ?",
            Int::class.java,
            alias,
        )
        return count != null && count > 0
    }

    fun save(alias: String, fullUrl: String, createdAt: Instant) {
        jdbc.update(
            "INSERT INTO shortened_urls (alias, full_url, created_at) VALUES (?, ?, ?)",
            alias, fullUrl, createdAt.toString(),
        )
    }

    fun findFullUrlByAlias(alias: String): String? =
        jdbc.query(
            "SELECT full_url FROM shortened_urls WHERE alias = ? LIMIT 1",
            { rs, _ -> rs.getString("full_url") },
            alias,
        ).firstOrNull()

    fun findAll(baseUrl: String, page: Int, size: Int): UrlPagedResponse {
        val offset = (page - 1) * size

        val list = jdbc.query("SELECT alias, full_url FROM shortened_urls ORDER BY created_at DESC LIMIT ? OFFSET ?", urlListItemMapper(baseUrl), size, offset)
        val totalCount = jdbc.queryForObject("SELECT COUNT(*) FROM shortened_urls", Int::class.java)
        val total = totalCount ?: 0
        val totalPages = ceil(total / size.toDouble()).toInt()
        val last = page >= totalPages

        return UrlPagedResponse(
            urls = list,
            currentPage = page,
            totalPages = totalPages,
            totalItems = total,
            pageSize = size,
            last = last
        )
    }

    fun deleteByAlias(alias: String): Boolean {
        val rows = jdbc.update("DELETE FROM shortened_urls WHERE alias = ?", alias)
        return rows > 0
    }

    private fun urlListItemMapper(baseUrl: String) = RowMapper { rs, _ ->
        UrlListItem(
            alias = rs.getString("alias"),
            fullUrl = rs.getString("full_url"),
            shortUrl = baseUrl + "/" + rs.getString("alias"),
        )
    }
}
