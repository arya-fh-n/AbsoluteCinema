package com.arfdevs.absolutecinema.presentation.features.dashboard.model

import com.arfdevs.absolutecinema.presentation.features.dashboard.helper.GenreFilterMode

data class GenreChipUiModel(
    val id: Int,
    val name: String,
    val isSelected: Boolean = false,
    val filterMode: GenreFilterMode = GenreFilterMode.NONE
)
