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
import org.springframework.test.web.servlet.post
import org.springframework.test.web.servlet.delete
import org.springframework.http.MediaType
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
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.urls[0].fullUrl") {
                value("https://target.com/")
            }
            jsonPath("$.urls[0].alias") {
                value("redir")
            }
            jsonPath("$.currentPage") {
                value("1")
            }
            jsonPath("$.totalItems") {
                value("1")
            }
        }
    }

    
    @Test
    fun getUrls_withInvalidSize_ReturnsBadRequest() {
        mockMvc.get("/urls?page=1&size=-5").andExpect {
            status { isBadRequest() }
        }
    }

    @Test
    fun postAlias_withoutFullUrl_returns400() {
        mockMvc.post("/shorten") {  
            contentType = MediaType.APPLICATION_JSON
            content = """ 
            {
                "fullUrl": "",  
                "customAlias": "test" 
            }
            """
            accept = MediaType.APPLICATION_JSON 
        }.andExpect {
            status { isBadRequest() }
        }
    }

    fun postAlias_withFullUrl_returnsNewAlias() {
        mockMvc.post("/shorten") {  
            contentType = MediaType.APPLICATION_JSON
            content = """ 
            {
                "fullUrl": "https://example.com/very/long/path",  
                "customAlias": "test" 
            }
            """
            accept = MediaType.APPLICATION_JSON 
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            jsonPath("$.alias") {
                value("test")
            }
            jsonPath("$.fullUrl") {
                value("https://example.com/very/long/path")
            }
        }
    }

    @Test
    fun deleteAlias_UnknownAlias_Returns404() {
        mockMvc.delete("/test").andExpect {
            status { isNotFound() }
        }
    }

    @Test
    fun deleteAlias_ExistingAlias_Returns204() {
        mockMvc.delete("/redir").andExpect {
            status { isNoContent() }
        }
    }
}
