package com.urlshortener.service

import com.urlshortener.model.ShortenUrlRequest
import com.urlshortener.model.ShortenUrlResponse
import com.urlshortener.model.UrlListItem
import com.urlshortener.model.UrlPagedResponse
import com.urlshortener.repository.ShortenedUrlRepository
import java.net.URI
import java.net.URISyntaxException
import java.time.Instant
import org.springframework.stereotype.Service

@Service
class UrlShortenerService(private val repository: ShortenedUrlRepository) {

    fun shorten(request: ShortenUrlRequest, baseUrl: String): ShortenUrlResponse {
        val fullUrl = normalizeUrl(request.fullUrl)
        val alias = if (request.customAlias.isNullOrBlank()) generateAlias() else request.customAlias.trim()        

        require(isValidAlias(alias)) {
            "Alias may only contain letters, numbers, and hyphens (2–64 characters)."
        }

        check(!repository.existsByAlias(alias)) { "The alias '$alias' is already taken." }

        repository.save(alias, fullUrl, Instant.now())

        return ShortenUrlResponse(shortUrl = "$baseUrl/$alias", alias = alias, fullUrl = fullUrl)
    }

    fun getFullUrl(alias: String): String? = repository.findFullUrlByAlias(alias)

    fun getAll(baseUrl: String, page: Int, size: Int): UrlPagedResponse {
        require(page > 0) {
            "The page number can't be less than 1"
        }
        require(size > 0) {
            "Size must be a positive number"
        }

        return repository.findAll(baseUrl, page, size)
    }

    fun delete(alias: String): Boolean {
        if (!repository.existsByAlias(alias)) {
            return false
        }
        return repository.deleteByAlias(alias)
    }

    companion object {
        private const val ALIAS_CHARS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        private const val GENERATED_ALIAS_LENGTH = 7

        private fun generateAlias(): String {
            return List(GENERATED_ALIAS_LENGTH) { ALIAS_CHARS.toCharArray().random() }.joinToString("")
        }

        private fun isValidAlias(alias: String?): Boolean {
            if (alias == null || alias.length < 2 || alias.length > 64) {
                return false
            }
            return alias.all { it.isLetterOrDigit() || it == '-' }
        }

        private fun normalizeUrl(fullUrl: String?): String {
            require(!fullUrl.isNullOrBlank()) { "fullUrl is required." }

            try {
                val uri = URI(fullUrl.trim())
                require(uri.scheme != null && uri.host != null) { "fullUrl must be a valid URL." }

                val scheme = uri.scheme.lowercase()
                require(scheme == "http" || scheme == "https") { "fullUrl must be a valid URL." }

                val path = if (uri.path.isNullOrBlank()) "/" else uri.path

                return URI(
                    uri.scheme,
                    uri.userInfo,
                    uri.host,
                    uri.port,
                    path,
                    uri.query,
                    uri.fragment,
                ).toString()
            } catch (ex: URISyntaxException) {
                throw IllegalArgumentException("fullUrl must be a valid URL.")
            }
        }
    }
}
