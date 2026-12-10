package com.arfdevs.absolutecinema.domain.model

data class GenreModel(
    val genres: List<GenreItemModel> = emptyList()
)

data class GenreItemModel(
    val id: Int = 0,
    val name: String = ""
)
