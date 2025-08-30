package com.motycka.scryfall

import com.fasterxml.jackson.annotation.JsonProperty

data class ScryfallCardResponse(
    val id: String,
    val name: String,
    @field:JsonProperty("image_uris")
    val imageUris: ImageUrisResponse?,
)

data class ImageUrisResponse(
    val normal: String?,
)
