package com.urlshortener.model

data class UrlPagedResponse(
    val urls: List<UrlListItem>,
    val currentPage: Int,
    val totalPages: Int,
    val totalItems: Int,
    val pageSize: Int,
    val last: Boolean,
)