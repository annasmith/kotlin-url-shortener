package com.urlshortener

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.context.TestPropertySource
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import java.time.Instant

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(
    properties = [
        "spring.datasource.url=jdbc:sqlite::memory:",
        "spring.datasource.driver-class-name=org.sqlite.JDBC",
        "spring.datasource.hikari.maximum-pool-size=1",
    ]
)
class UrlsControllerIntegrationTests {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    @BeforeEach
    fun setUp() {
        jdbcTemplate.execute("DELETE FROM shortened_urls")
        jdbcTemplate.update(
            "INSERT INTO shortened_urls (alias, full_url, created_at) VALUES (?, ?, ?)",
            "redir",
            "https://target.com/",
            Instant.now().toString(),
        )
    }

    @Test
    fun getAlias_ExistingAlias_Returns301WithLocation() {
        mockMvc.get("/redir").andExpect {
            status { isFound() }
            header { string("Location", "https://target.com/") }
        }
    }

    @Test
    fun getAlias_UnknownAlias_Returns404() {
        mockMvc.get("/test").andExpect {
            status { isNotFound() }
        }
    }

    @Test
    fun getUrls_ReturnsExistingUrls() {
        mockMvc.get("/urls").andExpect {
            status { isOk() }
            content { contentType("application/json") }
        }.andExpect {
            jsonPath("$[0].fullUrl") {
                value("https://target.com/")
            }
            jsonPath("$[0].alias") {
                value("redir")
            }
        }
    }

}
