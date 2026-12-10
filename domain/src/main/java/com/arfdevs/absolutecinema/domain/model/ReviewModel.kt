package com.arfdevs.absolutecinema.domain.model

data class ReviewModel(
    val id: String = "",
    val authorName: String = "",
    val avatarUrl: String = "",
    val rating: Double = 0.0,
    val content: String = "",
    val createdAt: String = "",
    val url: String = "",
)