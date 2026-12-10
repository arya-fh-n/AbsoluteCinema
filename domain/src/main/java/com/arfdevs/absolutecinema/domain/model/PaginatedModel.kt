package com.arfdevs.absolutecinema.domain.model

data class PaginatedModel<T>(
    val page: Int = 0,
    val results: List<T> = emptyList(),
    val totalPages: Int = 0,
    val totalResults: Int = 0
)
