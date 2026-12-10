package com.arfdevs.absolutecinema.data.remote.response

import com.google.gson.annotations.SerializedName

data class MovieGenresResponse(
    @field:SerializedName("genres") val genres: List<GenresItem?>? = null
) {

    data class GenresItem(
        @field:SerializedName("id") val id: Int? = null,
        @field:SerializedName("name") val name: String? = null,
    )

}
